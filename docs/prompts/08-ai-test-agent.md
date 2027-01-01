# Prompt 08: AI Test Agent (v2)

**Durum:** Onaylandı (01.01.2027). Bitti: agent `main`'de çalışıyor, canlı yayın da yapıldı (01.01.2027).
**Ekle:** `00-ai-working-rules.md`, `02-functional-requirements.md`, `06-yetki-tablosu.md`, `07-traceability.md`, `08-test-plan.md`, `10-cicd-pipeline.md`, `11-ai-agent.md`
**Karşıladığı gereksinimler:** AI-01 – AI-08, CI-05

## Amaç
Pipeline'a beşinci aşama eklenir: yapay zekâ testlerimizdeki eksikleri bulup senaryo yazar, kodumuz bunları çalışan pakette dener ve karar verir. Yapay zekâ sonuçları analiz eder ve takip senaryoları ister. Kesin hata bulunursa Deploy başlamaz. Agent'ın nasıl çalıştığı `11`'dedir.

| Bölüm | İş | Sonunda ne görürsün |
|---|---|---|
| A | Yetki tablosu testi, hazır durumlar, ayıklama, karar, onaylı senaryolar | Agent yapay zekâ **olmadan** 10 senaryoyu deniyor ve bozulan uygulamayı yakalıyor |
| B | Gemini bağlantısı, senaryo üretme, yedek model | Yapay zekânın yazdığı yeni senaryolar deneniyor |
| C | Sonuç analizi, ikinci tur, log inceleme | Yapay zekâ sonuçlara bakıp yeni senaryo seçiyor, hatanın olası nedenini yazıyor |
| D | Pipeline aşaması, `main`'e birleştirme, dokümanlar | Actions'ta altı kutu, Deploy agent'a bağlı |

Her bölümün sonunda durulur. **Süre yetmezse** bu adım değil, adım 9'daki ekranlar kısılır (`00`, "Öncelik").

**Uygulama kodu (`src/main`), `schema.sql` ve API yanıtları değişmez. Yeni paket eklenmez:** HTTP için Java'nın kendi istemcisi, JSON için projedeki Jackson yeter.

## Onayınla kesinleşecek kararlar
| No | Karar | Neden |
|---|---|---|
| K-1 | Asıl model `gemini-4-hydrogen`, yedek `gemini-helium` | İkisi de denemeyi geçti, günlük sınırları ayrı (`11`) |
| K-2 | Onaylı senaryolar **her çalıştırmada** denenir. AI-07 bugün bunu yalnız yapay zekâya ulaşılamayınca istiyor | Yapay zekâ her seferinde farklı yazar. Onaylı liste olmazsa aynı hata bir gün yakalanır, ertesi gün kaçar |
| K-3 | Onaylı senaryoda beklenmeyen kod **kesin hatadır** | AI-04.3'teki yumuşaklığın nedeni yapay zekânın yanılabilmesiydi. Bu senaryoları insan onayladı |
| K-4 | Agent, JUnit ile çalışan bir testtir ve `agent` etiketi taşır | Mevcut Maven, rapor ve özet düzeni aynen kullanılır. Her senaryo raporda ayrı satır olur, "incelenmeli" olan "atlanan" sayılır |
| K-5 | Yapay zekâ çalışmazsa aşama kalmaz, onaylı senaryolarla sürer | Google'ın kesintisi bizim yayınımızı durdurmamalı. Raporun başında açıkça yazar |
| K-6 | Yapay zekâ sonuçları **her çalıştırmada** analiz eder | Çoğu çalıştırmada hata çıkmaz. Yalnız hatada yorum yapsaydı raporların çoğunda analiz olmazdı |
| K-7 | **İkinci tur:** yapay zekâ ilk sonuçları görür, en çok 5 takip senaryosu ister. Tur bir kez döner | Sonuca bakıp sonraki adımını seçer, aktif bir test ajanı olur. Tek turla süre ve istek sayısı sınırlı kalır |
| K-8 | Log inceleme (AI-06) P2 yerine **P1** olur | Ödevin AI Agent için saydığı işlerdendir, bırakılmaz |

## Yeni ve değişen koşullar (`02`'ye işlenir)
| Koşul | Durum | Beklenen | Seviye |
|---|---|---|---|
| CI-02.2 (değişir) | Seviye etiketi olmayan test eklenir | Seviyelere `agent` eklenir, davranış aynı | U |
| AI-01.1 (yeni) | Agent kaynakları okur | Yapay zekâya giden metinde uygulama kuralları, yetki tablosu ve bütün test adları vardır | U |
| AI-01.2 (yeni) | Yapay zekâ senaryo yazar | Her senaryoda testlerdeki hangi eksiği kapattığı yazar, yazmayan "geçersiz" sayılır. Raporda "Testlerde bulunan eksikler" bölümü vardır | U |
| AI-03.1 (yeni) | Agent'a `localhost` dışında bir adres verilir | Hiç istek atmadan durur, aşama kalır | U |
| AI-03.2 (yeni) | Uygulama yanıt vermez veya hazır durum kurulamaz | Aşama kalır, neden raporda yazar | U |
| AI-04.4 (yeni) | Onaylı senaryoda dönen kod beklenenden farklı | Kesin hata, aşama kalır | U |
| AI-04.5 (yeni) | `06`'daki tablo çalışan uygulamayla karşılaştırılır | Her yol tablodadır, yetkisiz kişi 403, oturumsuz 401 alır | I |
| AI-05.1 (yeni) | Çalıştırma biter, hata olsa da olmasa da | Raporda yapay zekânın analizi vardır ve "yapay zekâ yorumu" diye işaretlidir | U |
| AI-06 (değişir) | – | Önceliği P1 olur | – |
| AI-06.1 (yeni) | Bir senaryo 500 alır | O isteğe ait log satırları temizlenir ve analize eklenir | U |
| AI-07 (değişir) | – | Onaylı senaryolar her zaman çalışır. Yapay zekâya ulaşılamazsa yalnız onlar çalışır ve raporda belirtilir | – |
| AI-07.1 (yeni) | Asıl model yanıt vermez, sınırı dolmuştur veya cevabı yarımdır | Yedek model denenir, raporda kullanılan model yazar | U |
| AI-07.2 (yeni) | İki model de çalışmaz veya anahtar yoktur | Yalnız onaylı senaryolar çalışır, raporda belirtilir | U |
| AI-08 (yeni, P1) | – | Agent ilk sonuçlara bakarak takip senaryoları yazar ve dener | – |
| AI-08.1 (yeni) | Yapay zekâ takip senaryosu ister | En çok 5'i, ilk turla aynı ayıklama ve kontrollerden geçerek denenir. İkinci turda kesin hata da aşamayı durdurur | U |
| AI-08.2 (yeni) | Analiz isteği başarısız olur | İlk turun kararı geçerli kalır, raporda belirtilir | U |
| NFR-01.2 (yeni) | Yapay zekâya metin gönderilir | İçinde şifre, token, anahtar ve e-posta yoktur | U |
| FR-14.6 (yeni) | Onaylı oyuncu, ilk tur başlamadan puan durumunu veya maç listesini ister | 403. Mevcut davranış, `02`'de yazmıyordu | I |

FR-14.6 deneme sırasında bulundu. Kod değişmez, yalnız yazılır ve testi eklenir.

## Bu prompt onaylanınca izin verilen değişiklikler
Bunların dışındaki her mevcut dosya değişikliği yeniden sorulur.

1. **`EtiketDenetimiTest`:** izin verilen seviyelere `agent` eklenir. Yoksa agent testi bu denetimde kalır.
2. **`pom.xml`:** `agent` etiketi normal çalıştırmanın dışında tutulur, `-Pagent` profili eklenir. `-Pe2e` ile aynı düzen.
3. **`HazirTurnuva`:** önceden açılmış oyuncu hesabı verebilme ve onay bekleyen başvuru bırakma. Mevcut metotlar aynı kalır.
4. **`ApiIstemcisi`:** JSON olmayan yanıtı da okuyabilme. Bugün PDF raporu isteyen senaryo istemcide hata verirdi.
5. **`ci.yml`:** `agent` işi eklenir, Deploy ona bağlanır.
6. **Dokümanlar:** `02`, `07`, `08`, `10`, `11`, `01`, `tasarim-desenleri.md`, `README.md`, `DURUM.md`.

## Prompt
```text
Rolün: Test otomasyonu ve Java bilen kıdemli geliştirici. Ekli dokümanlar
bağlayıcıdır. feat/ai-agent dalında çalış. Agent'ın kodu
src/test/java/.../backend/agent/ altındadır, yayına çıkan pakete girmez.
Her koşulda önce test yazılır ve kaldığı görülür, sonra kod yazılır.

A. Yapay zekâsız agent
   1. Koşulları 02'ye işle.
   2. integration/Ai04YetkiTablosuTest: 06'daki tabloyu dosyadan okur,
      ApiRoutes'taki yollarla karşılaştırır, her satırı dokuz kişiyle
      dener. Tablodan bir satırı geçici olarak boz, kaldığını gör.
      FR-14.6 için integration/Fr14PuanGorunurluguTest.
   3. agent/YetkiTablosu: 06'yı okur. "Bu kişi, bu istek, bu durumda
      yetkili mi?" sorusunu yanıtlar.
   4. agent/HazirDurumlar: 11'deki durumları HazirTurnuva ile kurar.
      Hesaplar bir kez açılır. Yer tutucuları gerçek numarayla değiştirir.
   5. agent/SenaryoAyiklama: biçim, yol, kişi, durum, yer tutucu, "eksik"
      alanı ve beklenen kod denetimi. Aynı senaryonun tekrarı da elenir.
   6. agent/SonucKontrolu (Strategy) ve 11'deki kontroller. Sıra 11'deki
      gibidir.
   7. src/test/resources/agent/onayli-senaryolar.json: model denemesinden
      çıkan 10 senaryo. Kullanıcıya listeyi göster, onayını al.
   8. agent/AgentTest: @TestFactory, "agent" etiketi, senaryo başına bir
      test. Rapor target/agent/rapor.md dosyasına yazılır, aşama kalsa da.
   9. Bilerek bozma, commit edilmez: (a) bir yol 500 dönsün, (b) baş hakem
      sonuç geri alabilsin. İkisinde de agent kalmalı. Çıktıyı göster.
   DUR ve anlat.

B. Yapay zekâ
   1. Kullanıcı AI Studio'da anahtar açar ve kendi terminaline
      GEMINI_API_KEY olarak girer. Anahtarı isteme, yazdırma, dosyaya koyma.
      Faturalandırma açılmaz.
   2. agent/Kaynaklar: 11'in "Oku" adımı. Test adları @DisplayName'den,
      MatOps testleri 07'den, onaylı senaryolar da "zaten denendi" diye
      eklenir.
   3. agent/YapayZeka arayüzü ve GeminiAdaptoru (Adapter). Önce Google'ın
      güncel dokümanını oku. Cevap JSON şemasıyla istenir. Mümkünse
      isteğin Google'da saklanması kapatılır.
   4. Yedeğe geçiş: zaman aşımı, 429, 5xx, yarım veya bozuk cevap. Aynı
      istek bir modele iki kez gönderilmez.
   5. Unit testler sahte bir YapayZeka kullanır, internete çıkmaz.
   6. Gerçek modelle bir kez çalıştır. Raporu kullanıcıyla birlikte oku:
      kaç senaryo yeni, kaç tanesi geçersiz veya incelenmeli, yazdığı
      eksikler doğru mu.
   DUR ve anlat.

C. Analiz, ikinci tur ve loglar
   1. İkinci istek her çalıştırmada gönderilir: bütün sonuçların özeti
      gider; kısa Türkçe analiz, hata varsa olası neden ve en çok 5 takip
      senaryosu gelir. Biçimi JSON şemasıyla sabittir.
   2. Takip senaryoları A'daki ayıklama ve kontrollerden geçer. Raporda
      ayrı bölümdedir ve neden seçildiği yazar. Tur bir kez döner.
   3. İkinci turda bulgu çıkarsa üçüncü istek yalnız onu yorumlar.
   4. AI-06: uygulama logunda senaryonun yoluna ait hata satırları
      bulunur, temizlenir ve analize eklenir. A.9'daki 500 ile dene.
   5. Gerçek modelle bir kez çalıştır: takip senaryoları ilk sonuçlarla
      ilgili mi, kullanıcıyla birlikte bak.
   DUR ve anlat.

D. Pipeline
   1. ci.yml, agent işi: needs e2e. Aynı jar, MySQL 8.4 ve 512 MB ile
      açılır. Anahtar yalnız agent adımına verilir. Özet ve rapor sayfaya
      yazılır, rapor ve log indirilebilir. Deploy'un needs'i agent olur.
   2. Kullanıcı GEMINI_API_KEY'i GitHub Secrets'a girer.
   3. Push için onay iste. Dalda yeşil gör. Sonra anahtarsız durumu da
      gör: onaylı senaryolar çalışmalı, aşama geçmeli.
   4. main'e birleştirmek için onay iste. Canlı sürümü doğrula.
   5. Dokümanları, tasarim-desenleri.md'ye Adapter'ı ve bu dosyanın
      kaydını güncelle. DUR ve anlat.

Yapma:
- src/main, schema.sql veya API yanıtlarını değiştirme.
- Uygulamada gerçek hata çıkarsa kendin düzeltme, kullanıcıya anlat.
- Onaylı senaryoyu geçirmek için beklenen kodu değiştirme.
- Canlı siteye istek atma.
- Ücretli model veya ücretli plan önerme.
- D-4 durdurma denemesini yapma, o adım 10'dadır.
- upstream'e push yapma. Commit'e imza ekleme.
```

## Kabul kriterleri
**A**
- [x] `06`'daki tablo uygulamayla karşılaştırıldı, bozulan satır yakalandı
- [x] 10 onaylı senaryo geçti
- [x] 500 dönen yol ve yetkisiz kabul edilen istek agent'ı durdurdu
- [x] `localhost` dışında bir adres reddedildi
- [x] Mevcut unit ve integration testleri geçiyor

**B**
- [x] Gerçek model senaryo yazdı, senaryolar denendi, kapattıkları eksikler raporda
- [x] Yedeğe geçiş ve iki modelin de çalışmaması testle denendi
- [x] Repoda, logda ve raporda anahtar yok (pipeline logu D'de ayrıca denetlenir)

**C**
- [x] Hata yokken de raporda analiz var, yapay zekâ yorumu olduğu belli
- [x] Takip senaryoları denendi, neden seçildikleri raporda
- [x] Bilerek bozulan yolun logu incelendi, olası neden raporda (yorumu sahte model yazdı)
- [x] Yapay zekâya giden logda token, şifre ve e-posta yok

**D**
- [x] Agent aşaması E2E'den sonra çalışıyor, Deploy ona bağlı
- [x] Rapor pipeline sayfasında okunuyor ve indirilebiliyor
- [x] Anahtar yokken aşama onaylı senaryolarla geçiyor

## Riskler
| Risk | Önlem |
|---|---|
| Günlük 20 istek dolar | Çalıştırma başına 2, en çok 3 istek. Sonra yedek model, sonra onaylı senaryolar. Sunum günü gereksiz push yapılmaz |
| Yapay zekâ mevcut testi tekrar yazar | Denemede 10'da 2-3 oldu. Zararsızdır. Test adları ve onaylı liste metne eklenir |
| Yapay zekâ çok sayıda yanlış beklenti yazar, rapor okunmaz olur | "İncelenmeli" sayısı B.6'da birlikte incelenir, gerekirse metin düzeltilir |
| Google modeli kapatır veya sınırı düşürür | Model adı ayar dosyasında, servis Adapter'ın arkasında |
| Takip senaryoları ilk turun tekrarı olur | Aynı senaryo ayıklamada elenir. C.5'te birlikte bakılır, gerekirse metin düzeltilir |
| Pipeline uzar | Hesaplar ortak kullanılır. Denemede 15 senaryo yaklaşık 16 saniye sürdü |

## Uygulama kaydı
| Tarih | Sürüm | Araç/model | Sonuç | Commit |
|---|---|---|---|---|
| 31.12.2026 | Hazırlık | Claude Code / Opus 5.6 | Üç model aynı kurallarla denendi: Hydrogen 7/10, Helium 8/10, Groq gpt-oss-120b 1/5. Metin: [08-deneme-metni.md](08-deneme-metni.md). `06`'daki tablo yerel uygulamada 288 istekle karşılaştırıldı, fark yok | `304a53e`, `d57adea` |
| 01.01.2027 | A, 1-6 | Claude Code / Opus 5.6 | Yetki tablosu testi 34 satırı dokuz kişiyle deniyor (çıkış hariç), bozulan iki satırı yakaladı. Ayıklama ve karar testleri önce boş sınıflarla kaldı, sonra geçti. Hazır durumlar yetki testinden önce yazıldı, çünkü o test de bunları kullanıyor. 224/224 geçti | `7d79551`, `f72f48c`, `1749695` |
| 01.01.2027 | A, 7-9 | Claude Code / Opus 5.6 | 10 onaylı senaryo eklendi, agent yerelde 10/10 geçti. Uygulamanın iki kopyası bilerek bozuldu: 500 dönen yol ve baş hakemin geri alabilmesi. Agent ikisinde de doğru senaryoda durdu. 12 hesap sırayla açılınca 40 saniye sürüyordu, aynı anda açılıyor. 237/237 geçti | `20fbe43`, `b8db675` |
| 01.01.2027 | B, 2-5 | Claude Code / Opus 5.6 | Kaynak okuma, Gemini adaptörü, yedek model ve rapor bölümleri eklendi. Testler sahte servis kullanıyor, internete çıkmıyor. Bozuk anahtarın Java'nın hata mesajında görünmesi engellendi. 257/257 geçti. Gerçek modelle henüz denenmedi | `24e1a7e`, `82d78d4` |
| 01.01.2027 | B, 6 (ilk deneme) | Claude Code / Opus 5.6 | İki model de isteği 400 ile reddetti: şema "too many states". Agent 10 onaylı senaryoyla sürdü, aşama geçti. Şemadan eleman sayısı, kod listesi ve gövde alanları çıkarıldı, gövde artık JSON metni olarak geliyor. 259/259 geçti. Gerçek modelle yeniden denenecek | `f09a0ae` |
| 01.01.2027 | B, 6 (ikinci deneme) | Claude Code / Opus 5.6 | Senaryoları yedek model Helium yazdı, 268 saniye sürdü, 25/25 geçti, geçersiz ve incelenmeli yok. 15 "eksik"ten 11'i API üzerinden zaten deneniyordu, 4'ünün unit testi vardı, hiç test edilmemiş kural çıkmadı. Neden: istek metni en az 5 yetki senaryosu istiyordu ve yetki tablosunun denendiğini söylemiyordu. Metin düzeltildi, rapora asıl modelin neden cevap vermediği eklendi. 261/261 geçti. Yeni metin gerçek modelle denenecek | `71a5025`, `9a090d5` |
| 01.01.2027 | B, 6 (üçüncü deneme) | Claude Code / Opus 5.6 | Yeni metinle iki model de 180 saniyede cevap vermedi. Agent 10 onaylı senaryoyla sürdü, nedeni rapora yazdı. Düşünme düzeyi `high` yerine `medium`, süre 240 saniye yapıldı. 261/261 geçti. Yeniden denenecek | `138526d` |
| 01.01.2027 | B, 6 (dördüncü deneme) | Claude Code / Opus 5.6 | `medium` ile asıl model Hydrogen cevap verdi, agent 131 saniyede bitti. 15 senaryonun hepsi "yol biçimi hatalı" diye elendi, modelin yazdığı yol kaydedilmediği için kesin biçimi bilinmiyor. Yolun çevresi artık temizleniyor, elenen yol raporda yazıyor, cevap `target/agent/cevap.json`'a kaydediliyor. Agent yerelde sahte bir Gemini sunucusuyla baştan sona denendi: 24 geçti, uydurma yol elendi. 272/272 geçti. Yeniden denenecek | `f606d62` |
| 01.01.2027 | B, 6 (son deneme) | Claude Code / Opus 5.6 | Hydrogen 101 saniyede cevap verdi, her yolun başına fazladan `{` koyduğu için 15 senaryo elendi. Temizlik eklendi, kayıtlı gerçek cevap değiştirilmeden yerelde yeniden denendi: 25/25 geçti. 15 "eksik"ten 5'i gerçekten denenmemişti (farklı metinle ikinci itiraz, boş açıklama, boş karar, `onaylandi: false`, BAY maçına baş hakem düzeltmesi), 1'i kısmen, 9'u zaten deneniyordu. Uygulamada hata çıkmadı. 273/273 geçti | `1f9f0a3` |
| 01.01.2027 | C, 1-4 | Claude Code / Opus 5.6 | Analiz, en çok 5 takip senaryosu, takip bulgusu için üçüncü istek ve log inceleme eklendi. 20 yeni denetim önce boş sınıflarda kaldı. Sahte Gemini ile iki uygulamada denendi: sağlamda 28/28 geçti; geçmiş yolu 500 dönen kopyada aşama durdu, takip senaryosu aynı hatayı başka kişide de buldu, logdaki sahte e-posta ve token isteğe ve rapora girmedi. Plana ek: cevap vermeyen model aynı çalıştırmada yeniden beklenmez. 294/294 geçti. Gerçek modelle denenmedi | `8a6d42f`, `ebc95a4`, `f19b9cf` |
| 01.01.2027 | C, 5 | Claude Code / Opus 5.6 | Gerçek modelle 30/30 geçti, 366 saniye sürdü. Hydrogen 503 döndü, bütün işi yedek Helium yaptı. İlk turun 15 senaryosundan 9'u daha önce denenmemişti. 5 takibin 5'i de ilk sonuçlara dayanıyordu ama MatOps testlerinde zaten vardı, çünkü analiz isteği bunu söylemiyordu. Metin düzeltildi, sonucu D'nin ilk çalışmasında görülecek. Hata çıkmadığı için gerçek model henüz olası neden yazmadı. 295/295 geçti | `4b25619` |
| 01.01.2027 | D, 1-3 | Claude Code / Opus 5.6 | Agent aşaması `ci.yml`'e eklendi. Anahtar girilmeden önce ve sonra denendi, böylece anahtarı silmek gerekmedi ([çalışma](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/53126269910)). Anahtarsız: 10/10, agent adımı 17 saniye. Anahtarlı: Hydrogen cevap verdi, 30/30, 4 dakika 35 saniye. Mevcut testlerle elle karşılaştırıldı: 15 senaryonun 8'i, 5 takibin 3'ü daha önce denenmemişti. Takiplerde C.5'te bu sayı 0'dı, istek metnindeki düzeltme işe yaradı. Deploy atlandı, `main`'e dokunulmadı | `0dc4d0a`, `234cf4a` |
| 01.01.2027 | D, 4 | Claude Code / Opus 5.6 | `main`'e birleştirildi, agent dahil bütün test aşamaları geçti (agent adımı 6 dakika 51 saniye). Deploy iki denemede de "Paketi Railway'e gönder" adımında kaldı. İlkinin logu: `Deploys on free and trial plans are paused temporarily`, Railway panelinde "Limited Access" yazıyor. Canlı site eski sürümle açık. Canlı sürüm doğrulaması bekliyor ([çalışma](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/53131507757)) | `0ad3587` |
| 01.01.2027 | D, canlı yayın | Claude Code / Opus 5.6 | Deploy geçti, canlı sürüm `3dcc0fa` ([çalışma](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/53173727723)) | `3dcc0fa` |
