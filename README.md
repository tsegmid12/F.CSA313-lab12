# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

## Оюутны мэдээлэл ба орчин

- Овог нэр: Э.Цэгмид
- Оюутны код: B232270107
- `java -version`:
  ```text
  openjdk version "17.0.21.1" 2026-11-17 LTS
  OpenJDK Runtime Environment Microsoft-16142590 (build 17.0.21.1+2-LTS)
  OpenJDK 64-Bit Server VM Microsoft-16142590 (build 17.0.21.1+2-LTS, mixed mode, sharing)
  ```
- `mvn -version`:
  ```text
  Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
  Maven home: C:\4A\.maven\apache-maven-3.9.9
  Java version: 17.0.21.1, vendor: Microsoft, runtime: C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot
  Default locale: en_US, platform encoding: Cp1252
  OS name: "windows 11", version: "10.0", arch: "amd64"
  ```

## A. FSM диаграм

```mermaid

stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin [accept] / hasCoin=true
    IDLE --> IDLE : ejectCoin [ignored] / false
    IDLE --> IDLE : turnCrank [ignored] / false
    IDLE --> IDLE : refill [n > 0] / add n; true
    IDLE --> IDLE : refill [n <= 0] / ignored; false

    READY --> READY : insertCoin [ignored] / false
    READY --> IDLE : ejectCoin / hasCoin=false; true
    READY --> IDLE : turnCrank [gumballs > 1] / dispense one; hasCoin=false
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense one; hasCoin=false
    READY --> READY : refill [n > 0] / add n; true
    READY --> READY : refill [n <= 0] / ignored; false

    SOLD_OUT --> SOLD_OUT : insertCoin [ignored] / false
    SOLD_OUT --> SOLD_OUT : ejectCoin [ignored] / false
    SOLD_OUT --> SOLD_OUT : turnCrank [ignored] / false
    SOLD_OUT --> IDLE : refill [n > 0] / add n; true
    SOLD_OUT --> SOLD_OUT : refill [n <= 0] / ignored; false
```

`refill(n <= 0)` нь бүх төлөвт өөрчлөлтгүй, `false` буцаана. Энэ нэмэлт guarded no-op-ийг хүснэгтэд нэг мөрөөр тэмдэглэсэн бөгөөд 13 үндсэн шилжилтийн тоонд оруулаагүй.

## B. Шилжилтийн тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---:|---|---|---|---|---|
| Э1 | Эхлэл | `new GumballMachine(3)` | `n > 0` | IDLE | `initialPositiveStockStartsIdle` |
| Э2 | Эхлэл | `new GumballMachine(0)` | `n == 0` | SOLD_OUT | `initialZeroStockStartsSoldOut` |
| 1 | IDLE | `insertCoin` | — | READY | `idleInsertCoinTransitionsToReady` |
| 2 | IDLE | `ejectCoin` | ignored | IDLE | `idleEjectCoinIsIgnored` |
| 3 | IDLE | `turnCrank` | ignored | IDLE | `idleTurnCrankIsIgnored` |
| 4 | IDLE | `refill(n)` | `n > 0` | IDLE | `idleRefillAddsGumballs` |
| 5 | READY | `insertCoin` | ignored | READY | `readyInsertCoinIsIgnoredAndRetainsFirstCoin` |
| 6 | READY | `ejectCoin` | — | IDLE | `readyEjectCoinReturnsToIdle` |
| 7 | READY | `turnCrank` | `gumballs > 1` | IDLE | `readyTurnCrankWithMultipleGumballsReturnsToIdle` |
| 8 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `readyTurnCrankWithLastGumballSellsOut` |
| 9 | READY | `refill(n)` | `n > 0` | READY | `readyRefillAddsGumballsAndRemainsReady` |
| 10 | SOLD_OUT | `insertCoin` | ignored | SOLD_OUT | `soldOutInsertCoinIsRejected` |
| 11 | SOLD_OUT | `ejectCoin` | ignored | SOLD_OUT | `soldOutEjectCoinIsIgnored` |
| 12 | SOLD_OUT | `turnCrank` | ignored | SOLD_OUT | `soldOutTurnCrankIsIgnored` |
| 13 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `soldOutRefillTransitionsToIdle` |
| Нэмэлт | IDLE, READY, SOLD_OUT | `refill(n)` | `n <= 0` | тухайн төлөв хэвээр | `nonPositiveRefillIsIgnoredInEveryState` |

`nonPositiveRefillIsIgnoredInEveryState` тест гурван төлөвт `n=0` болон `n=-1` утгаар шалгана. 13 үндсэн шилжилтийн мөр тус бүрт тусдаа тест бий; эхлэлийн хоёр төлөв мөн тусдаа шалгагдана.

`results/mvn-test-B.txt`-д `Tests run: 16, Failures: 0, Errors: 0, Skipped: 0` гэж гарсан. `BUILD SUCCESS` болсон нь бүх шилжилтийн тест ногоон гэдгийг харуулж байгаа ч дотоод төлөвийн бүх инвариантыг баталсан гэсэн үг биш.

Тестүүд шилжилт тус бүрийн эхлэл/төгсгөлийн төлөв, буцах утга, бохины үлдэгдэл, гаргасан бохины тоог батална. Эдгээр ажиглагдах үр дүн нь бүх боломжит дараалалд төлөв-хувьсагчийн инвариантуудыг батлахгүй; сүүлийн бохь гарах үеийн `hasCoin` талбарыг шалгагч тест санаатайгаар assertion хийхгүй тул инвариантын зөрчлийг дараагийн хэсгийн bounded checker хайна.

## C. Хязгаарлагдмал гүнтэй шалгалт

`ExplorerTest` нь `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` гэсэн дөрвөн event-ийн 0–5 урттай бүх дарааллыг, эхний бохины тоо `0`, `1`, `3` тус бүр дээр шинээр машиныг үүсгэн шалгана. Инвариантууд нь I1: `gumballs >= 0`, I2: `SOLD_OUT` төлөвтэй байх нь `gumballs == 0`-той эквивалент, I3: `hasCoin` нь `READY` төлөвтэй эквивалент байх юм.

`results/checker-bug.txt`-д гүн 0–5 хүртэл нийт `4095` гүйцэтгэл шалгаж, `196` гүйцэтгэл I3 зөрчсөн байна. Хамгийн богино сөрөг жишээ нь `initialGumballs=1`, `[insertCoin, turnCrank]`, зөрчил `I3`. Энэ дараалалд машин `SOLD_OUT`, үлдэгдэл `0`, гаргасан бохь `1` болох боловч `hasCoin` true хэвээр үлддэг.

B хэсгийн шилжилтийн тест уг жишээг алдаагүй: буцах утга, зорилтот төлөв, үлдэгдэл, гаргасан бохины тоо зөв тул бүгд ногоон гарсан. Гэвч тухайн тест `hasCoin == false` байх ёстойг шалгаагүй учраас дотоод төлөвийн I3 зөрчлийг илрүүлээгүй; checker бүх богино event дарааллыг шалгаж байж үүнийг олсон.

## D. Засвар ба дахин баталгаажуулалт

### D1. Регресс тест — засвараас өмнө

`regressionLastGumballClearsCoinFlag` тест нь сөрөг жишээний `insertCoin → turnCrank` дарааллыг дахин ажиллуулж, төлөв SOLD_OUT болсны дараа `hasCoin` false байхыг шаарддаг. `results/mvn-test-regression-red.txt`-д засвараас өмнөх `Tests run: 17, Failures: 1` гэсэн улаан үр дүн байна; унасан assertion нь `assertFalse(machine.hasCoin())`.

### D2. Засвар — зөрчилгүй шалгалт

Сүүлийн бохь гаргах мөчид `hasCoin`-ийг false болгоно. Өөрчлөлт:

```diff
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
```

`results/checker-clean.txt`-д гүн 0–5 хүртэлх `4095` гүйцэтгэлд `0` инвариантын зөрчил, `BUILD SUCCESS` гарсан. `results/mvn-test-final.txt`-ийн `mvn clean test` ажиллуулалт `Tests run: 18, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` болсон. Регресс тест D1-д улаан (`17` тестээс `1` failure), D2 засварын дараа эцсийн suite-д ногоон болсон. Энэ нь энэ шалгалтын хүрээнд сөрөг жишээ арилсныг батална.

Гүн 5-д зөрчилгүй гэдэг нь машины бүх оролт, ямар ч эхний утга, хязгааргүй урт дараалалд алдаа байхгүй гэсэн бүрэн баталгаа биш. Энэ checker зөвхөн эхний бохины `[0, 1, 3]` утгууд, дөрвөн event (үүний дотор `refill(2)`), урт 0–5 дараалал болон I1–I3 инвариантуудыг шалгасан. Иймээс үр дүн нь яг энэ хязгаарт баталгаа болохоос хязгаараас гадуурх үйлдэлд баталгаа биш юм.

## Дүгнэлт

Загвараас гаргасан шилжилтийн тестүүд нь FSM-ийн 13 шилжилт болон эхлэлийн хоёр төлөв бүрийг тусдаа, ойлгомжтой шалгалтаар баталгаажууллаа. Тэд буцах утга, очих төлөв, бохины тоо зэрэг тухайн event-ийн үр дүнг шууд харуулдаг ч төлөвийн бүх инвариантыг автоматаар батлахгүй. Bounded checker нь тогтоосон эхлэл, event олонлог, гүний хүрээн дэх 4095 дарааллыг шалгаж I1–I3 зөрчлийг хэмжив. Тэр шалгагч шилжилтийн тестүүдийн алдсан `hasCoin` алдааг хамгийн богино `insertCoin → turnCrank` сөрөг жишээгээр илрүүлсэн. Засварын дараа ижил хязгаарт 4095 гүйцэтгэл шалгахад зөрчил гараагүй. Гэхдээ хязгаараас урт дараалал, өөр эхлэл болон event параметрүүдийг энэ үр дүн батлахгүй. TLA+ шиг хэрэгсэл төлөвийн орон зай болон event дарааллыг системтэй загварчилж, инвариант ба temporal property-г шалгах ажлыг илүү том систем, олон process-ийн interleaving, өргөн хүрээний төлөвийн үед өргөжүүлдэг. Загварт суурилсан тест ба инвариант шалгалт хамтдаа тодорхой жишээний үйлдэл болон олон дарааллын шинжийг харилцан нөхөж батална.