[← Ana README](../README.md) · [Desenler](#desenler) · [Sonuç akışı](#sonuç-akışı) · [Testler](#testler)

# MatOps’ta yazılım tasarım desenleri

Bir turnuvada **rakiplerin nasıl seçileceği** ile **yeni bir turun ne zaman açılabileceği** iki ayrı karardır. MatOps ilkini **Strategy**, ikincisinin durumla ilgili kısmını **State** ile yönetir. Bu rehber, benzer kararların hangi sınıflara dağıtıldığını ve bir API isteğinde nasıl bir araya geldiklerini gösterir.

## Desenler

Projede sekiz klasik GoF (Gang of Four) deseni ile iki kurumsal uygulama kalıbı kullanılıyor. İlk sütundan açıklamaya, son sütundan doğrudan Java kaynak koduna geçebilirsin.

| Desen | Kategori | MatOps’ta yanıtladığı soru | Kodda başlangıç noktası |
|---|---|---|---|
| [Strategy](#strategy) | Davranışsal | Rakipleri hangi yöntemle seçelim? | [RoundService.java](../src/main/java/com/yazilimtasarim/backend/app/services/round/RoundService.java#L79) |
| [State](#state) | Davranışsal | Turnuvanın durumu bu işleme izin veriyor mu? | [TournamentStatus.java](../src/main/java/com/yazilimtasarim/backend/app/models/tournament/TournamentStatus.java) |
| [Command](#command) | Davranışsal | Hakemin girdiği sonucu nasıl geri alalım? | [EnterScoreCommand.java](../src/main/java/com/yazilimtasarim/backend/app/services/match/EnterScoreCommand.java) |
| [Observer](#observer) | Davranışsal | Değişikliği hangi abonelere iletelim? | [LiveStandingsObserver.java](../src/main/java/com/yazilimtasarim/backend/app/observers/tournament/LiveStandingsObserver.java) |
| [Singleton](#singleton) | Oluşturucu | Servisler aynı olay yayıncısını nasıl paylaşsın? | [TournamentPublisher.java](../src/main/java/com/yazilimtasarim/backend/app/events/tournament/TournamentPublisher.java) |
| [Factory Method](#factory-method) | Oluşturucu | CSV veya PDF nesnesini kim oluştursun? | [ReportCreator.java](../src/main/java/com/yazilimtasarim/backend/app/services/report/ReportCreator.java#L16) |
| [Builder](#builder) | Oluşturucu | Turnuva ayarlarını nasıl bir araya getirelim? | [Tournament.java](../src/main/java/com/yazilimtasarim/backend/app/models/tournament/Tournament.java#L51) |
| [Facade](#facade) | Yapısal | Controller birden çok işlemi nasıl başlatsın? | [TournamentFacade.java](../src/main/java/com/yazilimtasarim/backend/app/services/tournament/TournamentFacade.java) |
| [Repository](#repository) | Veri erişimi | SQL ve JPA sorguları nerede dursun? | [MatchRepository.java](../src/main/java/com/yazilimtasarim/backend/app/repositories/match/MatchRepository.java#L35) |
| [DTO](#dto) | Veri aktarımı | API hangi alanları alsın ve döndürsün? | [ScoreRequest.java](../src/main/java/com/yazilimtasarim/backend/app/http/requests/match/ScoreRequest.java) |

## Sonuç akışı

Masa hakemi, sürümü `0` olan bir maçta beyazın kazandığını bildiriyor. [ApiRoutes.java](../src/main/java/com/yazilimtasarim/backend/routes/ApiRoutes.java#L82) bu isteği `MatchController.score()` metoduna yönlendirir.

```http
PUT /api/maclar/42/sonuc HTTP/1.1
Authorization: Bearer <token>
Content-Type: application/json

{"sonuc":"BEYAZ","surum":0}
```

```mermaid
sequenceDiagram
    participant H as Masa hakemi
    participant C as MatchController
    participant F as TournamentFacade
    participant K as EnterScoreCommand
    participant R as MatchRepository
    participant P as TournamentPublisher
    participant O as LiveStandingsObserver
    participant W as TournamentSocket
    H->>C: PUT /api/maclar/42/sonuc
    C->>F: score(kullanıcı, 42, ScoreRequest)
    F->>F: Yetki, durum, tur ve sürüm kontrolü
    F->>K: execute(BEYAZ)
    K->>R: change(...)
    R-->>K: Sonuç ve geçmiş kaydı
    F->>P: score(SONUC_GIRILDI, maç, puan durumu)
    P-->>O: StandingsChanged
    Note over O,W: Veritabanı işlemi başarıyla tamamlandıktan sonra
    O->>W: broadcast(...)
    Note over W: Olay kuyruğa girer, ayrı iş parçacığı gönderir
    F-->>C: MatchResource
    C-->>H: 200 OK
```

1. **Girdi.** [Authenticate.java](../src/main/java/com/yazilimtasarim/backend/app/security/middleware/Authenticate.java) oturumu doğrular. [MatchController.java](../src/main/java/com/yazilimtasarim/backend/app/http/controllers/match/MatchController.java#L47) gövdeyi [FormRequest.java](../src/main/java/com/yazilimtasarim/backend/app/http/requests/FormRequest.java) üzerinden `ScoreRequest` nesnesine dönüştürür.
2. **Karar.** [TournamentFacade.java](../src/main/java/com/yazilimtasarim/backend/app/services/tournament/TournamentFacade.java#L119) turnuvayı kilitler. Hakem atamasını, turnuva durumunu, maçın geçerli tura ait olduğunu ve gönderilen sürümü kontrol eder. BAY maçına sonuç girilemez.
3. **Kayıt.** [EnterScoreCommand.java](../src/main/java/com/yazilimtasarim/backend/app/services/match/EnterScoreCommand.java) sonucu işler. [MatchRepository.java](../src/main/java/com/yazilimtasarim/backend/app/repositories/match/MatchRepository.java#L35) maçın sürümünü artırır ve eski değerle yeni değeri aynı veritabanı işlemi içinde saklar.
4. **Bildirim.** [TournamentFacade.java](../src/main/java/com/yazilimtasarim/backend/app/services/tournament/TournamentFacade.java#L154) sürüm değiştiyse puanları yeniden hesaplatır ve olayı yayınlar. [LiveStandingsObserver.java](../src/main/java/com/yazilimtasarim/backend/app/observers/tournament/LiveStandingsObserver.java) işlem başarıyla tamamlanınca WebSocket abonelerine güncel durumu iletir.

> **Aynı istek iki kez gelirse ne olur?** İlk kayıt sürümü `1` yapar. Eski `surum: 0` ile gelen ikinci istek `409 Conflict` alır. Güncel sürümle aynı sonuç gönderilirse komut değişiklik yapmaz. Yeni geçmiş satırı veya ikinci bir bildirim oluşmaz.

## Strategy

**Eşleştirme yöntemini değiştirme.** [PairingStrategy.java](../src/main/java/com/yazilimtasarim/backend/app/services/pairing/PairingStrategy.java) her algoritmanın uyguladığı `pair(seeds, history, round)` metodunu tanımlar. `type()` ise stratejinin hangi `Pairing` için olduğunu söyler. Stratejiler Spring bileşenidir. [RoundService.java](../src/main/java/com/yazilimtasarim/backend/app/services/round/RoundService.java#L35) onları liste olarak alır ve `Pairing` değerine göre eşler. Stratejisi olmayan veya iki stratejisi olan bir yöntem varsa uygulama açılmaz.

```java
var boards = strategies.get(t.getPairing()).pair(seeds, history, number);
validate(seeds, boards, history);
```

| Uygulama | Nasıl çalışır? |
|---|---|
| [DutchStrategy.java](../src/main/java/com/yazilimtasarim/backend/app/services/pairing/DutchStrategy.java#L15) | Temel Hollanda yönteminde puan gruplarını ve başlangıç sırasını kullanır. Sekiz kişilik ilk turda 1–5, 2–6, 3–7 ve 4–8 eşleşmelerini dener. |
| [RoundRobinStrategy.java](../src/main/java/com/yazilimtasarim/backend/app/services/pairing/RoundRobinStrategy.java#L15) | Bir konumu sabit tutup kalanları her tur döndürür. Tek sayıda oyuncu varsa boş konumla eşleşen oyuncu BAY geçer ve son sıraya yazılır. |

İlk sıralama Elo azalan, eşitlikte Türkçe ad sırası ve ardından kullanıcı kimliği ile belirlenir. [History.java](../src/main/java/com/yazilimtasarim/backend/app/services/pairing/History.java) önceki rakipleri ve BAY kayıtlarını izler. Her [Board.java](../src/main/java/com/yazilimtasarim/backend/app/services/pairing/Board.java) bir masayı temsil eder. İki yöntemin de ürettiği masalar kayıt öncesi aynı kontrollerden geçer.

Yönteme göre değişen küçük kurallar [Pairing.java](../src/main/java/com/yazilimtasarim/backend/app/models/tournament/Pairing.java) içindedir. `TournamentStatus` gibi her değer kendi davranışını tanımlar: `requireRounds()` gönderilen tur sayısını denetler, `roundCount()` toplam turu hesaplar, `label()` raporda görünen adı verir. Böylece başka sınıflarda "Hollanda mı, döner mi?" kontrolü kalmaz.

**Yeni bir yöntem eklemek için:**
1. `Pairing`'e yeni değeri ve üç davranışını ekle.
2. `PairingStrategy`'yi uygulayan yeni bir `@Component` sınıfı yaz. `RoundService` değişmez.
3. `schema.sql` içindeki `pairing` `CHECK` satırına yeni değeri ekle. Bugün yalnız `HOLLANDA` ve `DONER` kabul edilir.

## State

**Duruma göre işlem izni.** [TournamentStatus.java](../src/main/java/com/yazilimtasarim/backend/app/models/tournament/TournamentStatus.java) bir Java `enum` türüdür. Her durum kendi izin verdiği davranışları tanımlar. [Tournament.java](../src/main/java/com/yazilimtasarim/backend/app/models/tournament/Tournament.java#L114) geçişi `status.startRound()` ile mevcut duruma devreder. Dönen yeni durum, masa hakemi, oyuncu ve tur sayısı denetimleri geçtikten sonra atanır. Reddedilen turnuva eski durumunda kalır.

| Durum | İzin verilen işlemler | Örnek kural |
|---|---|---|
| `TASLAK` | Ayarları güncelleme, turnuvayı silme, hakem atama, çıkarma ve değiştirme, başvuru ve onay, ilk turu açma | İlk tur açılınca durum `DEVAM` olur. |
| `DEVAM` | Sonuç girişi, itiraz işlemleri, hakem değiştirme, yeni tur ve kapanış | `requireDraft()` ayar değişikliğini ve hakem çıkarmayı engeller. |
| `BITTI` | Yetki kapsamında görüntüleme ve rapor indirme | `startRound()` yeni tur açılmasını, `requireRefereeChange()` hakem değişikliğini engeller. |

Durum kontrolü tek başına yeterli değildir. Örneğin [TournamentFacade.java](../src/main/java/com/yazilimtasarim/backend/app/services/tournament/TournamentFacade.java#L56) kapanıştan önce baş hakem yetkisini, sonuç bekleyen maçları ve açık itirazları da kontrol eder.

## Command

**Sonucu kaydetme ve geri alma.** [ScoreCommand.java](../src/main/java/com/yazilimtasarim/backend/app/services/match/ScoreCommand.java) iki işlem tanımlar. [EnterScoreCommand.java](../src/main/java/com/yazilimtasarim/backend/app/services/match/EnterScoreCommand.java) bunları maç, işlemi yapan kullanıcı ve kayıt deposuyla birlikte uygular.

| Metot | Davranış |
|---|---|
| `execute(outcome)` | Geçerli sonucu kaydeder. Farklı bir sonuç girilmeden önce mevcut girişin geri alınmasını ister. |
| `undo()` | Son [ScoreEvent.java](../src/main/java/com/yazilimtasarim/backend/app/models/match/ScoreEvent.java) kaydının bir masa hakemi girişi olduğunu, sürümünü ve sonucunu doğrular. Önceki değeri yeni bir `GERI_AL` kaydıyla geri getirir. |

Geçmiş `score_history` tablosunda saklanır. Uygulama yeniden başlatıldığında da geri alma çalışır. Baş hakemin [TournamentFacade.java](../src/main/java/com/yazilimtasarim/backend/app/services/tournament/TournamentFacade.java#L145) içindeki `correct()` işlemi ayrı bir `DUZELTME` kaydı oluşturur. Masa hakemi bu düzeltmeyi geri alamaz.

## Observer

**Değişiklikleri abonelere iletme.** [TournamentPublisher.java](../src/main/java/com/yazilimtasarim/backend/app/events/tournament/TournamentPublisher.java) olayları Spring üzerinden yayınlar. Dinleyiciler `@TransactionalEventListener` ile veritabanı işleminin başarıyla tamamlanmasını bekler.

| Olay | Dinleyici | Alıcılar |
|---|---|---|
| `StandingsChanged` | [LiveStandingsObserver.java](../src/main/java/com/yazilimtasarim/backend/app/observers/tournament/LiveStandingsObserver.java) | İlgili turnuvanın yetkili aboneleri |
| `AppealChanged` | [RefereeObserver.java](../src/main/java/com/yazilimtasarim/backend/app/observers/tournament/RefereeObserver.java) | İlgili turnuvaya atanmış hakem aboneler |
| `RefereeRemoved` | [RefereeObserver.java](../src/main/java/com/yazilimtasarim/backend/app/observers/tournament/RefereeObserver.java) | Olay gönderilmez. Görevi biten hakemin canlı bağlantısı kapatılır |

[TournamentSocket.java](../src/main/java/com/yazilimtasarim/backend/app/services/live/TournamentSocket.java#L89) gönderimi tek iş parçacıklı bir sıraya alır, böylece sonucu giren istek yayını beklemez. Yeni abonelik de aynı sıradan geçer, bu yüzden abone ilk tablodan sonra eski bir olay almaz. Gönderim sırasında turnuva kimliğini, hakem kısıtını ve tokenın hâlâ geçerli olduğunu kontrol eder. Laravel’deki **Event** ve **Listener** ayrımı da yayıncıyla dinleyiciyi bu şekilde ayırır.

## Singleton

**Tek bir olay yayıncısını paylaşma.** Spring, `@Component` ile tanımlanan [TournamentPublisher.java](../src/main/java/com/yazilimtasarim/backend/app/events/tournament/TournamentPublisher.java) için varsayılan olarak uygulama bağlamı başına tek bir bean örneği oluşturur. [TournamentFacade.java](../src/main/java/com/yazilimtasarim/backend/app/services/tournament/TournamentFacade.java#L35) ve [AppealService.java](../src/main/java/com/yazilimtasarim/backend/app/services/appeal/AppealService.java#L27) bu örneği kurucu metotlarından alır.

Laravel’deki benzer kullanım `$app->singleton(...)` kaydıdır. Bu kapsam aynı uygulama bağlamı için geçerlidir. Ayrı çalışan iki sunucunun kendi yayıncı örnekleri vardır.

## Factory Method

**Rapor türüne göre nesne oluşturma.** [ReportService.java](../src/main/java/com/yazilimtasarim/backend/app/services/report/ReportService.java#L28) isteği yapan kişinin turnuvanın sahibi olduğunu ve turnuvanın bittiğini doğrular. İstenen formata göre bir üretici seçer. [ReportCreator.java](../src/main/java/com/yazilimtasarim/backend/app/services/report/ReportCreator.java#L16) ise dosya adı ve içerik türü gibi ortak işleri yürütür.

```java
protected abstract Report createReport();

public final File generate(ReportData data) throws IOException {
    String name = "matops-" + data.tournament().id() + "." + extension;
    return new File(name, mime, createReport().write(data));
}
```

| Format | `createReport()` metodunu uygulayan sınıf | Üretilen nesne |
|---|---|---|
| CSV | [CsvReportCreator.java](../src/main/java/com/yazilimtasarim/backend/app/services/report/CsvReportCreator.java) | [CsvReport.java](../src/main/java/com/yazilimtasarim/backend/app/services/report/CsvReport.java) |
| PDF | [PdfReportCreator.java](../src/main/java/com/yazilimtasarim/backend/app/services/report/PdfReportCreator.java) | [PdfReport.java](../src/main/java/com/yazilimtasarim/backend/app/services/report/PdfReport.java) |

İki çıktı sınıfı da [Report.java](../src/main/java/com/yazilimtasarim/backend/app/services/report/Report.java) arayüzünü uygular. [ReportData.java](../src/main/java/com/yazilimtasarim/backend/app/services/report/ReportData.java) turnuva bilgilerini, puan durumunu ve maçları taşır. Factory Method burada alt sınıfların uyguladığı `createReport()` metodudur.

## Builder

**Turnuvayı adım adım oluşturma.** [Tournament.java](../src/main/java/com/yazilimtasarim/backend/app/models/tournament/Tournament.java#L51) içindeki `Tournament.Builder` organizatör kimliğiyle başlar. [TournamentService.java](../src/main/java/com/yazilimtasarim/backend/app/services/tournament/TournamentService.java#L49) diğer ayarları amaçlarına göre gruplar.

```java
Tournament tournament = new Tournament.Builder(actor.getId())
        .details(request.ad(), request.tempo())
        .format(request.eslestirmeTuru(), request.turSayisi())
        .elo(request.minElo(), request.maxElo())
        .startsOn(request.baslangicTarihi(), Tournament.today())
        .build();
```

`build()` sırasında çağrılan [Tournament.java](../src/main/java/com/yazilimtasarim/backend/app/models/tournament/Tournament.java#L125) içindeki `configure()` Elo sınırlarını ve tur sayısını denetler. Örneğin minimum Elo değeri maksimumdan büyükse turnuva kaydedilmez. Tarih verildiyse `schedule()` geçmişte olmadığına da bakar.

## Facade

**Controller için tek giriş noktası.** [MatchController.java](../src/main/java/com/yazilimtasarim/backend/app/http/controllers/match/MatchController.java) isteği alır ve [TournamentFacade.java](../src/main/java/com/yazilimtasarim/backend/app/services/tournament/TournamentFacade.java) üzerinden ilgili işlemi başlatır. Facade yetki denetimini, veritabanı kilidini, servis çağrılarını ve olay yayınını bir araya getirir.

| Metotlar | Birlikte yürütülen işler |
|---|---|
| `start()`, `finish()` | Baş hakem kontrolü, tur veya kapanış kuralları ve güncel puanların yayını |
| `score()`, `undo()`, `correct()` | Maç erişimi, sürüm kontrolü, kayıt değişikliği ve bildirim |
| `standings()`, `games()`, `history()` | Görüntüleme yetkisi ve yanıt verisinin hazırlanması |

Laravel’deki statik `Facade` kullanımından farklı olarak burada controller, kurucusuna verilen bir servis nesnesini çağırır. Desenin amacı birden çok bileşenin kullanımını sadeleştirmektir.

## Repository

**Veri erişimini ayırma.** Servisler kayıtları metotlar üzerinden okur ve yazar. Örneğin `TournamentRepository` Spring Data JPA kullanır. `MatchRepository` ise `JdbcTemplate` ile sürüm kontrollü SQL sorgularını çalıştırır.

| Modül | Kaynak dosyaları | Sorumluluk |
|---|---|---|
| Hesap | [UserRepository.java](../src/main/java/com/yazilimtasarim/backend/app/repositories/auth/UserRepository.java) · [AccessTokenRepository.java](../src/main/java/com/yazilimtasarim/backend/app/repositories/auth/AccessTokenRepository.java) | Kullanıcılar ve oturum tokenları |
| Turnuva | [TournamentRepository.java](../src/main/java/com/yazilimtasarim/backend/app/repositories/tournament/TournamentRepository.java) | Turnuva kaydı ve değişiklik sırasında kilitleme |
| Başvuru | [RegistrationRepository.java](../src/main/java/com/yazilimtasarim/backend/app/repositories/registration/RegistrationRepository.java) | Oyuncu başvuruları ve onay durumu |
| Tur | [RoundRepository.java](../src/main/java/com/yazilimtasarim/backend/app/repositories/round/RoundRepository.java) | Başlangıç sıraları ve tur kayıtları |
| Maç | [MatchRepository.java](../src/main/java/com/yazilimtasarim/backend/app/repositories/match/MatchRepository.java) | Masalar, sonuçlar ve geçmiş |
| İtiraz | [AppealRepository.java](../src/main/java/com/yazilimtasarim/backend/app/repositories/appeal/AppealRepository.java) | İtirazlar, kararlar ve açık itiraz kontrolü |

## DTO

**API verisini tanımlama.** İstek sınıfları istemciden alınacak alanları, yanıt sınıfları dışarı gönderilecek alanları belirler. Laravel’deki **Form Request** ve **API Resource** ayrımını burada da görebilirsin.

| İşlem | İstek verisi | Yanıt verisi |
|---|---|---|
| Kayıt ve giriş | [RegisterRequest.java](../src/main/java/com/yazilimtasarim/backend/app/http/requests/auth/RegisterRequest.java) · [LoginRequest.java](../src/main/java/com/yazilimtasarim/backend/app/http/requests/auth/LoginRequest.java) | [UserResource.java](../src/main/java/com/yazilimtasarim/backend/app/http/resources/auth/UserResource.java) · [LoginResource.java](../src/main/java/com/yazilimtasarim/backend/app/http/resources/auth/LoginResource.java) |
| Turnuva ve hakem atama | [TournamentRequest.java](../src/main/java/com/yazilimtasarim/backend/app/http/requests/tournament/TournamentRequest.java) · [AssignRefereeRequest.java](../src/main/java/com/yazilimtasarim/backend/app/http/requests/tournament/AssignRefereeRequest.java) | [TournamentResource.java](../src/main/java/com/yazilimtasarim/backend/app/http/resources/tournament/TournamentResource.java) |
| Başvuru onayı | [ApproveRegistrationRequest.java](../src/main/java/com/yazilimtasarim/backend/app/http/requests/registration/ApproveRegistrationRequest.java) | [RegistrationResource.java](../src/main/java/com/yazilimtasarim/backend/app/http/resources/registration/RegistrationResource.java) |
| Sonuç girişi ve geçmiş | [ScoreRequest.java](../src/main/java/com/yazilimtasarim/backend/app/http/requests/match/ScoreRequest.java) | [MatchResource.java](../src/main/java/com/yazilimtasarim/backend/app/http/resources/match/MatchResource.java) · [ScoreResource.java](../src/main/java/com/yazilimtasarim/backend/app/http/resources/match/ScoreResource.java) |
| Tur ve sıralama | Tur numarası ve rota parametreleri | [RoundResource.java](../src/main/java/com/yazilimtasarim/backend/app/http/resources/round/RoundResource.java) · [StandingResource.java](../src/main/java/com/yazilimtasarim/backend/app/http/resources/round/StandingResource.java) |
| İtiraz ve karar | [StoreAppealRequest.java](../src/main/java/com/yazilimtasarim/backend/app/http/requests/appeal/StoreAppealRequest.java) · [DecisionRequest.java](../src/main/java/com/yazilimtasarim/backend/app/http/requests/appeal/DecisionRequest.java) | [AppealResource.java](../src/main/java/com/yazilimtasarim/backend/app/http/resources/appeal/AppealResource.java) |

Örneğin `ScoreRequest` yalnızca `sonuc` ve `surum` alanlarını taşır. Hakem kimliği doğrulanmış oturumdan, maç kimliği URL’den gelir. [MatchResource.java](../src/main/java/com/yazilimtasarim/backend/app/http/resources/match/MatchResource.java#L7) içindeki `from()` metodu maç kaydını API yanıtına dönüştürür.

## Test kodundaki desenler

Aşağıdakiler uygulamada değil, AI Test Agent'ın kodundadır ([11](11-ai-agent.md)). Bu yüzden yukarıdaki tabloda sayılmaz.

**Adapter: dış servisi kendi arayüzümüze uydurma.** Agent yalnız [YapayZeka.java](../src/test/java/com/yazilimtasarim/backend/agent/yapayzeka/YapayZeka.java) arayüzünü bilir ve `sor(soru, sema)` çağırır. [GeminiAdaptoru.java](../src/test/java/com/yazilimtasarim/backend/agent/yapayzeka/GeminiAdaptoru.java) bu çağrıyı Gemini'nin istek biçimine, gelen cevabı da `Cevap` kaydına çevirir. Servis değişirse yalnız yeni bir adaptör yazılır, testlerde yerine sahte bir servis konur. [YedekliYapayZeka.java](../src/test/java/com/yazilimtasarim/backend/agent/yapayzeka/YedekliYapayZeka.java) aynı arayüzle iki modeli sırayla dener, agent yedeğe geçildiğini fark etmez.

**Strategy: sonuç kontrolleri.** Her kontrol [SonucKontrolu.java](../src/test/java/com/yazilimtasarim/backend/agent/kontrol/SonucKontrolu.java) arayüzünü uygulayan ayrı bir sınıftır. Yeni kontrol eklemek `if` zincirini uzatmaz.

## Testler

| Kontrol etmek istediğin davranış | İlgili test |
|---|---|
| İlk tur eşleşmeleri, BAY, tekrar rakip ve renk dengesi | [PairingTest.java](../src/test/java/com/yazilimtasarim/backend/pairing/PairingTest.java#L24) |
| Yönteme bağlı kurallar: tur sayısı ve görünen ad | [PairingKurallariTest.java](../src/test/java/com/yazilimtasarim/backend/unit/PairingKurallariTest.java) |
| Hakem çıkarma ve değiştirme: hangi durumda, hangi rolle | [Fr06HakemDegistirmeTest.java](../src/test/java/com/yazilimtasarim/backend/unit/Fr06HakemDegistirmeTest.java) |
| Eksik veya çift strateji varken uygulamanın açılmaması | [Fr10StratejiDenetimiTest.java](../src/test/java/com/yazilimtasarim/backend/unit/Fr10StratejiDenetimiTest.java) |
| Kapalı durumlar, yetki, sonuç düzeltme ve eşzamanlı kayıtlar | [MatOpsApiTest.java](../src/test/java/com/yazilimtasarim/backend/MatOpsApiTest.java#L139) |
| Uygulama yeniden başlatıldığında geri alma | [RestartUndoTest.java](../src/test/java/com/yazilimtasarim/backend/match/RestartUndoTest.java#L27) |
| Özel WebSocket olayları ve uçtan uca turnuva akışı | [TournamentFlowTest.java](../src/test/java/com/yazilimtasarim/backend/delivery/TournamentFlowTest.java#L99) |
| Çok sayfalı PDF, BAY gösterimi ve CSV alanlarının kaçış kuralları | [ReportTest.java](../src/test/java/com/yazilimtasarim/backend/report/ReportTest.java#L19) |

Proje kökünde Java 17 ile tüm testleri çalıştırmak için `./mvnw test` komutunu kullan. Yalnızca eşleştirme ve geri alma örneklerini çalıştırmak için aşağıdaki komut yeterli.

```bash
./mvnw -Dtest=PairingTest,RestartUndoTest test
```

[↑ Desenlere dön](#desenler) · [Ana README](../README.md)
