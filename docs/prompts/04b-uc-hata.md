# Prompt 04b: Üç Hatanın Düzeltilmesi (v1)

**Durum:** Tamam (27.12.2026).
**Ekle:** `00-ai-working-rules.md`, `02-functional-requirements.md`, `07-traceability.md`, `08-test-plan.md`
**Sıra:** Adım 4'ün B bölümünden sonra, C bölümünden önce.

## Amaç
Kullanıcının bulduğu üç hata düzeltilir. Her hata için önce test yazılır ve kaldığı görülür, sonra kod düzeltilir.

| No | Hata | Yeni koşul (`02`'ye eklenir) | Seviye |
|---|---|---|---|
| 1 | Masa hakemi yokken tur başlıyor, turnuva kilitleniyor | **FR-10.7:** Masa hakemi atanmadan ilk tur başlatılır → 409, turnuva `TASLAK` kalır | U, I |
| 2 | Canlı izleyen varken aynı anda çok sonuç girilince bağlantı havuzu kilitleniyor | **FR-15.3:** Canlı izleyen varken 20 maça aynı anda sonuç girilir → hepsi 200, abone bağlı kalır ve 20 olayı alır | I |
| 3 | Seviye etiketi olmayan test sessizce atlanıyor | **CI-02.2:** Seviye etiketi olmayan test eklenir → Unit Test kalır, sınıfın adı yazılır | U |

## Bu prompt onaylanınca izin verilen değişiklikler
1. **`Tournament.startRound`:** masa hakemi yoksa 409. Metot imzası değişmez. Denetimler durum değişmeden önce yapılır, böylece reddedilen turnuva nesne olarak da `TASLAK` kalır.
2. **`TournamentSocket`:** gönderim tek iş parçacıklı bir kuyruğa alınır. `broadcast` imzası ve Observer yapısı değişmez.
3. **Dokümanlar:** `01`'deki kapsam notu ("mevcut kuralları değiştirmek" dışarıda) FR-10.7'yi istisna olarak yazar. BR-04'e "ilk tur için en az bir masa hakemi gerekir" eklenir. README'deki tur başlatma satırı güncellenir.

## Prompt
```text
Rolün: Java ve Spring Boot bilen kıdemli geliştirici. Ekli dokümanlar
bağlayıcıdır.

0. DURUM.md'yi oku, çalışma dizini temiz mi bak. test/eksik-testler
   dalında devam et. Üç koşulu 02'ye ekle.

1. Masa hakemi olmadan tur (FR-10.7)
   - Test: unit/Fr10TurKurallariTest ve integration/Fr10TurBaslatmaTest.
     Integration testi 409'dan sonra turnuvanın TASLAK olduğunu ve masa
     hakemi atanınca turun başladığını da gösterir.
   - HazirTurnuva her zaman masa hakemi atıyor, buna masa hakemsiz kurma
     seçeneği ekle.
   - TestVerisi.hollanda ve doner masa hakemsiz turnuva döndürüyor. Kural
     gelince FR-10.3 ve FR-10.6 testleri yanlış sebeple 409 alıp yine
     geçer. Bu testlerin turnuvasına masa hakemi ata.

2. Canlı yayında kilitlenme (FR-15.3)
   - Test: integration/Fr15CanliYayinTest. 40 oyuncu, 20 maç, 1 WebSocket
     abonesi, 20 eşzamanlı sonuç. Düzeltmeden önce kaldığını gör.
   - Düzeltme: broadcast işi kuyruğa bırakır ve hemen döner. Token
     denetimi ve gönderim kuyruğun iş parçacığında yapılır, yani isteğin
     veritabanı bağlantısını beklemez.
   - Bir gönderimin hatası kuyruğu durdurmaz. Uygulama kapanırken kuyruk
     kapatılır (@PreDestroy).
   - Yeni abonenin ABONE mesajı, kendisinden eski bir olayın gerisinde
     kalmamalı. Bunu kodda incele, gerekiyorsa aboneliği de kuyruktan
     geçir.
   - TournamentFlowTest değişmeden geçmeli: olay sırası, itirazın oyuncuya
     gitmemesi ve çıkış yapanın bağlantısının kesilmesi orada denenir.

3. Etiketsiz test (CI-02.2)
   - Test: unit/EtiketDenetimiTest. Derlenmiş test sınıflarını tarar, her
     test metodunun kendisinde veya sınıfında unit, integration ve e2e
     etiketlerinden tam biri olmalı. Uymayanların adını yazar.
   - Hazır gelen JUnit ve Spring sınıflarıyla yapılır, paket eklenmez.
   - Aynı denetim, adı Test ile bitmeyen test sınıflarını da yakalar:
     Maven bunları da sessizce atlar.
   - Kanıt: geçici olarak etiketsiz bir test ekle, -Dgroups=unit
     çalıştırmasının kaldığını gör, sonra sil.

4. Bitiş
   - Bilgisayarda unit, integration ve hepsini çalıştır.
   - 07'ye testleri ekle, DURUM.md'yi güncelle.
   - Commit'ler: docs (koşullar ve kapsam), her hata için test ve
     düzeltmesi birlikte bir fix, etiket denetimi için test, docs (kayıt).
     İmza eklenmez.
   - Push için onay iste. FR-15.3'ün MySQL'de de geçtiğini Actions'ta gör.

Yapma:
- Bağlantı havuzunu büyüterek hatayı gizleme.
- MatOps'tan gelen test dosyalarını, schema.sql'i veya pom.xml'i değiştirme.
- Bölüm C'nin API'lerini ekleme.
```

## Kabul kriterleri
- [x] Üç hatanın testi de düzeltmeden önce kaldı, sonra geçti
- [x] 20 eşzamanlı istek 200 döndü, abone bağlı kaldı (H2 ve MySQL)
- [x] MatOps'tan gelen 25 test değişmeden geçiyor
- [x] Bütün aşamalar Actions'ta yeşil

## Uygulama kaydı
| Tarih | Sürüm | Araç/model | Sonuç | Commit |
|---|---|---|---|---|
| 27.12.2026 | v1 | Claude Code / Opus 5.6 | Bilgisayarda unit 44, integration 32, toplam 76 geçti. Eski kodda canlı yayın testi 500 aldı (havuz: 10 dolu, 14 bekleyen). Abonelik de kuyruktan geçirildi. [Actions'ta](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52023128843) MySQL ile üç aşama yeşil | `14fae53`, `5868240`, `8663614` |
