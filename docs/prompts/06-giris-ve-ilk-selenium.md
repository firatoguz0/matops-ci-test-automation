# Prompt 06: Giriş Ekranı ve İlk Selenium Testleri (v1)

**Durum:** Onaylandı (28.12.2026). Tamamlandı.
**Ekle:** `00-ai-working-rules.md`, `02-functional-requirements.md`, `08-test-plan.md`, `10-cicd-pipeline.md`, `arayuz-taslagi.html`
**Karşıladığı gereksinimler:** FR-01, FR-02 (arayüz), FR-05'in liste kısmı, NFR-02, CI-04

## Amaç
Kullanıcı siteye girince gerçek bir arayüz görür: kayıt olur, giriş yapar, turnuva listesine ulaşır. Selenium aynı işi tarayıcıda kendiliğinden yapar. Bu testler kalırsa pipeline durur ve site eski sürümle çalışmaya devam eder.

| Bölüm | İş | Sonunda ne görürsün |
|---|---|---|
| A | Arayüz iskeleti, renkler, taşlar ve pakete girmesi | Ana adreste boş ama tasarımlı giriş sayfası |
| B | Selenium testleri, sonra kayıt, giriş ve liste ekranları | Kendi kendine açılıp giriş yapan tarayıcı |
| C | Pipeline'da E2E aşaması, `main`'e birleştirme | Actions'ta dördüncü kutu, canlıda yeni arayüz |

Her bölümün sonunda durulur.

**Bu adımda yok:** turnuva oluşturma, detay, başvuru, hakem, maç ve puan ekranları (adım 7). Listede yalnız turnuvanın adı ve durumu görünür.

## Onayınla kesinleşecek kararlar
| No | Karar | Neden |
|---|---|---|
| S-02 | Sayfa yenilenince oturum açık kalır, sekme kapanınca biter (`sessionStorage`) | Yenileyince çıkış yapmak can sıkıcıdır. Kalıcı saklamak ise ortak bilgisayarda risklidir |
| S-04 | Ana adreste yeni arayüz açılır, API sayfası `/api-test` adresinde kalır | Site ziyaretçisi API deneme sayfasını görmemeli |

## Yeni koşullar (`02`'ye eklenir)
| Koşul | Durum | Beklenen | Seviye |
|---|---|---|---|
| FR-02.5 | Giriş yapan kullanıcı sayfayı yeniler | Oturum açık kalır | E |
| FR-02.6 | Kullanıcı çıkış yapar | Giriş ekranı gelir, yenileyince de liste açılmaz | E |

## Yeni paketler
| Paket | Ne işe yarar | Nerede kalır |
|---|---|---|
| `react`, `react-dom` | Ekranları oluşturur | Arayüzde |
| `typescript`, `@types/react`, `@types/react-dom` | Yazım ve tür hatalarını derlerken yakalar | Yalnız geliştirmede |
| `vite`, `@vitejs/plugin-react` | Arayüzü derler, geliştirirken anında gösterir | Yalnız geliştirmede |
| `selenium-java` | Testte tarayıcıyı yönetir | Yalnız testte |

Hazır tasarım kütüphanesi, sayfa yönlendirme paketi ve ayrı bir arayüz test aracı eklenmez. Bu adımdaki üç ekran için gerekmiyorlar.

## Tasarım kuralları (adım 7 ve 9'da da geçerli)
Onaylanan görünüm: [arayuz-taslagi.html](../arayuz-taslagi.html), tarayıcıda açılır. Liste ve turnuva ekranında sonraki karar geçerlidir: prompt 07, bölüm C2.

| Renk | Değer | Nerede |
|---|---|---|
| Koyu yeşil | `#102f2b` | Üst çubuk, giriş ekranının sol tarafı, siyah oyuncu |
| Yeşil | `#086749` | Ana düğme, seçili öğe |
| Açık yeşil | `#e4f5eb` | Sonuç kutusu, durum etiketi |
| Zemin / kart | `#f3f6f5` / `#ffffff` | Sayfa ve kutular |
| Yazı / ikincil yazı | `#162f31` / `#435859` | Metinler |
| Zümrüt | `#3fc380` | Yalnız koyu zeminde: logodaki at ve tahtadaki vezir |
| Tahta kareleri | `#1d4a42` / `#17403a` | Giriş ekranındaki tahta |
| Çizgi | `#6b837d` | Yazı kutusu ve seçilebilir öğe kenarı |
| Kırmızı | `#a32d2d` | Yalnız hata |

- Yazının zeminle kontrastı en az 4,5, düğme ve kutu kenarının en az 3 olur.
- Her bölümde en çok bir ana düğme (dolu yeşil) bulunur.
- Taşlar: logoda at, giriş ekranındaki tahtada açık yeşil at, kale, piyon ve zümrüt vezir, maçlarda isim yanında beyaz ve siyah piyon, tur göstergesinde piyon ve vezir, boş listede piyon, yüklenirken at, hatada devrik şah. Roller yalnız yazıdır.
- Taşlar kodun içinde SVG'dir. Taşın yanında her zaman yazı bulunur.
- Dar ekranda yan yana bölümler alt alta gelir, 360 px'te taşma olmaz.

## Bu prompt onaylanınca izin verilen değişiklikler
Bunların dışındaki her mevcut dosya değişikliği yeniden sorulur.

1. **`ApiRoutes`:** yalnız `/` satırı. Pakette arayüz varsa onu açar, yoksa bugünkü gibi `/api-test`'e yönlendirir. Mevcut test, arayüz paketlenmeden çalıştığı için **değişmeden** geçer.
2. **`pom.xml`:**
   - `selenium-java`, yalnız test için.
   - Derlenmiş arayüz (`frontend/dist`) paketlenirken jar'a kopyalanır.
   - E2E testleri normal test komutundan çıkarılır, `-Pe2e` ile çalışır. Yoksa her `clean test` bir tarayıcı ve açık bir uygulama isterdi.
3. **`ci.yml`:** Build'e arayüz derlemesi, yeni E2E işi. Docker paketinin denemesi Integration'dan E2E'ye taşınır. Deploy E2E'yi bekler.
4. **`.gitignore`:** `node_modules` ve `dist`.
5. **`README.md`:** arayüzü açma ve E2E çalıştırma komutları.

## Prompt
```text
Rolün: React, TypeScript ve Selenium bilen kıdemli geliştirici. Ekli
dokümanlar bağlayıcıdır. main'den açılan feat/arayuz-giris dalında çalış.

A. İskelet
   1. frontend/ klasörünü Vite, React ve TypeScript ile kur. Sürümler
      package-lock.json ile sabitlenir. TypeScript strict, any yok.
   2. Düzen: src/screens, src/services, src/components. Ekran API'yi
      doğrudan çağırmaz, services üzerinden çağırır.
   3. Renkler tek dosyada CSS değişkeni olur. Taslaktaki taşları Tas
      bileşenine al. Ortak UstCubuk ve Durum (yükleniyor, hata, boş)
      bileşenlerini yaz.
   4. Geliştirirken Vite, /api ve /ws isteklerini 8080'e iletir. Backend'e
      CORS ayarı eklenmez.
   5. frontend/dist paketlenirken jar'a girsin, test aşamasında girmesin.
      ApiRoutes'taki / satırını izin listesindeki gibi değiştir.
   6. Bütün mevcut testler değişmeden geçmeli. Paketi aç: / arayüzü,
      /api-test API sayfasını, olmayan /api yolu yine 404 vermeli.
      DUR ve anlat.

B. Testler ve ekranlar
   1. FR-02.5 ve FR-02.6'yı 02'ye ekle.
   2. Önce testler:
      - destek/TarayiciTesti: tarayıcıyı ekransız açar ve kapatır. Adres
        matops.adres ile verilir, yoksa http://localhost:5173. Bilgisayarda
        da pipeline'da da Chrome, her testte boş ve geçici bir profille.
        Test kalırsa ekran görüntüsünü target/e2e-goruntuleri/ içine
        kaydeder.
      - e2e/sayfalar: GirisSayfasi, KayitSayfasi, TurnuvalarSayfasi
        (Page Object).
      - e2e/Fr01KayitTest: FR-01.1, FR-01.3.
      - e2e/Fr02GirisTest: FR-02.1, FR-02.2, FR-02.5, FR-02.6.
      - Öğeler data-testid ile bulunur. Thread.sleep yok, koşul beklenir.
      - Her test kendi kullanıcısını API ile oluşturur, FR-01 hariç.
      - Selenium'un kullanım istatistiği göndermesi kapatılır
        (SE_AVOID_STATS).
      Testlerin beklenen nedenle kaldığını gör.
   3. Kayıt ekranı: rol seçimi, ad, e-posta, şifre. Elo yalnız Oyuncu
      seçiliyken görünür ve gönderilir. Kayıttan sonra giriş ekranına
      döner ve "Kayıt tamamlandı" der.
   4. Giriş ekranı: hatada sunucunun mesajını gösterir, e-posta kutuda
      kalır, şifre temizlenir. Gönderirken düğme ikinci kez basılamaz.
   5. Alan hataları (422) ilgili kutunun altında görünür ve ekran
      okuyucuya bağlanır. Hangi alanın hatalı olduğunu sunucu söyler,
      Türkçe metni arayüz yazar.
   6. Liste ekranı: turnuvanın adı ve durumu; yükleniyor, boş ve hata
      durumları. Üst çubukta ad, rol ve Çıkış.
   7. API 401 dönerse oturum silinir, giriş ekranı açılır (FR-02.4).
      Token yalnız sessionStorage'dadır, adrese ve loga yazılmaz.
   8. Bütün testler geçsin. Giriş düğmesini geçici olarak boz, E2E'nin
      kaldığını ve ekran görüntüsünü gör, geri al. DUR ve anlat.

C. Pipeline
   1. Build: arayüzü npm ci ile kur, tür denetimini yap, derle, sonra jar.
   2. e2e işi, needs: integration: Build'in jar'ını MySQL 8.4 ve 512 MB ile
      Docker'da aç, adım 5'teki sürüm ve canlı yayın denetimlerini burada
      yap, sonra E2E testlerini ekransız Chrome'da çalıştır.
   3. Sonuç tablosu sayfaya yazılır. Test kalırsa ekran görüntüleri ve
      paketin logu görülebilir.
   4. deploy işi needs: e2e olur.
   5. Push için onay iste, dalda dört kutu yeşil ve Deploy atlanmış olmalı.
      main'e birleştirmek için yeniden onay iste. Canlıda ana adresi ve
      /api-test'i kontrol et.
   6. 01, 07, 08, 10, DURUM.md ve bu dosyanın kaydını güncelle. DUR ve anlat.

Yapma:
- Turnuva detayı, oluşturma, maç veya puan ekranı yazma.
- Listede olmayan paket, dış font veya dış adresten dosya ekleme.
- Mevcut testleri, API yanıtlarını veya schema.sql'i değiştirme.
- Canlı siteye test verisi basan otomatik adım ekleme.
- upstream'e push yapma. Commit'e imza ekleme.
```

## Kabul kriterleri
**A**
- [x] Mevcut 101 test değişmeden geçiyor
- [x] Paket açılınca `/` arayüzü, `/api-test` API sayfasını gösteriyor

**B**
- [x] 6 E2E koşulu önce kaldı, sonra geçti
- [x] Bozulan giriş düğmesini E2E yakaladı ve ekran görüntüsü bıraktı
- [x] Ekranlar 360 px genişlikte ve klavyeyle kullanılabiliyor

**C**
- [x] Actions'ta E2E aşaması yeşil, Deploy onu bekliyor
- [x] Canlı ana adreste yeni arayüz açılıyor

## Riskler
| Risk | Önlem |
|---|---|
| E2E testleri bazen geçip bazen kalır | Sabit süre beklenmez, öğenin görünmesi beklenir. Her test kendi verisini kullanır |
| İlk çalıştırmada tarayıcı sürücüsü indirilir | Selenium kendisi indirir, önbellek `D:` sürücüsüne alınır |
| Pipeline uzar | E2E'de yalnız kullanıcı akışı denenir, kuralların ayrıntısı unit ve integration'da kalır |

## Uygulama kaydı
| Tarih | Sürüm | Araç/model | Sonuç | Commit |
|---|---|---|---|---|
| 28.12.2026 | v1, bölüm A | Claude Code / Opus 5.6 | Arayüz iskeleti kuruldu ve jar'a girdi. 101 test değişmeden geçti. Gerçek paket H2 ile açıldı: `/` arayüz, `/api-test` API sayfası, olmayan yol 404, `/ws` 101. 360 px'te taşma yok | `49aad06` |
| 28.12.2026 | v1, bölüm B1 | Claude Code / Opus 5.6 | Selenium, `-Pe2e` profili ve 6 koşul için 7 E2E testi yazıldı. 7'si de beklenen nedenle kaldı: giriş formu yok. Eski 101 test geçti. Onayla iki satır düzeltildi: Vite `127.0.0.1` dinler, `ApiIstemcisi` HTTP/1.1 kullanır. Yoksa testler 5173'te kullanıcı hazırlayamıyordu | `070c254` |
| 28.12.2026 | v1, bölüm B2 | Claude Code / Opus 5.6 | Kayıt, giriş ve liste ekranları yazıldı, 7 E2E testi geçti. Giriş düğmesi bozulunca `Fr02GirisTest`'in 5 testi kaldı ve ekran görüntüsü bıraktı, geri alındı. 360 px, klavye, hata durumu ve geçersiz oturum elle denendi. Denemede iki kusur bulunup düzeltildi: boş formda yalnız Elo hatası görünüyordu, çok hızlı iki basış kaydı iki kez gönderiyordu | `cc7f2c8` |
| 28.12.2026 | v1, bölüm C (dal) | Claude Code / Opus 5.6 | Actions'ta Build, Unit, Integration ve E2E yeşil, Deploy atlandı. E2E aşaması Docker paketini MySQL ile açıp 85 saniyede bitti. [Çalıştırma](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52359816589) | `4d7bf5d` |
| 28.12.2026 | v1, bölüm C (`main`) | Claude Code / Opus 5.6 | `main`'e birleştirildi, beş aşama yeşil, 6 dakikada canlıya çıktı. Canlıda `/` yeni arayüzü, `/api-test` API sayfasını açıyor, olmayan yol 404, sürüm `49a737d`. [Çalıştırma](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52363427487) | `49a737d` |
