# Prompt 04: Gerçek MySQL ve Eksik Backend Testleri (v1)

**Durum:** Onaylandı (27.12.2026). Bölüm A, B ve ara adım `04b-uc-hata.md` ile `04c-log-ve-strateji.md` tamam. Bölüm C de tamam, adım 4 bitti.
**Ekle:** `00-ai-working-rules.md`, `02-functional-requirements.md`, `07-traceability.md`, `08-test-plan.md`, `10-cicd-pipeline.md`
**Karşıladığı gereksinimler:** CI-03 (gerçek MySQL), `07`'deki "Tamamlanacak koşullar"

## Amaç
Integration testleri canlıdaki gibi MySQL ile çalışır ve hazır testlerin bıraktığı boşluklar kapanır. İş üç bölümdür, her bölümün sonunda durulur ve kullanıcıya gösterilir.

| Bölüm | İş | Neden bu sırada |
|---|---|---|
| A | Mevcut 14 integration testi MySQL'de | Hata çıkarsa sebebi veritabanıdır, yeni testlerle karışmaz |
| B | Var olan özelliklerin eksik testleri | `src/main` değişmez |
| C | İki yeni API: hakem listesi ve başvuru durumu | Kod yazılan tek bölüm, önce testi yazılır |

## Bu prompt onaylanınca izin verilen değişiklikler
Mevcut dosyalara dokunduğu için ayrıca yazıldı. Bunların dışındaki her mevcut sınıf, test veya yanıt değişikliği yeniden sorulur.

1. **`src/test/resources/application.properties`:** `spring.datasource.driver-class-name=org.h2.Driver` satırı silinir. Spring sürücüyü adresten kendisi bulur. Satır kalırsa MySQL adresi H2 sürücüsüyle açılmaya çalışılır ve hata verir. Sürücüyü pipeline'dan ezmek de olmaz, çünkü `RestartUndoTest` hep H2 kullanır.
2. **`02`'ye üç koşul eklenir.** İlk ikisi kodda bugün olan davranıştır, üçüncüsü yeni API'nin sınırıdır:
   - FR-11.7: Sonuç olarak `BAY` veya `OYNANMADI` gönderilir → 422 (I)
   - FR-13.3: Sonucu girilmemiş maça düzeltme yapılır → 409 (I)
   - FR-09.2: Başvurmamış oyuncu durumunu ister → 404, oyuncu olmayan ister → 403 (I)
3. **İki yeni API yolu** (bölüm C) ve bunların `api-test.html` ile `README.md` satırları.

## Prompt
```text
Rolün: Java, Spring Boot ve CI/CD bilen kıdemli geliştirici. Ekli
dokümanlar bağlayıcıdır.

0. Başlangıç
   - DURUM.md'yi oku. Çalışma dizini temiz mi bak, değilse dur ve sor.
   - ci/test-asamalari dalından test/eksik-testler dalını aç.
   - Değişiklikten önce 25 testin geçtiğini gör.

A. Integration aşamasında MySQL
   1. application.properties (test): sürücü satırını sil. 25 test
      bilgisayarda H2 ile yine geçmeli.
   2. ci.yml, integration işi:
      - services altında mysql:8.4. Veritabanı matops_test.
      - Geçici ve boş bir veritabanı olduğu için şifre yok
        (MYSQL_ALLOW_EMPTY_PASSWORD). Dosyaya şifre yazma.
      - Sağlık denetimi mysqladmin ping, -h 127.0.0.1 ile. Testler
        MySQL hazır olmadan başlamasın.
      - Bağlantı yalnız ortam değişkenleriyle: SPRING_DATASOURCE_URL,
        SPRING_DATASOURCE_USERNAME, SPRING_SQL_INIT_MODE=always.
        Son ayar olmazsa schema.sql yalnız H2'de çalışır, MySQL'de
        tablolar oluşmaz.
      - Kanıt adımı: testlerden sonra MySQL'deki matops_users satır
        sayısını sorgula, sayfaya yaz, 0 ise aşamayı durdur. Böylece
        testlerin fark edilmeden H2'de çalışması mümkün olmaz.
   3. Üç işteki action sürümlerini güncel ana sürüme yükselt (27.12.2026:
      checkout v7, setup-java v6, upload-artifact v7). Önce sürüm
      notlarında bizi etkileyen değişiklik var mı bak.
   4. Dur, anlat, push için onay iste. Actions'ta MySQL ile yeşil olmadan
      B'ye geçme. MySQL'de bir test kalırsa testi veya schema.sql'i
      değiştirme, nedenini bul ve anlat.

B. Var olan özelliklerin testleri
   Yerleşim ve yazım 08'deki gibi: unit/, integration/, destek/.
   Her sınıfta seviye ve gereksinim etiketi, her testte koşul numarasıyla
   başlayan Türkçe ad, gövdede Hazırlık, İşlem, Kontrol.

   destek/
   - TestVerisi: hazır kullanıcı, turnuva ve benzersiz e-posta. Unit
     testte User'ın ID'si veritabanından gelmez; ReflectionTestUtils ile
     ver, src/main'e metot ekleme. ID'siz baş hakemle ikinci atama hatası
     hiç oluşmaz, test yanlış yere geçer.
   - ApiIstemcisi: adresi dışarıdan alan, Java HttpClient kullanan küçük
     sınıf. Adım 6'da E2E testleri de bununla hazırlık yapacak.
   - Integration sınıfları TournamentFlowTest ile aynı @SpringBootTest
     ayarını kullansın, Spring her sınıf için yeniden açılmasın.

   unit/
   - Fr01KayitKurallariTest    FR-01.4
   - Fr04TurnuvaKurallariTest  FR-04.2, FR-04.3
   - Fr06HakemAtamaTest        FR-06.3, FR-06.4
   - Fr07EloSiniriTest         FR-07.2
   - Fr10TurKurallariTest      FR-10.3, FR-10.6, BR-08
   - Fr14PuanHesabiTest        FR-14.1
   - Fr18RaporSiralamasiTest   FR-18.1

   integration/
   - Fr01KayitTest             FR-01.2, FR-01.3
   - Fr02OturumTest            FR-02.2, FR-02.4
   - Fr10TurBaslatmaTest       FR-10.1, FR-10.3
   - Fr11SonucGirmeTest        FR-11.7
   - Fr12GeriAlmaTest          FR-12.2
   - Fr13DuzeltmeTest          FR-13.2, FR-13.3
   - Fr17ItirazTest            FR-17.1, BR-10

   Dikkat:
   - Süresi dolmuş token: 12 saat bekleme. AccessTokenRepository ile
     bitişi geçmişte olan bir kayıt ekle. Aynı yolla eklenen geçerli
     tokenın 200 aldığını da göster, yoksa 401 başka sebepten gelebilir.
   - Türkçe sıra: Elo'su eşit Cem, Çağrı, Sude, Şule kullan. Düz harf
     sıralaması Cem, Sude, Çağrı, Şule verir, yani test farkı yakalar.
   - FR-10.3'te 409'dan sonra turnuvanın TASLAK kaldığını da kontrol et.
   - Bu özellikler zaten var, testler ilk seferde geçebilir. Bu yüzden her
     sınıfta en az bir kuralı src/main'de geçici olarak boz, testin
     kaldığını gör, geri al. Sonunda src/main farkı boş olmalı.
   - Bir test gerçek bir hata bulursa testi gevşetme, dur ve anlat.
   Dur, anlat.

C. İki yeni API (önce test, sonra kod)
   1. GET /api/hakemler  (FR-06.1, FR-06.2)
      - Yalnız ORGANIZATOR, diğer roller 403.
      - Liste: id, ad, rol. E-posta yanıtta bulunmaz. Yalnız BAS_HAKEM ve
        MASA_HAKEMI, ada göre sıralı.
      - Yeni DTO: RefereeResource. Sorgu UserRepository'de, iş kuralı
        services katmanında.
   2. GET /api/turnuvalar/{id}/kayitlar/ben  (FR-09.1, FR-09.2)
      - Yalnız OYUNCU, diğer roller 403. Başvuru yoksa 404.
      - Yanıt mevcut RegistrationResource; onaylandi false ise "onay
        bekliyor" demektir.
   - Testler: integration/Fr06HakemListesiTest, Fr09BasvuruDurumuTest.
     Önce kaldıklarını gör, sonra kodu yaz.
   - MatOpsApiTest.testPage, ApiRoutes'taki her yolun api-test.html'de de
     olmasını ister. İki yolu oraya ve README tablosuna ekle, bu testi
     değiştirme.
   Dur, anlat.

D. Bitiş
   - Bilgisayarda unit, integration ve hepsini çalıştır. Unit ve
     integration toplamı hepsine eşit olmalı; değilse etiketsiz test vardır.
   - 07'yi yeni testlerle güncelle, 01'deki "Bugünkü durum" sütununu ve
     DURUM.md'yi düzelt.
   - Commit'ler ayrı: ci (MySQL), docs (yeni koşullar), test (destek ve
     unit), test (integration), feat (hakem listesi), feat (başvuru
     durumu), docs (kayıt). Mesaj tek satırdır, imza eklenmez.
   - Push için onay iste, Actions sonucunu kontrol et.

Yapma:
- MatOps'tan gelen 6 test dosyasını, schema.sql'i veya mevcut API
  yanıtlarını değiştirme.
- pom.xml'e paket ekleme (Testcontainers dahil).
- Docker, Selenium, deploy veya arayüz ekleme.
- main'e birleştirme veya upstream'e push yapma.
```

## Kabul kriterleri
**A**
- [x] Actions'ta Integration Test MySQL 8.4 ile yeşil, `matops_users` satır sayısı 0'dan büyük
- [x] Bilgisayarda testler MySQL olmadan, H2 ile çalışmaya devam ediyor
- [x] `ci.yml`'de şifre yok, kullanımdan kalkma uyarısı görünmüyor

**B**
- [x] `07`'deki eksiklerin hepsinin testi var (FR-06.1, FR-06.2, FR-09.1 bölüm C'de)
- [x] Her yeni sınıfın, kural bozulunca kaldığı görüldü
- [x] `src/main` değişmedi

**C**
- [x] İki API'nin testleri önce kaldı, sonra geçti
- [x] Hakem listesinde e-posta yok
- [x] `MatOpsApiTest` değişmeden geçiyor

**Genel**
- [x] MatOps'tan gelen 25 test değişmedi ve geçiyor
- [x] Bütün aşamalar Actions'ta yeşil

## Uygulama kaydı
| Tarih | Sürüm | Araç/model | Sonuç | Commit |
|---|---|---|---|---|
| 27.12.2026 | v1, bölüm A | Claude Code / Opus 5.6 | [Actions'ta](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52018577227) üç aşama yeşil, integration MySQL 8.4 ile 54 sn. `RestartUndoTest` kendi H2'siyle çalışır | `1fe515a`, `4bae531` |
| 27.12.2026 | v1, bölüm B | Claude Code / Opus 5.6 | Bilgisayarda unit 41, integration 30, toplam 71 geçti. 14 yeni sınıfın hepsi, kuralı bozulunca kaldı. [Actions'ta](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52023128843) MySQL ile de yeşil | `3733c3d`, `6365e2c` |
| 27.12.2026 | v1, bölüm C | Claude Code / Opus 5.6 | Yedi yeni test önce 404 ile kaldı, kod yazılınca geçti. Bilgisayarda unit 58, integration 42, toplam 100 geçti. [Actions'ta](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52143112088) MySQL ile de yeşil | `ef739c1`, `6f97927` |
