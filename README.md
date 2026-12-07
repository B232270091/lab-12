# Лаборатори 12 — Загварт суурилсан тест ба мини model checker

- **Нэр** Н.Ган-Оргил
- **Оюутны код** B232270091
- **Хичээл** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест

Windows 11 дээр ажиллуулсан. Доорх гаралтад хэрэглэгчийн хавтасны замыг `%USERPROFILE%` гэж тэмдэглэв.

`java -version`

```text
openjdk version "25.0.4.1" 2026-08-18 LTS
OpenJDK Runtime Environment Temurin-25.0.4.1+1 (build 25.0.4.1+1-LTS)
OpenJDK 64-Bit Server VM Temurin-25.0.4.1+1 (build 25.0.4.1+1-LTS, mixed mode, sharing)
```

`mvn -version`

```text
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: %USERPROFILE%\Desktop\lab2\.tools\apache-maven-3.9.9
Java version: 25.0.4.1, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-25.0.4.101-hotspot
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## A. Машины төлөвийн диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]
    IDLE --> READY : insertCoin / зоос авна, true
    IDLE --> IDLE : ejectCoin / өөрчлөлтгүй, false
    IDLE --> IDLE : turnCrank / өөрчлөлтгүй, false
    IDLE --> IDLE : refill(n) [n > 0] / n бохь нэмнэ, true
    READY --> READY : insertCoin / нэмэлт зоосыг буцаана, false
    READY --> IDLE : ejectCoin / зоос буцаана, true
    READY --> IDLE : turnCrank [gumballs > 1] / нэг бохь гаргана, true
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / сүүлийн бохийг гаргана, true
    READY --> READY : refill(n) [n > 0] / n бохь нэмнэ, true
    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг буцаана, false
    SOLD_OUT --> SOLD_OUT : ejectCoin / өөрчлөлтгүй, false
    SOLD_OUT --> SOLD_OUT : turnCrank / өөрчлөлтгүй, false
    SOLD_OUT --> IDLE : refill(n) [n > 0] / n бохь нэмнэ, true
```

13 шилжилтээс IDLE-д 4, READY-д 5, SOLD_OUT-д 4 нь хамаарна. Анхны үлдэгдлийн утгаар 2 эхлэлтэй. Бүх төлөвт `refill(n)`-ийг `n <= 0` утгаар дуудахад үлдэгдэл, зоос, төлөв хэвээр үлдэж, `false` буцаана.
