# Durum

Bu dosya kısa tutulur: nerede olduğumuz, sıradaki iş ve bekleyenler. Biten adımın ayrıntısı kendi prompt dosyasındadır.

**Son güncelleme:** 01.01.2027

## Neredeyiz
Adım 0 ve 3-7 bitti, hepsi `main`'de. Pipeline `Build → Unit → Integration → E2E → Deploy` yeşil. Canlıda turnuva açılıştan bitişe kadar ekrandan oynanıyor: https://matops-production.up.railway.app (sürüm `0b527af`, 31.12.2026). `00`, `01`, `02`, `08`, `10` taslakları onay bekliyor.

**Buradan devam:** adım 8, AI Test Agent, `main`'de. `06`, `11` ve prompt 08 onaylandı (01.01.2027).
1. Bölüm A bitti: agent yapay zekâ olmadan 10 onaylı senaryoyu deniyor, karar veriyor, rapor yazıyor. Bilerek bozulan iki kopyada durdu.
2. Bölüm B bitti: senaryoları Gemini yazıyor, asıl model çalışmazsa yedeğe geçiliyor. Hydrogen'in 15 senaryosu denendi, 25/25 geçti. 5'i gerçekten denenmemiş durumlardı.
   Bölüm C bitti: agent sonuçları yorumlatıyor, en çok 5 takip senaryosu deniyor, 500 hatasının logunu inceliyor. Gerçek modelle 30/30 geçti (yedek Helium, 6 dakika).
   Bölüm D: agent pipeline'da çalışıyor ([çalışma](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/53126269910)). Anahtarsız 10/10, anahtarlı (Hydrogen) 30/30 geçti. Anahtar GitHub Secrets'ta.
   `main`'e birleştirildi (`0ad3587`), agent orada da geçti. **Yalnız Deploy bekliyor:** Railway ücretsiz planlarda yayını geçici olarak durdurdu ("Limited Access"). Canlıda hâlâ `0b527af` var, adım 9'un özellikleri orada yok.
   **Adım 8'de kalan:** sarı uyarı kalkınca [son `main` çalışmasında](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/53167299236) yalnız Deploy yeniden başlatılır, canlı sürümün `7179cb3` olduğu doğrulanır. O zamana kadar Railway'de Restart/Redeploy yapılmaz.
   **Şimdi:** adım 9. Bölüm A `main`'de (`7179cb3`), profil sayfası `feat/profil-sayfasi` dalında (push edilmedi). Hakem müsaitliği, taslak silme, yeni tasarım, canlı puan, rapor indirme, geçmiş turlar, itiraz, sonuç düzeltme ve profilde ad, Elo, şifre bitti. Sırada profildeki Turnuvalarım bölümü (onayla), sonra adım 10'un durdurma denemeleri (kullanıcı onayıyla).
3. Modeller: `gemini-4-hydrogen` asıl, `gemini-helium` yedek. İkisinin sınırı ayrı ayrı günde 20, dakikada 5 istek.

**Bilinenler:** Groq'un ücretsiz sınırı dakikada 8.000 jeton, düşünme de buna sayılır. Gemini'nin dakikalık jeton sınırı yalnız girdiyi sayar; ücretsiz planda gönderilen metin Google'ın ürünlerini geliştirmek için kullanılır, sayısal sınırlar AI Studio hesabında görünür (31.12.2026). Yedek Cloudflare. GitHub Models kapandı. Mistral ve DeepSeek API'sinde ücretsiz plan bulunamadı.

`deneme/unit-hatasi` dalı kanıttır, hiçbir yere birleştirilmez.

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

Gecikirsek önce adım 9 kısılır. Kalan dokümanlar (`03`–`05`, `09`, `12`, modüller) ihtiyaç duyulduğu adımın başında yazılır.

## Yol haritası
| Adım | İş | Sonunda ne görürsün | Durum |
|---|---|---|---|
| 0 | Proje kurulumu ve ilk pipeline | Her push'ta çalışan testler | Tamam (26.12.2026) |
| 1 | Temel dokümanlar (`00`–`02`) | Gereksinimler ve kabul koşulları | Taslak, onay bekliyor |
| 2 | Test planı (`08`) ve pipeline (`10`) | Test düzeni ve aşama kuralları | Taslak, onay bekliyor |
| 3 | Build, unit ve integration aşamaları | Actions'ta birbirine bağlı üç kutu | Tamam (27.12.2026) |
| 4 | Gerçek MySQL ve eksik backend testleri | Boşlukları kapanmış test paketi | Tamam (27.12.2026) |
| 5 | Docker ve deploy | Canlı site, sürüm doğrulaması | Tamam (28.12.2026) |
| 6 | Arayüz iskeleti, giriş ekranı, ilk Selenium testi | Tarayıcıda kendi kendine giriş yapan test | Tamam (28.12.2026) |
| 7 | Ana akış ekranları ve E2E-01 | Turnuva baştan sona tarayıcıda | Tamam (30.12.2026) |
| 8 | AI Test Agent | Senaryo üreten ve rapor yazan aşama | `main`'de, canlı yayın Railway'i bekliyor (01.01.2027) |
| 9 | P2 özellikler: itiraz, rapor, canlı puan, düzeltme, profil sayfası, en son karanlık mod. Hesap silme yok (plan: `docs/prompts/09`) | Tamamlanmış arayüz | Sürüyor (01.01.2027) |
| 10 | İzlenebilirlik denetimi, bağımsız inceleme, sunum provası | Teslime hazır proje | – |

## Test durumu
| Seviye | Sayı | Not |
|---|---|---|
| Unit | 192 | MatOps'tan 11, yeni 181 |
| Integration | 128 | MatOps'tan 14, yeni 114. Pipeline'da MySQL 8.4, bilgisayarda H2 |
| E2E | 49 | Bilgisayarda geçti (01.01.2027). Pipeline'da son geçen sayı 47 |
| AI Agent | 10 | Onaylı senaryolar. Gemini her çalıştırmada 15, sonra en çok 5 takip senaryosu ekler. Pipeline'da geçti (01.01.2027) |

Unit ve integration: 320/320 bilgisayarda geçti (01.01.2027). GitHub Actions'ta bütün test aşamaları yeşil (01.01.2027, `7179cb3`).

## Bekleyen kararlar
Ayrıntısı `docs/02` "Açık sorular" bölümündedir. S-02 ve S-04 adım 6 prompt'uyla kesinleşti. S-01 ve S-03 için itiraz gelmedi, önerilerle ilerleniyor; açık onay alınmadı.
- [ ] S-01: Kayıtta rol seçimi serbest kalsın
- [x] S-02: Sayfa yenilenince oturum açık kalsın
- [ ] S-03: Başvuru reddetme kapsam dışı olsun
- [x] S-04: Ana adreste yeni arayüz açılsın
- [x] AI Agent'ın servisi: Gemini Hydrogen, yedek Helium (01.01.2027)

## Bilinen eksikler
Bilinen eksik yok.

## Alınan kararlar
- Turnuvanın başlangıç tarihi vardır, saat yoktur. İlk tur o günden önce başlamaz, kendiliğinden de başlamaz; baş hakem başlatır (FR-04.8, FR-10.11, 31.12.2026). Tarih `tournament_dates` tablosundadır, böylece dolu veritabanları elle değiştirilmez
- Hakem taslakta çıkarılabilir, turnuva sürerken yalnız aynı roldeki biriyle değiştirilebilir (FR-06.5 – FR-06.10, 29.12.2026). Atanmış hakemlerin adını herkes görür (FR-06.11, 30.12.2026)
- Bitmemiş turnuvada görevli hakem başka turnuvaya atanamaz ve seçeneklerde görünmez (FR-06.12 – FR-06.14). Taslak turnuvayı sahibi silebilir (FR-04.11), hesap silme yapılmayacak (01.01.2027)
- Deploy: Railway, uygulama ve MySQL birlikte. Ücretsiz plan (27.12.2026)
- Arayüz React + TypeScript (26.12.2026). Görünüm: yeşil tonları ve satranç taşları, logo ve vezir zümrüt, roller taşsız. Ahşap ve sarı denendi, seçilmedi (28.12.2026). Liste ve turnuva ekranı koyu başlıklı ve kartlı, puanlarda çizgi yok (30.12.2026)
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
- Yerel kayıtlar kalıcı olsun diye backend şu iki değişkenle açılır (testlerin çalışacağı pencerede verilmez): `$env:SPRING_DATASOURCE_URL = "jdbc:h2:file:D:/oguzf/matops-veri/matops;MODE=MySQL;WRITE_DELAY=0"`, `$env:SPRING_SQL_INIT_MODE = "always"`. Verilmezse veriler bellekte durur, kapanınca silinir (30.12.2026)
- Arayüz: backend açıkken `frontend` klasöründe `npm run dev`, adres http://localhost:5173. npm önbelleği için: `$env:npm_config_cache = "D:\oguzf\npm-cache"`
- E2E: uygulama açıkken `.\mvnw.cmd test -Pe2e`. Chrome'u ekranda izlemek için `"-Dmatops.tarayici=gorunur"` eklenir. Kendi verin karışmasın diye testler ayrı bir kopyada, başka portta çalıştırılır: `"-Dmatops.adres=http://127.0.0.1:8090"`. Chrome sürücüsünün önbelleği için: `$env:SE_CACHE_PATH = "D:\oguzf\selenium-cache"`
- AI Agent: uygulama açıkken `.\mvnw.cmd test -Pagent`. Başka port için `"-Dmatops.adres=http://localhost:8091"` eklenir. Rapor: `target/agent/rapor.md`
- `origin`: firatoguz0/matops-ci-test-automation, `upstream`: ugurhss/MatOps (yalnız okunur)
