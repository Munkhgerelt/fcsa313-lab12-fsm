package mn.edu.must.sqat;

import static mn.edu.must.sqat.GumballMachine.State.IDLE;
import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Шилжилтийн 100% хамралт: FSM-ийн шилжилт бүрд нэг тест.
 * Тест бүр төлөвт хүргэх богино бэлтгэл, нэг event, дараа нь очих төлөв,
 * буцаах утга, үлдэгдэл ба dispensed-ийг шалгана.
 */
class GumballMachineTest {

    /** READY төлөвт байгаа машин: n бохьтой үүсгээд зоос хийнэ. */
    private static GumballMachine readyWith(int gumballs) {
        GumballMachine m = new GumballMachine(gumballs);
        m.insertCoin();
        return m;
    }

    // --- Эхлэлийн шилжилтүүд ---

    @Test
    void new_withPositiveCount_startsIdle() {
        GumballMachine m = new GumballMachine(3);

        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void new_withZeroCount_startsSoldOut() {
        GumballMachine m = new GumballMachine(0);

        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // --- IDLE ---

    @Test
    void idle_insertCoin_goesReady() {
        GumballMachine m = new GumballMachine(3);

        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_ejectCoin_isIgnored() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_turnCrank_isIgnored() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_refill_staysIdleAndAddsGumballs() {
        GumballMachine m = new GumballMachine(3);

        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // --- READY ---

    @Test
    void ready_insertCoin_rejectsExtraCoin() {
        GumballMachine m = readyWith(3);

        assertFalse(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void ready_ejectCoin_returnsCoinAndGoesIdle() {
        GumballMachine m = readyWith(3);

        assertTrue(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void ready_turnCrank_withMoreThanOne_dispensesAndGoesIdle() {
        GumballMachine m = readyWith(3);

        assertTrue(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_turnCrank_onLastGumball_dispensesAndGoesSoldOut() {
        GumballMachine m = readyWith(1);

        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_refill_staysReadyAndAddsGumballs() {
        GumballMachine m = readyWith(3);

        assertTrue(m.refill(2));
        assertEquals(READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // --- SOLD_OUT ---

    @Test
    void soldOut_insertCoin_rejectsCoin() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.insertCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_ejectCoin_isIgnored() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.ejectCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_turnCrank_isIgnored() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_refill_goesIdle() {
        GumballMachine m = new GumballMachine(0);

        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // --- refill(n <= 0): аль ч төлөвт өөрчлөлтгүй ---

    @Test
    void refill_withNonPositiveAmount_isRejected() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // --- Регресс: ExplorerTest-ийн хамгийн богино сөрөг жишээ ---

    @Test
    void regression_lastGumballSold_coinIsNotKept() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();

        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin(), "I3: hasCoin must be false when state is SOLD_OUT");
    }
}
