# Prompt 05: Docker Paketi ve Deploy (v1)

**Durum:** Onaylandı (27.12.2026). Üç bölüm de tamam (28.12.2026), site yayında.
**Ekle:** `00-ai-working-rules.md`, `02-functional-requirements.md`, `10-cicd-pipeline.md`
**Karşıladığı gereksinimler:** CI-06, CI-07

## Amaç
Testlerden geçen paket, `main` dalında kendiliğinden internette yayına çıkar. Pipeline sitede gerçekten yeni sürümün çalıştığını kontrol eder. Bir test kalırsa site eski sürümle çalışmaya devam eder.

Platform **Railway**'dir: uygulama ve MySQL aynı yerde. Kart girilmez, ücretli plan seçilmez (karar 27.12.2026).

| Bölüm | İş | Kim |
|---|---|---|
| A | Sürüm bilgisi, Docker paketi ve paketin pipeline'da denenmesi | AI |
| B | Railway hesabı, MySQL, ayarlar ve anahtar | **Kullanıcı**, adımları AI yazar |
| C | Deploy aşaması, `main`'e birleştirme, canlı kontrol | AI, birleştirme onayla |

Her bölümün sonunda durulur. 30 günlük deneme hesap açılınca başladığı için B, A bitmeden yapılmaz.

## Yeni koşullar (`02`'ye eklenir)
| Koşul | Durum | Beklenen | Nerede denenir |
|---|---|---|---|
| CI-06.2 | Paket canlıdaki ayarlarla ve 512 MB bellekle açılır | Yanıt verir. HTTPS arkasından gelen canlı yayın bağlantısı kabul edilir | Pipeline, Integration Test |
| CI-07.2 | `/api/durum` istenir | Yanıtta `surum` bulunur | I |

## Bu prompt onaylanınca izin verilen değişiklikler
Bunların dışındaki her mevcut dosya değişikliği yeniden sorulur.

1. **`/api/durum` yanıtına `surum` eklenir** (`ApiRoutes`). Mevcut iki alan aynı kalır. Nedeni: eski sürüm de "çalışıyorum" diyebilir, yenisinin yayında olduğu ancak numaradan anlaşılır.
2. **`pom.xml`:** yalnız bir özellik, `<surum>yerel</surum>`. Paket eklenmez. Build aşaması buraya commit numarasını verir, numara paketin içine yazılır.
3. **`src/main/resources/application.properties`:** `matops.surum=@surum@` satırı.
4. **`scripts/test-hesaplari.py`:** `/api/durum` yanıtını birebir karşılaştırıyor, yeni alanla bozulur. Yalnız `durum` ve `proje` alanlarına bakacak.
5. **`api-test.html` ve `README.md`:** `/api/durum` satırına `surum` yazılır.
6. **`ci.yml`:** Build'e sürüm, Integration Test'e paket denemesi, sona Deploy işi.

Uygulamanın dışarıya açılması için kod değişmez. Adres, port ve vekil sunucu ayarı `Dockerfile` içinde ortam değişkeniyle verilir, bilgisayarda uygulama yalnız `localhost`'u dinlemeye devam eder.

## Prompt
```text
Rolün: Docker ve GitHub Actions bilen kıdemli geliştirici. Ekli dokümanlar
bağlayıcıdır. main'den açılan ci/docker-deploy dalında çalış.

A. Sürüm ve Docker paketi
   1. CI-06.2 ve CI-07.2'yi 02'ye ekle.
   2. integration/Ci07SurumTest: /api/durum'da durum, proje ve boş olmayan
      surum var mı. Kaldığını gör, sonra kodu yaz. Test ayar dosyası
      asıl dosyanın yerine geçtiği için surum'un varsayılanı "yerel" olsun.
   3. test-hesaplari.py, api-test.html ve README'yi güncelle.
   4. Dockerfile:
      - Yalnız Java çalıştırma ortamı (JRE 21) ve hazır jar. Maven yok:
        paket Docker içinde yeniden derlenmez, Build'in ürettiği kullanılır.
      - root olmayan kullanıcı.
      - SERVER_ADDRESS=0.0.0.0, port PORT değişkeninden, yoksa 8080.
      - SERVER_FORWARD_HEADERS_STRATEGY=framework. Site HTTPS, uygulama ise
        vekil sunucunun arkasında HTTP çalışır. Bu ayar olmazsa Spring
        canlı yayın bağlantısını başka siteden gelmiş sanıp reddedebilir.
      - Bellek sınırı 512 MB'a göre.
      - Şifre, adres veya anahtar yazılmaz. local profili açılmaz.
   5. scripts/surum-dogrula.sh <adres> <beklenen sürüm>: en çok 5 dakika
      /api/durum'u dener. Sürüm aynıysa 0, değilse 1 döner ve son yanıtı
      yazar.
   6. ci.yml:
      - Build: -Dsurum ile commit'in ilk 7 karakteri.
      - Integration Test, testlerden sonra: Build'in jar'ını indir, imajı
        hazırla, 512 MB sınırla ve MySQL ile aç. surum-dogrula.sh doğru
        sürümle geçmeli, yanlış sürümle kalmalı. /ws bağlantısını HTTPS
        vekil sunucu başlıklarıyla dene, 101 beklenir. Aynı denemenin
        ayar kapalıyken ne verdiğini bir kez göster.
        Bu adımlar adım 6'da E2E aşamasına taşınır.
   7. Bütün testleri çalıştır. Push için onay iste, Actions'ta yeşil gör.
      DUR ve anlat.

B. Railway (kullanıcı yapar, tek tek yaz ve bekle)
   1. Güncel ekranları Railway dokümanından kontrol et, sonra yaz:
      hesap, proje, MySQL, boş uygulama servisi, adres.
   2. MySQL imajının sürümüne bak. Pipeline 8.4 kullanıyor, canlı da 8.4
      olmalı. Farklıysa veri yazılmadan önce değiştirilir.
   3. DB_URL, DB_USERNAME ve DB_PASSWORD Railway'de MySQL servisine
      bağlanan değişkenlerdir. GitHub'a yazılmaz.
   4. GitHub'a kullanıcı girer: RAILWAY_TOKEN (Secret, yalnız bu projenin
      anahtarı), servis adı ve site adresi (Variable).
   Anahtarı sohbete yazdırma, isteme, dosyaya yazma. Kart isteyen bir ekran
   çıkarsa DUR ve kullanıcıya söyle.

C. Deploy aşaması
   1. ci.yml, deploy işi:
      - needs: integration. E2E (adım 6) ve AI Agent (adım 8) eklenince
        onların arkasına geçer.
      - Yalnız main'e push'ta çalışır. Pull request ve diğer dallarda
        "atlandı" görünür.
      - Aynı anda iki deploy yürümez, süren deploy yarıda kesilmez.
      - Build'in jar'ı ve Dockerfile Railway'e gönderilir. Railway CLI
        sürümü sabittir.
      - Ardından surum-dogrula.sh canlı adreste çalışır. Site adresi ve
        sürüm pipeline sayfasına yazılır.
   2. Dalda push et: Deploy'un atlandığını gör (CI-06.1'in dal hali).
   3. main'e birleştirmek için onay iste. Sonra canlıda dene: site açılıyor
      mu, kayıt ve giriş çalışıyor mu, canlı yayın bağlanıyor mu, /api/dev
      yolları kapalı mı.
   4. 10, 01, DURUM.md ve bu dosyanın kaydını güncelle. DUR ve anlat.

Yapma:
- Kart girme, ücretli plan veya ücretli servis önerme.
- schema.sql'i, mevcut testleri veya /api/durum dışındaki yanıtları değiştirme.
- Selenium, arayüz, AI Agent veya docker compose ekleme.
- Canlı veritabanına test verisi basan otomatik adım ekleme.
- upstream'e push yapma. Commit'e imza ekleme.
```

## Kabul kriterleri
**A**
- [x] `Ci07SurumTest` önce kaldı, sonra geçti. Mevcut 100 test değişmeden geçiyor
- [x] Docker paketi Actions'ta 512 MB ile açıldı, doğru sürümü verdi
- [x] `surum-dogrula.sh` yanlış sürümde kaldı
- [x] HTTPS arkasından gelen `/ws` bağlantısı kabul edildi

**B**
- [ ] Kart girilmedi, repoda ve loglarda anahtar yok
- [x] Canlı MySQL sürümü 8.4

**C**
- [x] Dalda Deploy atlandı, `main`'de çalıştı
- [x] Canlı `/api/durum` son commit'in numarasını veriyor
- [x] Sitede kayıt, giriş ve canlı yayın çalışıyor, `/api/dev` kapalı

## Riskler
| Risk | Önlem |
|---|---|
| Ücretsiz kullanım hakkı biter, site durur | Kullanılmayan günlerde servisler kapatılır. Sunumdan önce kalan hak kontrol edilir |
| Railway GitHub hesabını doğrulamaz, dışarı çıkan ağ kısıtlanır | Uygulama yalnız aynı projedeki MySQL'e bağlanır. B'de denenir, sorun olursa durulur |
| 30 gün sonunda ücretsiz plana geçilir: 0,5 GB bellek, boş kalınca uyku | Paket 512 MB ile denenir. Uyuyan sitenin ilk isteği geç yanıtlanır veya bir kez hata verebilir |
| Kayıtta herkes organizatör seçebilir (S-01) ve site herkese açıktır | Gerçek kişi verisi girilmez |

## Uygulama kaydı
| Tarih | Sürüm | Araç/model | Sonuç | Commit |
|---|---|---|---|---|
| 27.12.2026 | v1, bölüm A | Claude Code / Opus 5.6 | Bilgisayarda unit 58, integration 43, toplam 101 geçti. Gerçek jar H2 ile açıldı: vekil sunucu ayarı kapalıyken `/ws` 403, açıkken 101 verdi, yanlış sürüm yakalandı. [Actions'ta](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52147627308) Docker paketi MySQL 8.4 ve 512 MB ile açıldı, bütün denetimler yeşil | `cb11918`, `f35db00` |
| 27.12.2026 | v1, bölüm B | Kullanıcı, adımlar Claude Code / Opus 5.6 | Railway'de `mysql` ve boş `matops` servisi kuruldu, site adresi alındı. Hazır MySQL şablonu 9 kurduğu için `mysql:8.4` Docker imajı, kalıcı disk ve küçük önbellekle eklendi. Veritabanı şifresi yalnız Railway'de, `matops` ona bağlantıyla ulaşıyor. GitHub'a `RAILWAY_TOKEN` (Secret), `RAILWAY_SERVICE` ve `SITE_ADRESI` (Variable) girildi | – |
| 28.12.2026 | v1, bölüm C | Claude Code / Opus 5.6 | [Dalda](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52184643021) Deploy atlandı, [`main`'de](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52186097076) çalıştı: gönderim 52 sn, canlı sürüm `206672c`. Canlıda `/ws` kendi sitemizden 101, başka siteden 403, `/api/dev` yolları 404. Kullanıcı sitede kayıt olup giriş yaptı, MySQL yeniden kurulunca (Redeploy) aynı hesapla yine girebildi: kalıcı disk çalışıyor | `125ea27` |
