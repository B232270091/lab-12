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
    IDLE --> IDLE : ejectCoin / өөрчлөлтгүй, false<br/>turnCrank / өөрчлөлтгүй, false<br/>refill(n) [n > 0] / n бохь нэмнэ, true
    READY --> IDLE : ejectCoin / зоос буцаана, true
    READY --> READY : insertCoin / нэмэлт зоосыг буцаана, false<br/>refill(n) [n > 0] / n бохь нэмнэ, true
    READY --> IDLE : turnCrank [gumballs > 1] / нэг бохь гаргана, true
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / сүүлийн бохийг гаргана, true
    SOLD_OUT --> IDLE : refill(n) [n > 0] / n бохь нэмнэ, true
    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг буцаана, false<br/>ejectCoin / өөрчлөлтгүй, false<br/>turnCrank / өөрчлөлтгүй, false
```

Өөртөө буцдаг хэд хэдэн event-ийг нэг суман дээр тусдаа мөрөөр бичсэн. 13 шилжилтээс IDLE-д 4, READY-д 5, SOLD_OUT-д 4 нь хамаарна. Анхны үлдэгдлийн утгаар 2 эхлэлтэй. Бүх төлөвт `refill(n)`-ийг `n <= 0` утгаар дуудахад үлдэгдэл, зоос, төлөв хэвээр үлдэж, `false` буцаана.

## B. Шилжилтийн тест

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн метод |
|---|---|---|---|---|---|
| Э1 | Эхлэл | `new GumballMachine(n)` | `n > 0` | IDLE | `startsIdleWithStock` |
| Э2 | Эхлэл | `new GumballMachine(n)` | `n == 0` | SOLD_OUT | `startsSoldOutWithoutStock` |
| 1 | IDLE | `insertCoin` | — | READY | `idleInsertAcceptsCoinAndMovesToReady` |
| 2 | IDLE | `ejectCoin` | — | IDLE | `idleEjectDoesNothing` |
| 3 | IDLE | `turnCrank` | — | IDLE | `idleCrankDoesNothing` |
| 4 | IDLE | `refill(n)` | `n > 0` | IDLE | `idleRefillAddsStockAndStaysIdle` |
| 5 | READY | `insertCoin` | — | READY | `readyInsertRejectsExtraCoinAndStaysReady` |
| 6 | READY | `ejectCoin` | — | IDLE | `readyEjectReturnsCoinAndMovesToIdle` |
| 7 | READY | `turnCrank` | `gumballs > 1` | IDLE | `readyCrankWithStockLeftMovesToIdle` |
| 8 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `readyCrankWithLastGumballMovesToSoldOut` |
| 9 | READY | `refill(n)` | `n > 0` | READY | `readyRefillAddsStockAndStaysReady` |
| 10 | SOLD_OUT | `insertCoin` | — | SOLD_OUT | `soldOutInsertRejectsCoin` |
| 11 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT | `soldOutEjectDoesNothing` |
| 12 | SOLD_OUT | `turnCrank` | — | SOLD_OUT | `soldOutCrankDoesNothing` |
| 13 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `soldOutRefillAddsStockAndMovesToIdle` |
| Нэмэлт | Дурын | `refill(n)` | `n <= 0` | Хэвээр | `nonPositiveRefillChangesNothing` |

`mvn clean test` ажиллуулахад **21 тест, 0 уналт, 0 алдаа** гарсан. Хүснэгтийн 13 шилжилт, 2 эхлэл тус бүрийг шалгасан бөгөөд буруу refill-ийн 6 оролтыг нэмж туршсан. Ногоон үр дүн нь хүснэгтэд сонгосон оролт бүр дээр шалгасан хариу, төлөв, тоолуур таарсныг харуулна, харин хэд хэдэн event нийлсэн бүх дарааллын инвариантуудыг хамрахгүй.

[Бүтэн Maven гаралт](results/mvn-test-B.txt)

## C. Богино дарааллуудыг бүрэн шалгасан нь

`ExplorerTest` нь 0, 1, 3 бохьтой эхлэл бүрд `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` event-үүдээр үүсэх 0–5 урттай бүх дарааллыг ажиллуулсан. Ингэхэд эхлэл тус бүрд 1365, нийт 4095 гүйцэтгэл болсон. Дараалал тус бүрийн төгсгөлд үлдэгдэл сөрөг эсэх (I1), `SOLD_OUT` төлөв тэг үлдэгдэлтэй таарч байгаа эсэх (I2), `hasCoin` нь `READY` төлөвтэй таарч байгаа эсэхийг (I3) шалгасан.

```text
Checked sequences: 4095
Violating sequences: 196
Shortest counterexample: initial=1, sequence=[insertCoin -> turnCrank], invariants=[I3], state=SOLD_OUT, gumballs=0, hasCoin=true
```

Хоосон дарааллаас эхлэн уртыг нэг нэгээр нэмсэн тул эхний зөрчил хамгийн богино нь. Нэг бохьтой машинаас сүүлийн бохийг авахад `SOLD_OUT` болж, үлдэгдэл 0 болсон ч зоосны төлөв `true` хэвээр үлджээ. B-ийн `readyCrankWithLastGumballMovesToSoldOut` тест яг энэ дарааллыг ажиллуулсан ч зөвхөн буцах утга, төлөв, үлдэгдэл болон гаргасан бохины тоог шалгасан. `hasCoin()`-ийг шалгах assert байгаагүй учраас B-д энэ зөрчил илрээгүй.

[Засварын өмнөх checker-ийн гаралт](results/checker-bug.txt)

## D. Регресс тест ба засвар

### D1. Регресс тест улаан гарсан нь

`sellingLastGumballConsumesCoin` тестэд нэг бохьтой машинд зоос хийгээд бариул эргүүлсэн. Төлөв, үлдэгдэл, гаргасан бохины тоо зөв байсан ч `assertFalse(machine.hasCoin())` дээр `expected: <false> but was: <true>` гарсан. Тестийг нэмээд эх кодоо хэвээр нь ажиллуулахад 22 тестээс 1 нь унасан.

[Засварын өмнөх регресс тестийн гаралт](results/mvn-test-regression-red.txt)

### D2. Сүүлийн бохийг гаргахад зоосыг хасах

`turnCrank()` дотор `hasCoin = false` мөр зөвхөн бохь үлдсэн салаанд ажиллаж байжээ. Энэ мөрийг үлдэгдлээр салаалахаас өмнө шилжүүлснээр бохь амжилттай гарсан хоёр тохиолдолд хоёуланд нь зоосыг хэрэглэсэн гэж тэмдэглэнэ.

```diff
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

Засварын дараах checker-ийн бүтэн хайлт:

```text
Checked sequences: 4095
Violating sequences: 0
Shortest counterexample: none
```

`mvn clean test` ажиллуулахад регресс тест болон checker-ийг оруулаад **23 тест, 0 уналт, 0 алдаа** гарсан.

- [Засварын дараах checker](results/checker-clean.txt)
- [Эцсийн Maven гаралт](results/mvn-test-final.txt)

Энэ хэмжилт нь 0, 1, 3 бохьтой эхлэлээс сонгосон дөрвөн event-ээр гүн 5 хүртэл явахад I1–I3 зөрчөөгүйг батална. Илүү урт дараалал, өөр эхний үлдэгдэл, `refill`-ийн бусад утга хайлтын мужаас гадуур үлдэнэ. Бүх боломжит оролт, дарааллыг хамарсан баталгаа гаргахад эдгээр хязгаарлалтыг тусад нь шийдэх шаардлагатай.

## Дүгнэлт

FSM зурахад аль төлөвт ямар event, guard шалгах нь тодорхой болсон. Хүснэгтээс тест гаргаснаар 13 шилжилт бүрийн буцах утга, дараагийн төлөв, тоолуурыг тусад нь шалгасан. Сүүлийн бохины шилжилт тестэд байсан ч гаргасны дараах зоосны төлөв assert-д ороогүй. Checker нэг ижил инвариантуудыг бүх богино дараалалд хэрэглээд I3 зөрчлийг хоёр алхамтай жишээгээр харуулсан. Тэр дарааллыг регресс тест болгосноор яг энэ алдаа дахин гарвал шууд мэдэх боломжтой болсон. TLA+ дээр машины төлөв, event, инвариантуудыг Java кодоос тусдаа загвараар тодорхойлж болно. TLC нь тохируулсан төгсгөлөг загварын хүрч болох төлөвүүдийг шалгаж, зөрчилд хүрсэн алхмуудыг гаргадаг тул энэ лабын C хэсгийг олон төлөвтэй системд өргөжүүлнэ.
