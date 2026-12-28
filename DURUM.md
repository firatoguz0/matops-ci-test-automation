# Durum

Bu dosya kısa tutulur: nerede olduğumuz, sıradaki iş ve bekleyenler. Biten adımın ayrıntısı kendi prompt dosyasındadır.

**Son güncelleme:** 28.12.2026

## Neredeyiz
Adım 3 bitti: testler etiketlendi, pipeline `Build → Unit Test → Integration Test` GitHub Actions'ta yeşil, unit test kalınca durduğu da görüldü. Dal: `ci/test-asamalari` (`docs/pdd-temel` üzerinden açıldı), push edildi. `00`, `01`, `02`, `08`, `10` taslakları hâlâ onay bekliyor.

**Buradan devam:** adım 4 (`docs/prompts/04-mysql-ve-eksik-testler.md`), dal `test/eksik-testler`. Bölüm A bitti, integration testleri Actions'ta MySQL ile yeşil. Bölüm B ve üç hatanın düzeltmesi (`docs/prompts/04b-uc-hata.md`) bitti, Actions'ta MySQL ile yeşil. `docs/prompts/04c-log-ve-strateji.md` (hata logu ve Strategy düzenlemesi) bitti, Actions'ta MySQL ile yeşil. Bölüm C (hakem listesi ve başvuru durumu API'leri) bitti, Actions'ta MySQL ile yeşil. Buraya kadarki iş `main`'e birleştirildi (27.12.2026). Sırada adım 5 (`docs/prompts/05-docker-ve-deploy.md`), dal `ci/docker-deploy`: bölüm A (Docker paketi) ve B (Railway kurulumu, https://matops-production.up.railway.app) bitti. Bölüm C: `main`'e birleştirildi, Deploy yeşil, site açık. Kayıt, giriş ve kalıcı disk canlıda denendi. Adım 5 bitti, sırada adım 6 (`docs/prompts/06-giris-ve-ilk-selenium.md`): dal `feat/arayuz-giris`, bölüm A (arayüz iskeleti) ve B (Selenium testleri; kayıt, giriş ve liste ekranları) bitti. Bölüm C: `ci.yml`'e E2E aşaması yazıldı ve yerelde denendi, dal push edilmedi. Sırada push (onayla), Actions'ta dört yeşil kutu, sonra `main`'e birleştirme (yeniden onayla). Onaylanan görünüm: `docs/arayuz-taslagi.html`. 25 testin karşılaştırması `docs/07`'de. `deneme/unit-hatasi` dalı kanıttır, hiçbir yere birleştirilmez.

## Takvim
Hedef: 5-6 gün (karar 26.12.2026).

| Gün | Adımlar |
|---|---|
| 27 Aralık | 2, 3 ve 4 |
| 28 Aralık | 5 ve 6 |
| 29 Aralık | 7 |
| 30 Aralık | 8 |
| 31 Aralık | 9 ve 10 |
| 1 Ocak | Yedek gün, sunum provası |

Gecikirsek önce adım 9 kısılır. Kalan dokümanlar (`03`–`06`, `09`, `11`, `12`, modüller) ihtiyaç duyulduğu adımın başında yazılır.

## Yol haritası
| Adım | İş | Sonunda ne görürsün | Durum |
|---|---|---|---|
| 0 | Proje kurulumu ve ilk pipeline | Her push'ta çalışan testler | Tamam (26.12.2026) |
| 1 | Temel dokümanlar (`00`–`02`) | Gereksinimler ve kabul koşulları | Taslak, onay bekliyor |
| 2 | Test planı (`08`) ve pipeline (`10`) | Test düzeni ve aşama kuralları | Taslak, onay bekliyor |
| 3 | Build, unit ve integration aşamaları | Actions'ta birbirine bağlı üç kutu | Tamam (27.12.2026) |
| 4 | Gerçek MySQL ve eksik backend testleri | Boşlukları kapanmış test paketi | Tamam (27.12.2026) |
| 5 | Docker ve deploy | Canlı site, sürüm doğrulaması | Tamam (28.12.2026) |
| 6 | Arayüz iskeleti, giriş ekranı, ilk Selenium testi | Tarayıcıda kendi kendine giriş yapan test | Sürüyor (A ve B bitti, C push bekliyor) |
| 7 | Ana akış ekranları ve E2E-01. Prompt'a eklenecek: listede dolu turnuva kartları, role göre boş liste mesajı | Turnuva baştan sona tarayıcıda | – |
| 8 | AI Test Agent | Senaryo üreten ve rapor yazan aşama | – |
| 9 | P2 özellikler: itiraz, rapor, canlı puan, düzeltme | Tamamlanmış arayüz | – |
| 10 | İzlenebilirlik denetimi, bağımsız inceleme, sunum provası | Teslime hazır proje | – |

## Test durumu
| Seviye | Sayı | Not |
|---|---|---|
| Unit | 58 | MatOps'tan 11, yeni 47 |
| Integration | 43 | MatOps'tan 14, yeni 29. Pipeline'da MySQL 8.4, bilgisayarda H2 |
| E2E | 7 | Kayıt ve giriş. Bilgisayarda geçti, pipeline'da henüz çalışmadı |
| AI Agent | 0 | – |

Unit ve integration: 101/101 bilgisayarda geçti (28.12.2026), GitHub Actions'ta iki test aşaması da yeşil (27.12.2026).

## Bekleyen kararlar
Ayrıntısı `docs/02` "Açık sorular" bölümündedir. S-01…S-04 için itiraz gelmedi, önerilerle ilerleniyor; açık onay alınmadı.
- [ ] S-01: Kayıtta rol seçimi serbest kalsın
- [ ] S-02: Sayfa yenilenince oturum açık kalsın
- [ ] S-03: Başvuru reddetme kapsam dışı olsun
- [ ] S-04: Ana adreste yeni arayüz açılsın
- [ ] AI Agent için ücretsiz API mi, yerel model mi (`11`)

## Bilinen eksikler
Bilinen eksik yok.

## Alınan kararlar
- Deploy: Railway, uygulama ve MySQL birlikte. Ücretsiz plan (27.12.2026)
- Arayüz React + TypeScript (26.12.2026). Görünüm: yeşil tonları ve satranç taşları, logo ve vezir zümrüt, roller taşsız. Ahşap ve sarı denendi, seçilmedi (28.12.2026)
- Ayrı prompt kayıt defteri yok, kayıt prompt dosyasının sonunda (26.12.2026)
- Test kodu seviye klasörlerinde ve gereksinim numarasıyla durur, MatOps'tan gelen testler yerinde kalır (öneri, `08`)
- İki hedef birlikte karşılanır: AI Agent testinden geçip canlıya çıkan uygulama ve gösterilebilir tasarım desenleri. Ayrı gereksinim analizi belgesi yok (26.12.2026)
- Mimari ve tasarım desenleri korunur, değişiklik önce sorulur (26.12.2026)
- MatOps'tan gelen testler yeterli sayılmaz. Eksikler tamamlanır, gereken yerde `08`'deki listenin dışında da test yazılır, güncel liste `07`'de (27.12.2026)

## Ortam
- Proje yolu: `D:\oguzf\matops-ci-test-automation` (C sürücüsünde yer az, `D:\` ana dizinine yazılamıyor)
- Maven kütüphaneleri: `D:\oguzf\maven-repo` (`%USERPROFILE%\.m2\settings.xml`)
- JDK 21: `C:\Program Files\Java\jdk-21`. Her terminalde: `$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"`
- Docker kurulu değil. Uygulama yerelde Docker'sız açılır: `.\mvnw.cmd spring-boot:test-run` (H2, 26.12.2026'da denendi). MySQL testleri pipeline'da çalışır
- Arayüz: backend açıkken `frontend` klasöründe `npm run dev`, adres http://localhost:5173. npm önbelleği için: `$env:npm_config_cache = "D:\oguzf\npm-cache"`
- E2E: uygulama açıkken `.\mvnw.cmd test -Pe2e`. Chrome sürücüsünün önbelleği için: `$env:SE_CACHE_PATH = "D:\oguzf\selenium-cache"`
- `origin`: firatoguz0/matops-ci-test-automation, `upstream`: ugurhss/MatOps (yalnız okunur)
