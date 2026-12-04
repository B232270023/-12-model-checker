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
