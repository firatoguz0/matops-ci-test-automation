# MatOps | Satranç turnuva yönetimi

MatOps, satranç turnuvalarını kayıt aşamasından sonuç raporuna kadar yöneten bir Spring Boot API'sidir. Tarayıcıdan denemek için `/api-test`, anlık puan ve itiraz bildirimleri için `/ws` kullanılır.

**[Tasarım desenleri rehberi](docs/tasarim-desenleri.md)** · [Sınıf ve dosya haritası](docs/tasarim-desenleri.md#desenler) · [Maç sonucunun uçtan uca akışı](docs/tasarim-desenleri.md#sonuç-akışı)

## Çalıştırma

ServBay MySQL açıkken proje kökünde aşağıdaki komutları çalıştır.

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
./mvnw spring-boot:run
```

Tarayıcıda [API test sayfasını](http://localhost:8080/api-test) aç. Servis varsayılan olarak yalnızca localhost üzerinden erişilir. ServBay ile port çakışırsa `SERVER_PORT=8081 ./mvnw spring-boot:run` ile başlatıp adresi 8081 olarak değiştir.

Maven Wrapper, Laravel'de Composer ile kurduğun bağımlılıkların Java karşılıklarını `pom.xml` üzerinden indirir. İlk derleme internet erişimi gerektirir. Testler şemayı ayrı bir H2 veritabanında kurar. Uçtan uca test geçici bir yerel HTTP portu açar.

```bash
./mvnw clean test
./mvnw -Dtest=TournamentFlowTest test
./mvnw clean package
"$JAVA_HOME/bin/java" -jar target/backend-0.0.1-SNAPSHOT.jar
```

İlk komut tüm testleri, ikinci komut yalnızca HTTP, WebSocket ve rapor senaryosunu çalıştırır. Son iki satır uygulamayı paketleyip başlatır. Aynı porttaki önceki uygulamayı önce durdur.

Varsayılan MySQL adresi `localhost:3306`, veritabanı `yazilimtasarim_db`. Bağlantı ayarları `src/main/resources/application.properties` içinde. Yerel parola Git dışında tutulan `config/application-local.properties` dosyasından okunur. Başka ortamda `DB_URL`, `DB_USERNAME` ve `DB_PASSWORD` kullanılabilir. Uygulama ilk açılışta yetkisi varsa veritabanını oluşturur. `schema.sql` eksik tabloları ekler, Hibernate eşlemeleri doğrular. Mevcut tablolar silinmez.

## Arayüz
Arayüz `frontend/` klasöründedir (React, TypeScript, Vite; Node.js 24). Geliştirirken backend açıkken ikinci bir terminalde:

```bash
cd frontend
npm ci
npm run dev
```

[http://localhost:5173](http://localhost:5173) açılır. Kod değişince sayfa kendiliğinden yenilenir, API istekleri 8080'e iletilir. `npm run build` ile derlenen arayüz, `./mvnw package` sırasında jar'ın içine girer ve ana adreste açılır.

Selenium testleri açık olan uygulamayı ekransız Chrome'da dener. Backend ve arayüz açıkken üçüncü bir terminalde:

```bash
./mvnw test -Pe2e
```

Varsayılan adres `http://localhost:5173`, başka adres için `-Dmatops.adres=...` eklenir. Kalan testin ekran görüntüsü `target/e2e-goruntuleri/` klasörüne yazılır.

## Geliştirici konsolu ve yerel test hesapları

[/](http://localhost:8080/) adresi, pakette arayüz yoksa geliştirici konsoluna yönlendirir. [/api-test](http://localhost:8080/api-test) sayfasının solunda HTTP işlemlerini ve WebSocket bağlantısını arayabilirsin. Bir işlemi seçtiğinde gerekli rolü, URL parametrelerini, JSON alanlarını, başlıkları ve yanıt alanlarını inceleyebilirsin. **Son yanıt** bölümü son gönderilen isteğin yolunu, HTTP durumunu ve süresini gösterir.

Seed hesaplarıyla üstten rol seçerek giriş yapmak için uygulamayı `local` profiliyle başlat.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
# Paketlenmiş uygulama için
"$JAVA_HOME/bin/java" -jar target/backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```

Seed dosyası hazırsa sayfa organizatör hesabıyla açılır. **Test rolü** seçimini değiştirmek ilgili seed hesabıyla gerçek bir oturum açar. **Seed hesabı** alanında oyuncular arasında geçiş yapabilirsin. **Örnek turnuva** seçimi isteklerdeki turnuva, maç ve sürüm alanlarını doldurur. Rol seçilince istek listesi o role göre süzülür. Bütün işlemleri incelemek için **Tüm rollere ait istekler** kutusunu işaretle. Turnuva durumları ve sunucudaki rol denetimleri her istekte geçerlidir.

Kolay giriş, yalnızca `local` profilinde ve geri döngü bağlantılarında çalışan `GET /api/dev/hesaplar` ve `POST /api/dev/giris` yollarını kullanır. Hesap listesi parola içermez. Giriş, yerel seed dosyasındaki bilgilerle normal kimlik doğrulamasından geçer. Diğer profillerde bu iki yol kapalıdır.

1. Yalnızca yerel geliştirme veritabanını kullanırken MatOps’u 8080 portunda çalıştır. Proje kökünde `python3 scripts/test-hesaplari.py` komutunu çalıştır. Bu işlem normal kayıt API’si üzerinden bir organizatör, bir baş hakem, bir masa hakemi ve sekiz oyuncu oluşturur. Ardından iki örnek turnuvayı hazırlar. Hesaplar ve turnuvalar veritabanında kalır. Yerel dosyayı korursan yeniden çalıştırma aynı kayıtları kullanır. Hazırlanmış turnuvalarda sonradan yaptığın işlemler korunur.
2. `local` profili açıksa sayfada doğrudan rolünü ve hesabını seç. Profil açık değilse **Test dosyası seç** ile yerel `config/matops-test.json` dosyasını açabilirsin. Dosya hesapların ortak test parolasını içerir. Dosyayı paylaşma ve Git’e ekleme.
3. Üst çubukta etkin kimliği ve rolü kontrol et. Dosya yöntemiyle giriş yapıyorsan **Hesaba geç** düğmesini kullan. **Dosyayı unut** yerel olarak seçilen dosyanın hesap listesini ve parolasını sekmeden temizler. **Çıkış yap** etkin tokenı iptal eder.
4. Canlı bildirimleri denemek için ikinci sekmede farklı bir hesap kullan. Aynı sekmede hesap değiştirdiğinde önceki WebSocket bağlantısı kapanır. **Canlı olaylar** bölümünde turnuva ID’sini girerek tekrar bağlan.

Seeder çıktısı turnuva ID’lerini ve kayıt sayılarını gösterir. Bu ID’ler yerel dosyanın `turnuvalar` alanında da tutulur. Hesapların tek başına oluşturulması turnuvaya hakem ataması sağlamaz. Örnek turnuvalarda atama ve oyuncu onayları seeder tarafından yapılır.

| Örnek turnuva | Oyuncu ve onaylı başvuru | Turlar ve maçlar | Hazır işlemler |
|---|---|---|---|
| `MatOps Demo HOLLANDA …` | 8 | 2 tur, 8 maç. İlk turun tamamı ve ikinci turdaki 2 maç sonuçlanmış | Puan durumu, sonuç girişi, geri alma ve itiraz denemeleri için `DEVAM` durumunda |
| `MatOps Demo DONER …` | 5 | 5 tur, 15 masa kaydı. 10 maç sonucu ve 5 BAY | `BITTI` durumunda. Organizatör CSV ve PDF sonuç raporu indirebilir |

Eşleşmeler normal tur başlatma API’siyle oluşturulur. Hollanda ilk turunda 1–5, 2–6, 3–7 ve 4–8 kontrol edilir. Döner sistemde tüm oyuncu çiftleri, tekrar rakip bulunmaması, BAY sayısı ve iki rapor formatı doğrulanır.

## İlk deneme

1. Yerel test hesaplarını kullan veya **Hesap oluştur** ile farklı e-posta adresleri kullanarak organizatör, baş hakem, masa hakemi ve oyuncu oluştur. Hakemlerin kullanıcı ID'lerini kaydet. Oyuncu için örneğin 1600 Elo gir. Parola 8–128 karakter olmalı.
2. Organizatör olarak giriş yap ve **Turnuva oluştur** örneğini gönder. Dönen turnuva ID'sini kullanarak **Hakem ata** işlemini her hakem için tekrarla. Gövdedeki `hakemId` kullanıcı ID'sidir.
3. Oyuncu olarak giriş yapıp **Turnuvaya başvur** işlemini seç. Turnuva ID'sini gir. Oyuncu ve Elo bilgileri oturumdan alınır.
4. Organizatör hesabına dön. **Başvuruları listele** ile başvuru ID'sini bul. **Başvuruyu onayla** işleminde bu ID'yi kullan.
5. En az iki oyuncuyu onayla. En az bir masa hakeminin atanmış olduğunu kontrol et, yoksa tur 409 ile reddedilir. Baş hakem hesabıyla **Tur başlat** işlemini seç. Turnuva ID'siyle birlikte ilk tur için 1 gir. Maç ID'lerini yanıttaki `maclar` alanından al.
6. Masa hakemiyle **Sonuç gir** işlemini seç. Maç ID'sini, sonucu ve maçın güncel sürümünü gir. **Puan durumu ve masalar** ile güncel sıralamayı kontrol et. **Tüm maçlar** geçmiş turları da gösterir.
7. **İtiraz kaydet** için maç ID'sini gir. Dönen itiraz ID'siyle **Baş hakeme ilet** işlemini yap. Baş hakem olarak **Karar ver** ile itirazı sonuçlandır.
8. Baş hakem olarak **Turnuvayı bitir** işlemini çağır. Başlamış tüm maçlar ve itirazlar sonuçlanmış olmalı. Baş hakem planlanan son turdan önce de tamamlanan turda turnuvayı kapatabilir. Kapanış geri alınamaz.
9. Organizatör hesabıyla **PDF / CSV indir** işlemini seç. **format** alanında PDF ve CSV seçeneklerini ayrı ayrı dene. Raporlar oynanan ve planlanan tur sayılarını, son sıralamayı, puanları ve tüm maçları içerir. Oyuncu adlarının yanındaki numaralar başlangıç sırasıdır.

Her oturumda token bellekte tutulur. Sayfayı yenilemek tarayıcıdaki kopyayı temizler. **Çıkış yap** sunucudaki tokenı iptal eder. API istemcisiyle çalışırken giriş yanıtındaki `token` değerini `Authorization: Bearer <token>` başlığıyla gönder. Token 12 saat geçerlidir.

## Roller ve canlı bildirimler

| Rol | Yetki |
|---|---|
| Organizatör | Kendi turnuvasını yönetir, hakem atar, başvuruları onaylar, sonuç raporu alır. |
| Baş hakem | Atandığı turnuvada tur açar, skor düzeltir, gelmeyen oyuncuyu çeker, iletilen itirazları karara bağlar, turnuvayı bitirir. |
| Masa hakemi | Atandığı turnuvanın güncel turunda skor girer ve geri alır. İtirazı kaydeder, çözer veya iletir. |
| Oyuncu | Kendi hesabıyla başvurur. Başlangıç listesine girdiği turnuvanın masalarını ve puanlarını izler. Başvurusunu geri çekebilir, süren turnuvadan çekilebilir. |

Kayıtta rol seçimi serbesttir. Hakem rolünü seçmek tek başına herhangi bir turnuvada işlem yetkisi vermez. Atama gerekir.

İki tarayıcı sekmesinde farklı hesaplarla oturum aç. Başka bir istemciden token aldıysan **Mevcut bir token kullan** alanına yapıştır. İlk sekmede **Canlı olaylar** bölümünde turnuva ID'sini gir ve **Bağlan** düğmesine bas. İkinci sekmede sonuç gir. İlk sekmede güncel puan tablosu görünür.

WebSocket istemcisi `ws://localhost:8080/ws` adresine bağlandıktan sonra ilk metin mesajı olarak `{"turnuvaId":1,"token":"<token>"}` gönderir. Token URL'ye yazılmaz. Her bağlantı tek turnuvayı izler. Başka turnuvaya geçmek için yeniden bağlan.

- `ABONE` ilk puan tablosunu döndürür. Turnuva sahibi, atanmış hakemler ve başlangıç listesindeki oyuncular `TUR_BASLADI`, `SONUC_GIRILDI`, `SONUC_GERI_ALINDI`, `SONUC_DUZELTILDI` ve `TURNUVA_BITTI` olaylarını alır.
- `ITIRAZ_ACILDI`, `ITIRAZ_ILETILDI` ve `ITIRAZ_COZULDU` yalnızca o turnuvaya atanmış hakemlere gönderilir.
- Yayın veritabanı işlemi başarıyla tamamlandıktan sonra yapılır. Geçersiz abonelik veya gönderim sırasında süresi dolmuş ya da iptal edilmiş token bağlantıyı 1008 koduyla kapatır. Yeniden bağlanınca güncel tablo gelir. Önceki olaylar yeniden oynatılmaz.

## Rotalar

| Yöntem | Yol | Yetki ve gövde |
|---|---|---|
| GET | `/` | Herkes, arayüz |
| GET | `/api-test` | Herkes, tarayıcı test sayfası |
| GET | `/api/durum` | Herkes, servis durumu ve çalışan sürüm |
| POST | `/api/kayit` | Herkes, `ad`, `email`, `sifre`, `rol` ve yalnız oyuncuda `elo` |
| POST | `/api/giris` | Herkes, `email` ve `sifre` |
| GET | `/api/ben` | Oturum sahibi |
| PUT | `/api/ben` | Oturum sahibi, `{"ad":"Ada","elo":1600}`. Elo yalnız oyuncuda gönderilir |
| GET | `/api/ben/turnuvalar` | Oturum sahibinin açtığı, hakem olduğu veya başvurduğu turnuvalar |
| PUT | `/api/ben/sifre` | Oturum sahibi, `{"eskiSifre":"...","yeniSifre":"..."}`. Diğer oturumları kapanır |
| POST | `/api/cikis` | Oturum sahibi |
| GET | `/api/oyuncular/{id}/istatistik` | Giriş yapmış kullanıcı. Toplamı herkes, turnuva dökümünü yalnız o turnuvanın puan durumunu görebilen görür |
| GET | `/api/turnuvalar` | Giriş yapmış kullanıcı |
| POST | `/api/turnuvalar` | Organizatör, aşağıdaki turnuva gövdesi |
| GET | `/api/turnuvalar/{id}` | Giriş yapmış kullanıcı |
| PUT | `/api/turnuvalar/{id}` | Turnuva sahibi, ayarların tamamı |
| GET | `/api/hakemler` | Organizatör, hakemlerin ID, ad ve rolü |
| POST | `/api/turnuvalar/{id}/hakemler` | Turnuva sahibi, `{"hakemId":2}` |
| POST | `/api/turnuvalar/{id}/kayitlar` | Oyuncu, gövdesiz |
| GET | `/api/turnuvalar/{id}/kayitlar` | Turnuva sahibi |
| GET | `/api/turnuvalar/{id}/kayitlar/ben` | Oyuncu, kendi başvurusu. `onaylandi` false ise onay bekliyor |
| DELETE | `/api/turnuvalar/{id}/kayitlar/ben` | Oyuncu, taslak turnuvadaki kendi başvurusunu geri çeker |
| PATCH | `/api/kayitlar/{id}` | Turnuva sahibi, `{"onaylandi":true}` |
| POST | `/api/turnuvalar/{id}/turlar?turNo=1` | Atanmış baş hakem, gövdesiz. En az bir masa hakemi atanmış olmalı |
| GET | `/api/turnuvalar/{id}/durum` | Turnuva sahibi, atanmış hakemler ve başlangıç listesine giren oyuncular |
| GET | `/api/turnuvalar/{id}/maclar` | Puan tablosuyla aynı yetkiler |
| PUT | `/api/maclar/{id}/sonuc` | Atanmış masa hakemi, `{"sonuc":"BEYAZ","surum":0}` |
| POST | `/api/maclar/{id}/geri-al?surum=1` | Atanmış masa hakemi, güncel turdaki son masa hakemi girişi |
| PATCH | `/api/maclar/{id}/sonuc` | Atanmış baş hakem, `{"sonuc":"BERABERE","surum":1}` |
| GET | `/api/maclar/{id}/gecmis` | Atanmış hakemler, en yeni kayıt başta |
| POST | `/api/maclar/{id}/itirazlar` | Atanmış masa hakemi, `{"aciklama":"Saat durdu"}` |
| GET | `/api/maclar/{id}/itirazlar` | Atanmış hakemler |
| GET | `/api/turnuvalar/{id}/itirazlar` | Atanmış hakemler, bütün turların itirazları |
| GET | `/api/turnuvalar/{id}/itirazlar/ben` | Oyuncu, yalnız kendi maçlarındaki itirazlar |
| POST | `/api/itirazlar/{id}/ilet` | Atanmış masa hakemi, açık itirazı baş hakeme iletir |
| PUT | `/api/itirazlar/{id}/karar` | Açık itirazda masa hakemi, iletilmiş itirazda baş hakem, `{"karar":"Saat değiştirildi"}` |
| POST | `/api/turnuvalar/{id}/cekil` | Turnuvanın oyuncusu, gövdesiz. Oynanmamış maçını rakibi kazanır, geri alınamaz |
| POST | `/api/turnuvalar/{id}/oyuncular/{oyuncuId}/cekil` | Atanmış baş hakem, gelmeyen oyuncuyu çeker |
| POST | `/api/turnuvalar/{id}/bitir` | Atanmış baş hakem, gövdesiz |
| GET | `/api/turnuvalar/{id}/rapor?format=pdf` | Bitmiş turnuvanın sahibi, `pdf` (varsayılan) veya `csv` |
| WebSocket | `/ws` | İlk mesajda turnuva ve token doğrulaması |

JSON gövdeleri için `Content-Type: application/json` gönder. Örnek turnuva gövdesi aşağıdaki gibidir.

```json
{
  "ad": "Bahar Kupası",
  "tempo": "15+10",
  "eslestirmeTuru": "HOLLANDA",
  "turSayisi": 5,
  "minElo": 1000,
  "maxElo": 2200
}
```

- Kayıtta `ORGANIZATOR`, `BAS_HAKEM`, `MASA_HAKEMI` veya `OYUNCU` seçilir. Bir organizatör yalnızca kendi turnuvasını yönetir. Taslağa bir baş hakem ve birden çok farklı masa hakemi atanabilir.
- `HOLLANDA` için tur sayısı zorunludur. `DONER` için tur sayısını gönderme. Onaylı oyuncu sayısı çiftse bir eksiği, tekse kendisi kadar tur açılabilir.
- Elo sınırları isteğe bağlıdır ve sınır değerleri kabul edilir. Yeni sınırlar mevcut bir başvuruyu dışlayamaz.
- Turnuva `TASLAK` olarak açılır. İlk tur açıldığında `DEVAM` durumuna geçer. Ayar, atama, başvuru ve onay kapanır. `BITTI` durumunda yalnızca okuma yapılır.
- Hatalar `status`, `message`, `errors` alanlarını taşır. Geçersiz JSON 400, oturum hatası 401, yetki hatası 403, eksik kaynak 404, yanlış yöntem 405, çakışma 409, yanlış içerik tipi 415 ve doğrulama hatası 422 döndürür.

## Eşleştirme ve sonuç kuralları

İlk turda onaylı oyuncular azalan Elo, Türkçe ad ve eşitlik sürerse kullanıcı ID'sine göre sıralanır. Başlangıç listesi veritabanına yazılır. Temel Hollanda yönteminde puan grupları başlangıç sırasına göre ikiye bölünür. Sekiz oyuncuda ilk eşleşmeler 1–5, 2–6, 3–7 ve 4–8 olur. Tek kalan oyuncu alt gruba geçer. Rakip tekrarında alternatifler denenir. Renk seçiminde önce beyaz ve siyah sayısı arasındaki fark, sonra son oynanan renk dikkate alınır. Eşleştirme bulunamazsa veya 100.000 arama adımı aşılırsa 409 döner ve tur kaydedilmez.

Döner sistemde bir konum sabit kalırken diğerleri her tur bir yer döner. Tek sayıda oyuncu varsa boş konumla eşleşen oyuncu BAY geçer. Hollanda yönteminde daha önce BAY almamış en düşük sıradaki uygun oyuncu seçilir.

Galibiyet ve BAY 1, beraberlik 0,5, yenilgi ve oynanmamış maç 0 puandır. BAY otomatik işlenir. Sonuçlar `BEYAZ`, `SIYAH`, `BERABERE` olabilir. Tüm sonuçlar girilmeden yeni tur açılmaz. Eşit puanda başlangıç sırası kullanılır. İtiraz kararı skoru kendiliğinden değiştirmez.

**Geçmiş tur düzeltmesi** yalnızca atanmış baş hakeme açıktır. Açılmış turların eşleşmeleri sabit kalır. Puanlar güncel sonuçlardan yeniden hesaplanır. Henüz açılmamış Hollanda turları düzeltilen puanları kullanır. Döner fikstür başlangıç sırasına bağlıdır. Baş hakem düzeltmesini masa hakemi geri alamaz.

**Tekrarlanan istekler** için test sayfası tur açarken `turNo`, sonuç girerken ve geri alırken `surum` gönderir. Bu alanları API istemcisinde de göndererek gecikmiş tekrarları önleyebilirsin. Baş hakem düzeltmesinde sürüm zorunludur. Uyuşmazlıkta 409 döner. Yazma işlemleri turnuva satırını kilitler. Skor ve eski/yeni sonuçları içeren geçmiş aynı veritabanı işleminde kaydedilir.

## Laravel karşılıkları

Java paket kökü `src/main/java/com/yazilimtasarim/backend/` altında.

| Dizin | Görev |
|---|---|
| `routes/ApiRoutes.java` | Laravel'deki `routes/api.php` gibi tüm HTTP yolları ve korunan rota grubu |
| `app/security/middleware/Authenticate.java` | Laravel'in `auth` middleware'i gibi tokenı doğrular ve kullanıcıyı isteğe ekler |
| `app/http/controllers` | İstek okuma ve yanıt döndürme |
| `app/http/requests` | Form Request doğrulaması |
| `app/http/resources` | İstemciye gönderilen JSON alanlarını belirleyen API Resource sınıfları |
| `app/models`, `app/repositories` | JPA modelleri ve veritabanı sorguları |
| `app/services` | İş kuralları, yetki kontrolleri ve işlemler |
| `app/exceptions/Handler.java` | Ortak JSON hata yanıtları |
| `app/events/tournament`, `app/observers/tournament` | Laravel Event ve Listener karşılıkları |
| `app/services/live` | WebSocket abonelik ve gönderim denetimi |
| `app/http/controllers/report`, `app/services/report` | Rapor isteği, PDF ve CSV oluşturucuları |
| `src/main/resources/schema.sql` | Veritabanı tablolarını ilk açılışta kuran SQL |
| `src/main/resources/api-test.html` | API test sayfası |

Her katmanda dosyalar ait oldukları modül adıyla gruplanır.

| Alt dizin | Servisler | Modeller ve tipler | Repository sınıfları |
|---|---|---|---|
| `auth/` | `AuthService`, `TokenService` | `User`, `Role`, `AccessToken` | `UserRepository`, `AccessTokenRepository` |
| `tournament/` | `TournamentService` | `Tournament`, `TournamentStatus`, `Pairing` | `TournamentRepository` |
| `registration/` | `RegistrationService` | `Registration` | `RegistrationRepository` |
| `round/` | `RoundService` | `Seed` | `RoundRepository` |
| `match/` | `EnterScoreCommand` | `Match`, `ScoreEvent`, `Outcome` | `MatchRepository` |
| `appeal/` | `AppealService` | `Appeal` | `AppealRepository` |

Örneğin giriş isteği `routes/ApiRoutes.java` üzerinden `app/http/controllers/auth/AuthController.java` dosyasına gelir. Controller, `app/http/requests/auth/LoginRequest.java` kurallarıyla girdiyi doğrular ve `app/services/auth/AuthService.java` dosyasındaki giriş işlemini çağırır. Yanıt alanlarını `app/http/resources/auth/LoginResource.java` belirler.

## Tasarım desenleri

[Ayrıntılı rehberde](docs/tasarim-desenleri.md) her desenin kaynak dosyalarını, kullanılan metotları ve davranışı sınayan testleri bulabilirsin.

- **Strategy** ile `RoundService`, `services/pairing` altındaki Hollanda veya döner eşleştirme yöntemini seçer.
- **State** ile `TournamentStatus` taslak işlemlerine, tur açmaya ve oyun işlemlerine izin verir veya bunları engeller.
- **Command** ile `EnterScoreCommand` sonucu girer ve geri alırken kalıcı geçmişteki önceki değeri yükler.
- **Facade** ile `TournamentFacade` tur, skor ve puan işlemlerinde yetkiyi, kilitleri ve servis çağrılarını yönetir.
- **Repository** sınıfları JPA ve JDBC sorgularını, **DTO** olarak kullanılan request ve resource sınıfları HTTP alanlarını kapsar.
- **Builder** ile `Tournament.Builder` turnuva bilgilerini adım adım toplar ve oluşturma sırasında Elo sınırlarını doğrular.

- **Observer** ile `LiveStandingsObserver` ve `RefereeObserver` farklı olayları dinleyip ilgili abonelere iletir.
- **Singleton** için Spring, uygulama bağlamında tek bir `TournamentPublisher` örneğini hem `TournamentFacade` hem de `AppealService` içine verir.
- **Factory Method** ile `ReportCreator.generate` dosya üretimini yönetir. `PdfReportCreator` ve `CsvReportCreator` kendi `createReport()` metotlarında uygun `Report` nesnesini oluşturur.

PDF için kullanılan DejaVu Sans yazı tipi ve lisansı `src/main/resources/fonts` içinde yer alır.
