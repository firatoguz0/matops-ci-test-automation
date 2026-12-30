# Prompt 08: AI Test Agent (v1)

**Durum:** Taslak, onay bekliyor.
**Ekle:** `00-ai-working-rules.md`, `02-functional-requirements.md`, `06-yetki-tablosu.md`, `07-traceability.md`, `08-test-plan.md`, `10-cicd-pipeline.md`, `11-ai-agent.md`
**Karşıladığı gereksinimler:** AI-01 – AI-07, CI-05

## Amaç
Pipeline'a beşinci aşama eklenir: yapay zekâ testlerimizde olmayan senaryolar yazar, kodumuz bunları çalışan pakette dener ve karar verir. Kesin hata bulunursa Deploy başlamaz. Agent'ın nasıl çalıştığı `11`'dedir.

| Bölüm | İş | Sonunda ne görürsün |
|---|---|---|
| A | Yetki tablosu testi, hazır durumlar, ayıklama, karar, onaylı senaryolar | Agent yapay zekâ **olmadan** 10 senaryoyu deniyor ve bozulan uygulamayı yakalıyor |
| B | Gemini bağlantısı, senaryo üretme, yedek model | Yapay zekânın yazdığı yeni senaryolar deneniyor |
| C | Rapor yorumu, log inceleme | Bulgunun olası nedeni Türkçe yazıyor |
| D | Pipeline aşaması, `main`'e birleştirme, dokümanlar | Actions'ta altı kutu, Deploy agent'a bağlı |

Her bölümün sonunda durulur. **Süre yetmezse** önce C'deki log inceleme (AI-06, P2) bırakılır.

**Uygulama kodu (`src/main`), `schema.sql` ve API yanıtları değişmez. Yeni paket eklenmez:** HTTP için Java'nın kendi istemcisi, JSON için projedeki Jackson yeter.

## Onayınla kesinleşecek kararlar
| No | Karar | Neden |
|---|---|---|
| K-1 | Asıl model `gemini-4-hydrogen`, yedek `gemini-helium` | İkisi de denemeyi geçti, günlük sınırları ayrı (`11`) |
| K-2 | Onaylı senaryolar **her çalıştırmada** denenir. AI-07 bugün bunu yalnız yapay zekâya ulaşılamayınca istiyor | Yapay zekâ her seferinde farklı yazar. Onaylı liste olmazsa aynı hata bir gün yakalanır, ertesi gün kaçar |
| K-3 | Onaylı senaryoda beklenmeyen kod **kesin hatadır** | AI-04.3'teki yumuşaklığın nedeni yapay zekânın yanılabilmesiydi. Bu senaryoları insan onayladı |
| K-4 | Agent, JUnit ile çalışan bir testtir ve `agent` etiketi taşır | Mevcut Maven, rapor ve özet düzeni aynen kullanılır. Her senaryo raporda ayrı satır olur, "incelenmeli" olan "atlanan" sayılır |
| K-5 | Yapay zekâ çalışmazsa aşama kalmaz, onaylı senaryolarla sürer | Google'ın kesintisi bizim yayınımızı durdurmamalı. Raporun başında açıkça yazar |
| K-6 | Yorum isteği yalnız bulgu varsa gönderilir | Günlük 20 istek hakkını korur |

## Yeni ve değişen koşullar (`02`'ye işlenir)
| Koşul | Durum | Beklenen | Seviye |
|---|---|---|---|
| CI-02.2 (değişir) | Seviye etiketi olmayan test eklenir | Seviyelere `agent` eklenir, davranış aynı | U |
| AI-01.1 (yeni) | Agent kaynakları okur | Yapay zekâya giden metinde uygulama kuralları, yetki tablosu ve bütün test adları vardır | U |
| AI-03.1 (yeni) | Agent'a `localhost` dışında bir adres verilir | Hiç istek atmadan durur, aşama kalır | U |
| AI-03.2 (yeni) | Uygulama yanıt vermez veya hazır durum kurulamaz | Aşama kalır, neden raporda yazar | U |
| AI-04.4 (yeni) | Onaylı senaryoda dönen kod beklenenden farklı | Kesin hata, aşama kalır | U |
| AI-04.5 (yeni) | `06`'daki tablo çalışan uygulamayla karşılaştırılır | Her yol tablodadır, yetkisiz kişi 403, oturumsuz 401 alır | I |
| AI-07 (değişir) | – | Onaylı senaryolar her zaman çalışır. Yapay zekâya ulaşılamazsa yalnız onlar çalışır ve raporda belirtilir | – |
| AI-07.1 (yeni) | Asıl model yanıt vermez, sınırı dolmuştur veya cevabı yarımdır | Yedek model denenir, raporda kullanılan model yazar | U |
| AI-07.2 (yeni) | İki model de çalışmaz veya anahtar yoktur | Yalnız onaylı senaryolar çalışır, raporda belirtilir | U |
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
   5. agent/SenaryoAyiklama: biçim, yol, kişi, durum, yer tutucu ve
      beklenen kod denetimi. Aynı senaryonun tekrarı da elenir.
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
   4. Yedeğe geçiş: zaman aşımı, 429, 5xx, yarım veya bozuk cevap. Model
      başına en çok 2 istek.
   5. Unit testler sahte bir YapayZeka kullanır, internete çıkmaz.
   6. Gerçek modelle bir kez çalıştır. Raporu kullanıcıyla birlikte oku:
      kaç senaryo yeni, kaç tanesi geçersiz veya incelenmeli.
   DUR ve anlat.

C. Yorum ve loglar
   1. Bulgu varsa ikinci istek: olası neden, en çok iki cümle Türkçe.
      Raporda "yapay zekâ yorumu" diye işaretlenir.
   2. AI-06: uygulama logunda senaryonun yoluna ait hata satırları
      bulunur, temizlenir ve yoruma eklenir. A.9'daki 500 ile dene.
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
- [ ] `06`'daki tablo uygulamayla karşılaştırıldı, bozulan satır yakalandı
- [ ] 10 onaylı senaryo geçti
- [ ] 500 dönen yol ve yetkisiz kabul edilen istek agent'ı durdurdu
- [ ] `localhost` dışında bir adres reddedildi
- [ ] Mevcut unit ve integration testleri geçiyor

**B**
- [ ] Gerçek model senaryo yazdı, senaryolar denendi
- [ ] Yedeğe geçiş ve iki modelin de çalışmaması testle denendi
- [ ] Repoda, logda ve raporda anahtar yok

**C**
- [ ] Bulgunun olası nedeni raporda, yapay zekâ yorumu olduğu belli
- [ ] Yapay zekâya giden logda token, şifre ve e-posta yok

**D**
- [ ] Agent aşaması E2E'den sonra çalışıyor, Deploy ona bağlı
- [ ] Rapor pipeline sayfasında okunuyor ve indirilebiliyor
- [ ] Anahtar yokken aşama onaylı senaryolarla geçiyor

## Riskler
| Risk | Önlem |
|---|---|
| Günlük 20 istek dolar | Çalıştırmada model başına en çok 2 istek, yedek model, sonra onaylı senaryolar. Sunum günü gereksiz push yapılmaz |
| Yapay zekâ mevcut testi tekrar yazar | Denemede 10'da 2-3 oldu. Zararsızdır. Test adları ve onaylı liste metne eklenir |
| Yapay zekâ çok sayıda yanlış beklenti yazar, rapor okunmaz olur | "İncelenmeli" sayısı B.6'da birlikte incelenir, gerekirse metin düzeltilir |
| Google modeli kapatır veya sınırı düşürür | Model adı ayar dosyasında, servis Adapter'ın arkasında |
| Pipeline uzar | Hesaplar ortak kullanılır. Denemede 15 senaryo yaklaşık 16 saniye sürdü |

## Uygulama kaydı
| Tarih | Sürüm | Araç/model | Sonuç | Commit |
|---|---|---|---|---|
| 31.12.2026 | Hazırlık | Claude Code / Opus 5.6 | Üç model aynı kurallarla denendi: Hydrogen 7/10, Helium 8/10, Groq gpt-oss-120b 1/5. Metin: [08-deneme-metni.md](08-deneme-metni.md). `06`'daki tablo yerel uygulamada 288 istekle karşılaştırıldı, fark yok | `304a53e`, `d57adea` |
