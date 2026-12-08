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
