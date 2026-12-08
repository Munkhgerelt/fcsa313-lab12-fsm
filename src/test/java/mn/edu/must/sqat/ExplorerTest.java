package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Мини bounded model checker: 0..5 урттай БҮХ event-ийн дарааллыг
 * 0, 1, 3 бохьтой эхлэл бүрээс ажиллуулж I1-I3 инвариантыг шалгана.
 * Гүнийг 0-ээс өсгөж хайдаг (iterative deepening) тул олдсон эхний зөрчил
 * хамгийн богино сөрөг жишээ байна.
 */
class ExplorerTest {

    private static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    private static final int[] STARTS = {0, 1, 3};
    private static final int MAX_DEPTH = 5;

    @Test
    void allSequencesUpToDepthFive_keepInvariants() {
        int checked = 0;
        int violating = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int combos = (int) Math.pow(EVENTS.length, depth);
            int violatingAtDepth = 0;
            for (int start : STARTS) {
                for (int code = 0; code < combos; code++) {
                    List<String> seq = decode(code, depth);
                    GumballMachine m = new GumballMachine(start);
                    for (String e : seq) apply(m, e);
                    checked++;

                    String broken = brokenInvariants(m);
                    if (!broken.isEmpty()) {
                        violating++;
                        violatingAtDepth++;
                        if (shortest == null) {
                            shortest = "start=" + start + " " + seq + " breaks " + broken
                                    + " (state=" + m.getState() + ", gumballs=" + m.getGumballs()
                                    + ", hasCoin=" + m.hasCoin() + ")";
                        }
                    }
                }
            }
            System.out.printf("depth %d: %d sequences, %d violating%n",
                    depth, combos * STARTS.length, violatingAtDepth);
        }

        System.out.println("Checked sequences: " + checked
                + " (non-empty: " + (checked - STARTS.length) + ")");
        System.out.println("Violating sequences: " + violating);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));

        assertEquals(0, violating, "Shortest counterexample: " + shortest);
    }

    /** code-ийг depth оронтой 4-тын тоо гэж үзээд event-ийн дараалал болгоно. */
    private static List<String> decode(int code, int depth) {
        List<String> seq = new ArrayList<>();
        for (int i = 0; i < depth; i++) {
            seq.add(0, EVENTS[code % EVENTS.length]);
            code /= EVENTS.length;
        }
        return seq;
    }

    private static void apply(GumballMachine m, String event) {
        switch (event) {
            case "insertCoin" -> m.insertCoin();
            case "ejectCoin" -> m.ejectCoin();
            case "turnCrank" -> m.turnCrank();
            case "refill(2)" -> m.refill(2);
            default -> throw new IllegalArgumentException(event);
        }
    }

    private static String brokenInvariants(GumballMachine m) {
        List<String> broken = new ArrayList<>();
        if (m.getGumballs() < 0) broken.add("I1");
        if ((m.getState() == GumballMachine.State.SOLD_OUT) != (m.getGumballs() == 0)) broken.add("I2");
        if (m.hasCoin() != (m.getState() == GumballMachine.State.READY)) broken.add("I3");
        return String.join(",", broken);
    }
}
