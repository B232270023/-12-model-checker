# Лаборатори №12 — Загварт суурилсан тест ба model checker

**Оюутан:** Отгондоржийн Шинэбаяр  
**Оюутны код:** B232270023

## Орчин

`java -version`:

```text
java version "23.0.1" 2024-10-15
Java(TM) SE Runtime Environment (build 23.0.1+11-39)
Java HotSpot(TM) 64-Bit Server VM (build 23.0.1+11-39, mixed mode, sharing)
```

`mvn -version`:

```text
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: C:\Program Files\apache-maven-3.9.9-bin\apache-maven-3.9.9
Java version: 23.0.1, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-23
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## A. Төлөвийн машины загвар

Энэ диаграм нь `GumballMachine.java`-гийн толгойн спецификац дахь зөв зан төлөвийг дүрсэлнэ. `refill(n)`-ийн `n <= 0` тохиолдол аль ч төлөвт `false` буцааж өөрчлөлт хийхгүй; 13 үндсэн шилжилтийн хүснэгтийн дараа тусад нь тэмдэглэсэн.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]
    IDLE --> READY : insertCoin / hasCoin=true, true
    IDLE --> IDLE : ejectCoin / false
    IDLE --> IDLE : turnCrank / false
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n, true
    READY --> READY : insertCoin / false
    READY --> IDLE : ejectCoin / hasCoin=false, true
    READY --> IDLE : turnCrank [gumballs > 1] / dispense, hasCoin=false, true
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense, hasCoin=false, true
    READY --> READY : refill(n) [n > 0] / gumballs+=n, true
    SOLD_OUT --> SOLD_OUT : insertCoin / false
    SOLD_OUT --> SOLD_OUT : ejectCoin / false
    SOLD_OUT --> SOLD_OUT : turnCrank / false
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n, true
    IDLE --> IDLE : refill(n) [n <= 0] / false
    READY --> READY : refill(n) [n <= 0] / false
    SOLD_OUT --> SOLD_OUT : refill(n) [n <= 0] / false
```

Үндсэн шилжилт: IDLE-д 4, READY-д 5, SOLD_OUT-д 4 буюу нийт **13**, мөн эхлэх 2 шилжилт. Сөрөг эсвэл тэг `refill`-ийн үл тоомсорлолтыг гурван төлөвт нэмж харуулав.

## B. Шилжилтийн хүснэгт ба тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | JUnit тестийн метод |
|---:|---|---|---|---|---|
| 0a | эхлэл | `new GumballMachine(3)` | `n > 0` | IDLE | `constructorPositiveStartsIdle` |
| 0b | эхлэл | `new GumballMachine(0)` | `n == 0` | SOLD_OUT | `constructorZeroStartsSoldOut` |
| 1 | IDLE | `insertCoin` | — | READY | `idleInsertCoinGoesReady` |
| 2 | IDLE | `ejectCoin` | — | IDLE | `idleEjectCoinStaysIdle` |
| 3 | IDLE | `turnCrank` | — | IDLE | `idleTurnCrankStaysIdle` |
| 4 | IDLE | `refill(2)` | `n > 0` | IDLE | `idleRefillStaysIdle` |
| 5 | READY | `insertCoin` | — | READY | `readyInsertCoinStaysReady` |
| 6 | READY | `ejectCoin` | — | IDLE | `readyEjectCoinGoesIdle` |
| 7 | READY | `turnCrank` | `gumballs > 1` | IDLE | `readyTurnCrankWithSeveralGoesIdle` |
| 8 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `readyTurnCrankWithOneGoesSoldOut` |
| 9 | READY | `refill(2)` | `n > 0` | READY | `readyRefillStaysReady` |
| 10 | SOLD_OUT | `insertCoin` | — | SOLD_OUT | `soldOutInsertCoinStaysSoldOut` |
| 11 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT | `soldOutEjectCoinStaysSoldOut` |
| 12 | SOLD_OUT | `turnCrank` | — | SOLD_OUT | `soldOutTurnCrankStaysSoldOut` |
| 13 | SOLD_OUT | `refill(2)` | `n > 0` | IDLE | `soldOutRefillGoesIdle` |

`refill(n <= 0)` нь гурван төлөвт өөрчлөлтгүй, `false` буцаана: `nonPositiveRefillLeavesEveryStateUntouched` тестээр нэмэлтээр шалгасан. Ингэснээр үндсэн 13 шилжилт, 2 эхлэл, 1 нэмэлт тест буюу **16 тест** байна.

Шилжилтийн тестүүд нь өгсөн бэлтгэл төлөвөөс сонгосон event-ийн дараа шалгасан талбарууд зөв болсныг л харуулна. Эдгээр нь бүх дараалал дээр I1–I3 инвариант үргэлж биелэхийг батлахгүй. Ялангуяа `READY → SOLD_OUT` тест нь төлөв, үлдэгдэл, гаргасан бохийг шалгасан боловч `hasCoin`-ийг шалгаагүй тул тэр талбарын алдааг алдаж болно.

`results/mvn-test-B.txt`: **16 tests run, 0 failures, 0 errors**.

## C. Хязгаарлагдмал model checker

`ExplorerTest` нь event бүрийг `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` гэж авч, гүнийг 0-ээс 5 хүртэл өсгөж, эхний бохины тоог 0, 1, 3 гэж сонгоно. Урт `d` бүрийн `4^d` боломжийг шинэ машин дээр тоглуулж, эцсийн төлөвт I1 (`gumballs >= 0`), I2 (`SOLD_OUT ⇔ gumballs == 0`), I3 (`hasCoin ⇔ READY`) нөхцөлүүдийг шалгана. Зөрчил олсон ч хайлтыг үргэлжлүүлж, зөвхөн хамгийн эхний буюу гүнийг өсгөх дарааллаар олдсон хамгийн богино жишээг хадгална.

`results/checker-bug.txt`-ийн бодит үр дүн: **4095 шалгасан дараалал, 196 зөрчилтэй дараалал**, `BUILD FAILURE`. Хамгийн богино сөрөг жишээ: **эхний бохь 1 → `insertCoin` → `turnCrank` → I3 зөрчигдөнө**. Энэ дараа машин `SOLD_OUT`, бохь 0, харин `hasCoin == true` хэвээр байна. B хэсгийн `readyTurnCrankWithOneGoesSoldOut` тест нь төлөв, бохины үлдэгдэл, `dispensed`-ийг шалгаад `hasCoin`-ийг орхисон учраас энэ алдааг алджээ.

## D. Регресс ба засвар

Засварын өмнө сөрөг жишээг `regressionLastGumballMustClearCoin` гэсэн тусдаа JUnit тест болгосон. `results/mvn-test-regression-red.txt`-д **17 тестээс 1 нь унасан** (`hasCoin` үнэн хэвээр) бодит гаралт бий. Энэ тест, улаан гаралт D1 commit-д багтсан.

Сөрөг жишээний шалтгаан нь `turnCrank()`-ийн сүүлийн бохь дуусах салбарт `state = SOLD_OUT` болдог атлаа `hasCoin = false` хийхээ мартсанд оршино. D2-д `gumballs--`, `dispensed++`-ийн дараа, хоёр салбарт хамаарах `hasCoin = false` мөрийг байрлуулж, зөвхөн `src/main/java/mn/edu/must/sqat/GumballMachine.java`-ийн энэ алдааг засна. Diff-ийн утга нь `hasCoin = false`-г `if (gumballs > 0)` дотроос гаргаж, `if`-ийн өмнө тавьсан хоёр мөрийн өөрчлөлт юм.

Засварын дараах `results/checker-clean.txt`-д **4095 шалгасан, 0 зөрчилтэй дараалал**, `BUILD SUCCESS` гарсан. `results/mvn-test-final.txt`-д **18 тест, 0 failures, 0 errors**, `BUILD SUCCESS` гарсан. Регресс тест засварын өмнө улаан, дараа нь ногоон болсон.

Гүн 5 хүртэл зөрчилгүй гэдэг нь энэ дөрвөн event, сонгосон гуравхан эхний утга, тав хүртэл алхамтай дараалалд I1–I3 зөрчөөгүйг л батална. Өөр `refill` параметр, өөр эхлэл, зургаа ба түүнээс урт дараалал эсвэл I1–I3-т хамрагдаагүй буруу зан төлөв байж болно. Иймээс бүх нөхцөлд алдаагүй гэсэн хязгааргүй баталгаа биш.

### D2 засварын diff

```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..4372a2e 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

## Дүгнэлт

FSM-ээс тест гаргаснаар төлөв, event, guard бүрийг зориуд нэг удаа ажиллуулж 13 үндсэн шилжилтийн хамралтыг хэмжсэн. Тусдаа JUnit тест алдаа гарах үед ямар шилжилт буруу болсныг хурдан заадаг. Гэхдээ энэ лабын 16 ногоон тест `hasCoin`-ийн алдааг бариагүй, учир нь сүүлийн бохь дуусах assert тэр талбарыг шалгаагүй. Инвариант шалгадаг checker нь төлөв хоорондын бүх сонгосон богино дарааллыг гүн өсөх дарааллаар туршиж, I3-ын хамгийн богино зөрчлийг олсон. Тэр сөрөг жишээг регресс тест болгосноор засварын өмнөх улаан, дараах ногоон үр дүнг дахин давтаж шалгаж чадна. Засварын дараа 4095 дараалалд зөрчил 0 болсон нь зөвхөн тодорхойлсон хайлтын хязгаартай дүгнэлт юм. TLA+ шиг загвар шалгах хэрэгсэл энэ лабын гар аргаар бичсэн төлөв, үйлдэл, инвариант болон бүх боломжит дарааллын хайлтыг илүү олон төлөв, харилцан үйлдэлд системтэйгээр өргөжүүлнэ. Харин бодит Java хэрэгжүүлэлт загвартай таарч байгаа эсэхийг тест, регресс болон холбох шалгалтаар дахин нягтлах шаардлагатай.

## Ажиллуулах ба нотолгоо

Java 17+, Maven суулгасан орчинд репоны root-оос `mvn clean test` ажиллуулна. Энэ Windows орчинд Maven-ийн таталт хаалттай байсан тул суусан dependency cache ашиглан `mvn -o`-г нэмж ажиллуулсан; `results/` файлууд нь тэр ажиллуулалтын бүтэн текст гаралт. Төслийн таван нотолгоо: `mvn-test-B.txt`, `checker-bug.txt`, `mvn-test-regression-red.txt`, `checker-clean.txt`, `mvn-test-final.txt`.

### Ажлын дарааллын тэмдэглэл

A-ийн author time 15:13:46, commit time 15:14:32. Checker 15:19:50-д сөрөг жишээг олсны дараа регресс тест 15:20:15-д унасан. C commit 15:24:47-д, улаан регресс тестийн D1 commit 15:30:00-д хийгдсэн. Үндсэн кодын засвар D2-т орсон. Цагууд Улаанбаатарын цагаар.
