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
    IDLE --> IDLE : refill(n>0) / add n; true

    READY --> READY : insertCoin [ignored] / false
    READY --> IDLE : ejectCoin / hasCoin=false; true
    READY --> IDLE : turnCrank [gumballs > 1] / dispense one; hasCoin=false
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense one; hasCoin=false
    READY --> READY : refill(n>0) / add n; true

    SOLD_OUT --> SOLD_OUT : insertCoin [ignored] / false
    SOLD_OUT --> SOLD_OUT : ejectCoin [ignored] / false
    SOLD_OUT --> SOLD_OUT : turnCrank [ignored] / false
    SOLD_OUT --> IDLE : refill(n>0) / add n; true
```

`refill(n <= 0)` нь бүх төлөвт өөрчлөлтгүй, `false` буцаана. READY-ээс сүүлийн бохийг гаргах шилжилтийн зорилтот төлөв нь SOLD_OUT; энэ шилжилтийн диаграм дахь activity нь спецификацийн дагуух зорилтот үйлдлийг илэрхийлнэ.