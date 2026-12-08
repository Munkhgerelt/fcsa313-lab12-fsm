# Лаборатори 12 — Загварт суурилсан тест ба мини model checker

**Оюутан:** М.Мөнхгэрэлт  
**Оюутны код:** B232270012  
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест

`java -version`

```text
openjdk version "21.0.1" 2023-10-17 LTS
OpenJDK Runtime Environment Temurin-21.0.1+12 (build 21.0.1+12-LTS)
OpenJDK 64-Bit Server VM Temurin-21.0.1+12 (build 21.0.1+12-LTS, mixed mode, sharing)
```

`mvn -version`

```text
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: C:\Program Files\apache-maven-3.9.9
Java version: 21.0.1, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-21.0.1.12-hotspot
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## Хэсэг A — Бохь зарагч машины FSM

Диаграмыг [GumballMachine.java](src/main/java/mn/edu/must/sqat/GumballMachine.java)-ийн толгой дахь спецификациас зурсан, кодын биеийг харж хуулаагүй. Шошго нь `event [guard] / activity (буцаах утга)` хэлбэртэй. Үл тоомсорлогдох event-үүдийг өөр рүүгээ буцах шилжилтээр тэмдэглэв.

Эхний хувилбарт шилжилт бүрийг тусдаа мөрөөр бичсэн боловч Mermaid нэг төлөвийн хэд хэдэн гогцооноос зөвхөн нэгийг нь зурж, бусад нь харагдахгүй болсон. Иймээс нэг төлөвийн гогцоонуудыг, мөн READY → IDLE чиглэлийн хоёр шилжилтийг нэг сумны шошгонд мөр шилжүүлж бичсэн. Шошгоны мөр бүр нэг шилжилт гэж уншина.

```mermaid
stateDiagram-v2
    direction LR
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)<br/>turnCrank [gumballs > 1] / бохь гаргана,<br/>hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана,<br/>hasCoin=false (true)
    READY --> READY : insertCoin / илүү зоосыг буцаана (false)<br/>refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)<br/>ejectCoin (false)<br/>turnCrank (false)

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin (false)<br/>turnCrank (false)<br/>refill(n) [n > 0] / gumballs += n (true)
```

Эхлэлийн 2 шилжилтээс гадна IDLE-ээс 4, READY-ээс 5, SOLD_OUT-оос 4, нийт 13 шилжилт байна. READY төлөвт `turnCrank` хоёр удаа орсон нь guard-аас хамаардаг: эргүүлэхийн өмнө 1-ээс олон бохь байвал IDLE, яг 1 байвал SOLD_OUT болно. `refill(n)` нь `n <= 0` үед аль ч төлөвт `false` буцааж юу ч өөрчлөхгүй. Үүнийг диаграмд гурван нэмэлт гогцоогоор зурахгүйгээр Хэсэг B-ийн хүснэгтэд нэг мөрөөр тэмдэглэсэн.

Спецификаци `turnCrank`-ийн дараа зоос хаана очихыг шууд бичээгүй ч I3 (`hasCoin <=> state == READY`) инвариантаас READY-ээс гарах бүх шилжилт `hasCoin=false` болгох ёстой гэж үзээд activity хэсэгт тэмдэглэв.

## Хэсэг B — Шилжилтийн 100% хамралттай тестүүд

[GumballMachineTest.java](src/test/java/mn/edu/must/sqat/GumballMachineTest.java)-д шилжилт бүрд тусдаа нэг тест бичсэн. Тест бүр тухайн төлөвт хүрэх богино бэлтгэл хийгээд нэг event дуудаж, очих төлөв, буцаах утга, үлдэгдэл бохь ба `dispensed`-ийг шалгана. READY төлөвт хүргэхдээ `readyWith(n)` туслах метод `n` бохьтой машин үүсгээд зоос хийдэг.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 0a | `[*]` | `new GumballMachine(n)` | `n > 0` | IDLE | `new_withPositiveCount_startsIdle` |
| 0b | `[*]` | `new GumballMachine(n)` | `n == 0` | SOLD_OUT | `new_withZeroCount_startsSoldOut` |
| 1 | IDLE | `insertCoin` | — | READY | `idle_insertCoin_goesReady` |
| 2 | IDLE | `ejectCoin` | — | IDLE | `idle_ejectCoin_isIgnored` |
| 3 | IDLE | `turnCrank` | — | IDLE | `idle_turnCrank_isIgnored` |
| 4 | IDLE | `refill(n)` | `n > 0` | IDLE | `idle_refill_staysIdleAndAddsGumballs` |
| 5 | READY | `insertCoin` | — | READY | `ready_insertCoin_rejectsExtraCoin` |
| 6 | READY | `ejectCoin` | — | IDLE | `ready_ejectCoin_returnsCoinAndGoesIdle` |
| 7 | READY | `turnCrank` | `gumballs > 1` | IDLE | `ready_turnCrank_withMoreThanOne_dispensesAndGoesIdle` |
| 8 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `ready_turnCrank_onLastGumball_dispensesAndGoesSoldOut` |
| 9 | READY | `refill(n)` | `n > 0` | READY | `ready_refill_staysReadyAndAddsGumballs` |
| 10 | SOLD_OUT | `insertCoin` | — | SOLD_OUT | `soldOut_insertCoin_rejectsCoin` |
| 11 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT | `soldOut_ejectCoin_isIgnored` |
| 12 | SOLD_OUT | `turnCrank` | — | SOLD_OUT | `soldOut_turnCrank_isIgnored` |
| 13 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `soldOut_refill_goesIdle` |
| — | дурын | `refill(n)` | `n <= 0` | өөрчлөгдөхгүй (`false`) | `refill_withNonPositiveAmount_isRejected` |

13 шилжилт, эхлэлийн 2, нэмэлт `refill(n <= 0)` мөр бүгд өөрийн тесттэй тул нийт 16 тест болсон. `refill(n <= 0)`-ийг IDLE төлөв дээр 0 ба −1 утгаар шалгасан.

[results/mvn-test-B.txt](results/mvn-test-B.txt):

```text
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**Юуг баталж байна вэ?** 16 тест бүгд ногоон гарсан. Энэ нь диаграмын шилжилт бүрийг ядаж нэг удаа гүйцэтгэхэд машин зөв төлөв рүү орж, зөв утга буцааж, бохины тоо болон `dispensed`-ийг спецификацийн дагуу өөрчилж байгааг харуулна.

**Юуг баталж чадахгүй вэ?** Тест бүр зөвхөн нэг шилжилтийг тодорхой нэг бэлтгэлээс эхлүүлж шалгадаг тул шилжилтүүд дараалан ажиллахад хуримтлагдах алдааг харахгүй. Мөн ассерт нь төлөв, буцаах утга, тоонуудыг л шалгадаг, `hasCoin` талбарыг шалгадаггүй. Тиймээс I1–I3 инвариант бүх төлөвт хадгалагдаж байгааг эдгээр тестээр баталж чадахгүй.

## Хэсэг C — Мини bounded model checker

[ExplorerTest.java](src/test/java/mn/edu/must/sqat/ExplorerTest.java) нь энгийн JUnit тест тул `mvn test`-ээр бусад тестийн хамт ажиллана. `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` гэсэн 4 event-ээс бүтэх 0–5 урттай бүх дарааллыг 0, 1, 3 бохьтой эхлэл тус бүрээс ажиллуулаад төгсгөлийн төлөв дээр I1–I3-ыг шалгадаг. Дарааллыг `0..4^depth-1` хүртэлх тоог 4-тын тооллын систем рүү хөрвүүлж гаргасан. Дараалал бүрийн угтвар нь өөрөө богино гүнд тусдаа дараалал болж шалгагддаг тул завсрын төлөв бүр ч мөн шалгагдана.

Хайлтыг гүн 0-ээс эхлэн өсгөж явуулсан. Тиймээс анх олдсон зөрчил хамгийн богино сөрөг жишээ болно. Зөрчил олдсон ч хайлтыг зогсоолгүй бүх дарааллыг тоолоод, хамгийн төгсгөлд `assertEquals(0, violating)` шалгалтаар тестийг унагадаг.

[results/checker-bug.txt](results/checker-bug.txt):

```text
depth 0: 3 sequences, 0 violating
depth 1: 12 sequences, 0 violating
depth 2: 48 sequences, 1 violating
depth 3: 192 sequences, 7 violating
depth 4: 768 sequences, 35 violating
depth 5: 3072 sequences, 153 violating
Checked sequences: 4095 (non-empty: 4092)
Violating sequences: 196
Shortest counterexample: start=1 [insertCoin, turnCrank] breaks I3 (state=SOLD_OUT, gumballs=0, hasCoin=true)
...
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

Нийт 4095 дараалал (хоосон 3-ыг хасвал 4092) шалгагдаж, үүнээс 196 нь зөрчилтэй гарсан.

**Хамгийн богино сөрөг жишээ:** 1 бохьтой машин → `insertCoin` → `turnCrank`. Сүүлийн бохь гарсны дараа машин SOLD_OUT болсон ч `hasCoin` нь `true` хэвээр үлдсэн тул I3 (`hasCoin <=> state == READY`) зөрчигдсөн. Гүн 3–5-ын бусад зөрчлүүд ч мөн адил энэ замаар эхэлдэг. Жишээлбэл, дараа нь `refill(2)` хийхэд машин IDLE болох ч зоос нь `true` хэвээр үлддэг.

**Хэсэг B яагаад алдсан бэ?** Хэсэг B-ийн 8-р тест (`ready_turnCrank_onLastGumball_dispensesAndGoesSoldOut`) яг энэ дарааллыг ажиллуулдаг. Өөрөөр хэлбэл алдаатай мөр гүйцэтгэгдсэн боловч тест төлөв, буцаах утга, `gumballs`, `dispensed`-ийг л шалгаад `hasCoin`-ийг шалгаагүй. Шилжилтийн хамралт "энэ ирмэгээр явсан" гэдгийг л баталдаг, ирмэгийн дараах төлөвийг бүтнээр нь шалгадаггүй. Харин checker нь event бүрийн дараа гурван инвариантыг бүгдийг нь шалгасан учраас алдааг барьсан.
