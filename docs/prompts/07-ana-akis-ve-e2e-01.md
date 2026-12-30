# Prompt 07: Ana Akış Ekranları ve E2E-01 (v3)

**Durum:** Onaylandı (29.12.2026). Bütün bölümler tamam (30.12.2026), yeni ekranlar canlıda.
**Ekle:** `00-ai-working-rules.md`, `02-functional-requirements.md`, `08-test-plan.md`, `arayuz-taslagi.html`, prompt 06'nın "Tasarım kuralları" bölümü
**Karşıladığı gereksinimler:** FR-03 – FR-12, FR-14 ve FR-16'nın arayüzü, E2E-01, NFR-02, NFR-04

## Amaç
Bir turnuva baştan sona tarayıcıda oynanır: açılır, hakem atanır, oyuncular başvurur ve onaylanır, turlar oynanır, puanlar değişir, turnuva biter. Sunumun ana testi `TurnuvaAkisiTest` bunu dört rolle kendi kendine yapar.

| Bölüm | İş | Sonunda ne görürsün |
|---|---|---|
| A | Dolu turnuva kartları, detay ekranı, turnuva oluşturma ve düzenleme | Organizatör tarayıcıda turnuva açıyor |
| B | Hakem atama, başvuru, onay | Oyuncu başvuruyor, organizatör onaylıyor |
| B2 | Hakem çıkarma ve değiştirme (v2 ile eklendi) | Gelmeyen hakemin yerine başkası geçiyor |
| C | Tur, maç, puan, geri alma, bitirme | E2E-01 baştan sona geçiyor |
| C2 | Görünümün zenginleştirilmesi (v3 ile eklendi) | Ekranlar yeniden giydirildi, testler değişmedi |
| D | Pipeline'da deneme, `main`'e birleştirme, dokümanlar | Yeni ekranlar canlıda |

**Bu adımda yok (adım 9):** itiraz, rapor, canlı puan, baş hakem düzeltmesi, sonuç geçmişi, geçmiş turların maçları. Başkasının yaptığı değişiklik sayfa yenilenince görünür.

**Backend yalnız B2'de değişir.** Diğer bölümlerin API yolları hazır.

**İş bir güne sığmazsa** önce düzenleme ekranı (FR-04.6) ertelenir. Ana akış ve testi kısılmaz.

## Onayınla kesinleşecek kararlar
| No | Karar | Neden |
|---|---|---|
| K-1 | Açık turnuva adreste durur: `/#/turnuva/12`. Yönlendirme paketi eklenmez | Yenileyince aynı turnuva açılır, tarayıcının geri düğmesi çalışır. `#` işaretli adres sunucuya gitmez, backend değişmez |
| K-2 | FR-05.1 testi, tarayıcıda yalnız liste yanıtını boş liste ile değiştirir | Diğer testler turnuva açtığı için veritabanı boş kalmaz. Ayrı uygulama açmak pipeline'ı uzatır, bileşen testi yeni paket ister. Eksik yanı: sunucunun boş liste döndürmesini denemez, yalnız ekranı dener |
| K-3 | E2E-01'de hesaplar API ile, turnuvayla ilgili her iş ekrandan yapılır | Kayıt ekranını `Fr01KayitTest` zaten dener. Yedi hesabı ekrandan açmak testi uzatır, yeni bir şey göstermez |
| K-4 | E2E-01'de 4 oyuncu ve 2 tur vardır | İkinci turun başlaması ve puanların birikmesi de görünür. İki oyuncuyla ikinci tur açılamaz, aynı kişiler yeniden eşleşemez |
| K-5 | "Turnuvayı bitir" önce onay ister | Geri alınamaz (BR-02). Sunucu, planlanan turlar oynanmadan da bitirmeye izin verir, yanlış basış turnuvayı yarıda keser |

## Yeni ve değişen koşullar (`02`'ye işlenir)
| Koşul | Durum | Beklenen | Seviye |
|---|---|---|---|
| FR-04.6 (yeni) | Organizatör taslak turnuvasının ayarını değiştirir | Detayda yeni ayar görünür | E |
| FR-05.1 (değişir) | Hiç turnuva yok | Liste yerine **role göre** boş durum mesajı | E |
| FR-05.3 (yeni) | Turnuva detayı açıkken sayfa yenilenir | Aynı turnuva açılır | E |
| FR-16.4 (yeni) | Baş hakem "Turnuvayı bitir"e basar, sonra vazgeçer | Turnuva devam eder | E |

## Bölüm B2: hakem çıkarma ve değiştirme (v2, onay 29.12.2026)
**Neden:** Atanan hakem çıkarılamıyordu ve turnuva başlayınca hakem atanamıyordu. Masa hakemi gelmezse sonuç girilemez, baş hakem gelmezse yeni tur açılamazdı. Koşullar: FR-06.5 – FR-06.10.

| İşlem | API yolu | Ne zaman |
|---|---|---|
| Çıkar | `DELETE /api/turnuvalar/{id}/hakemler/{hakemId}` | Taslakta |
| Değiştir | `PUT /api/turnuvalar/{id}/hakemler/{hakemId}`, gövde `{"hakemId": yeni}` | Taslakta ve sürerken |

Turnuva sürerken yalnız değiştirilir, böylece hiçbir an hakemsiz kalmaz.

| Desen | Bu işteki yeri |
|---|---|
| State | Hakemin ne zaman değişebileceğini `TournamentStatus` söyler |
| Observer | `TournamentPublisher` "hakem görevden alındı" olayını yayınlar, `RefereeObserver` canlı bağlantıyı kapattırır |
| DTO, Repository | Mevcut `AssignRefereeRequest`, `TournamentResource` ve `lockOrFail` kullanılır |

Değişen sınıflar: `ApiRoutes`, `FormRequest`, `TournamentController`, `TournamentService`, `Tournament`, `TournamentStatus`, `TournamentPublisher`, `RefereeObserver`, `TournamentSocket` ve `api-test.html`. Hepsi eklemedir. Mevcut metotların davranışı, API yanıtları, `schema.sql` ve mevcut testler değişmez. `HazirTurnuva` kurulumuna `organizator(hesap)` ve `ad(...)` da eklenir.

## Bölüm C2: görünüm (v3, onay 30.12.2026)
**Neden:** Akış çalışıyordu ama ekranlar çok sadeydi. Yeşil ve satranç çizgisi korunur, hakem adları dışında yalnız React bileşenleri ve CSS değişir.

| Yer | Yeni görünüm |
|---|---|
| Turnuva listesi | Koyu karşılama alanı ve tahta, duruma göre filtre, duruma göre renkli ve taşlı kartlar |
| Hiç turnuva yokken | Büyük logolu karşılama ve role göre üç adım. FR-05.1 mesajı aynı kalır |
| Turnuva ekranı | Koyu başlıkta ayarlar ve tur çizgisi, sonuçlanan maç çubuğu. Sürerken maçlar başlığın hemen altındadır, ilk üç oyuncu yalnız bitince görünür |
| Hakemler | Bütün roller atanmış hakemleri adıyla görür (FR-06.11). Bunun için `GET /api/turnuvalar/{id}/hakemler` eklendi, mevcut yanıtlar değişmedi |
| Bütün ekranlar | "Turnuvalar"a dönüş düğme gibi görünür, başlıklar ve adlar daha büyük |

Puan durumunda çizgi veya çubuk yoktur. Taşlar bu ekranlarda da süstür, anlamı yazı taşır. **Koşul:** mevcut 19 E2E testi hiç değişmeden geçer.

**Tur sayısı (FR-04.7):** Hollanda sisteminde tek birinci için en az log2(oyuncu) tur gerekir, yukarı yuvarlanır: 5-8 oyuncuya 3. En çok, çift sayıda oyuncunun bir eksiği, tek sayıda oyuncunun kendisi kadar tur oynanır. Tur sayısını gerçekte de organizatör belirlediği için ekran yalnız uyarır, engellemez.

## Kim ne görür?
| Rol | Taslak | Devam ediyor | Bitti |
|---|---|---|---|
| Organizatör (sahibi) | Düzenle, hakem ata, başvuruları onayla | Maçlar ve puan durumu | Maçlar ve puan durumu |
| Baş hakem (atanmış) | İlk turu başlat | Maçlar, puan durumu, sıradaki turu başlat, turnuvayı bitir | Maçlar ve puan durumu |
| Masa hakemi (atanmış) | Bilgi yazısı | Maçlar, puan durumu, sonuç gir, geri al | Maçlar ve puan durumu |
| Oyuncu | Başvur veya başvuru durumu | Onaylıysa maçlar ve puan durumu | Onaylıysa maçlar ve puan durumu |
| Turnuvayla ilgisi olmayan | Yalnız turnuva bilgileri | Yalnız turnuva bilgileri | Yalnız turnuva bilgileri |

"Turnuva oluştur" yalnız organizatörün liste ekranındadır.

Boş liste mesajı "Henüz turnuva yok." ile başlar ve role göre devam eder:
- **Organizatör:** İlk turnuvayı siz oluşturun.
- **Oyuncu:** Bir turnuva açılınca buradan başvurabilirsiniz.
- **Hakemler:** Atandığınız turnuvalar burada görünür.

## Bu prompt onaylanınca izin verilen değişiklikler
B2'nin kendi listesi yukarıdadır. Diğer bölümlerde: yeni paket, dış font ve dış adresten dosya yok. `src/main`, `schema.sql`, `pom.xml`, `ci.yml` ve mevcut 108 test değişmez. Mevcut dosyalardan yalnız şunlar değişir:

1. **Arayüz:** `App`, `TurnuvalarEkrani`, `UstCubuk`, `turnuvalar.ts`, `hesap.ts` (çıkışta adres listeye döner), `metinler.ts`, `genel.css`.
2. **`destek/HazirTurnuva`:** kurulum adımlarına `masaHakemi(hesap)` ve `basHakem(hesap)` eklenir. Ekrandan giriş yapacak hakemin şifresini testin bilmesi gerekir. Mevcut kullanım aynı kalır.
3. **`destek/TarayiciTesti`:** oyuncu dışındaki roller için hesap hazırlama ve `-Dmatops.tarayici=gorunur` seçeneği. Bu seçenekle Chrome ekranda açılır, sunumda test izlenebilir. Yazılmazsa bugünkü gibi ekransız çalışır.
4. **`e2e/sayfalar/TurnuvalarSayfasi`:** karta tıklama, oluşturma ve boş durum. Mevcut metotlar kalır.

## Prompt
```text
Rolün: React, TypeScript ve Selenium bilen kıdemli geliştirici. Ekli
dokümanlar bağlayıcıdır. feat/ana-akis dalında çalış. Genel kurallar
00'dadır, burada yalnız bu adıma özel olanlar yazar.

Bütün bölümlerde:
- TurnuvaAkisiTest her bölümde uzar: A'da turnuva açılır, B'de onaya
  kadar gider, C'de biter. Her kontrol koşulun numarasını taşır
  (as("FR-08.1: ...")), kalınca akışın neresi olduğu anlaşılır.
- Kimin ne yapabileceği tek dosyada hesaplanır (services/izinler.ts).
  Ekranlar rolü kendileri karşılaştırmaz.
- Her işlemden sonra, işlem hata verse de, ekran sunucudan yeniden okunur.
  Hatada sunucunun mesajı gösterilir. İstek sürerken düğme kapanır.
- Her test turnuvasına benzersiz bir ad verir.

A. Liste, detay, oluşturma
   1. Koşulları 02'ye işle.
   2. Testler: Fr03RolMenusuTest (FR-03.1), Fr04TurnuvaDuzenlemeTest
      (FR-04.6), Fr05TurnuvaListesiTest (FR-05.1, FR-05.3),
      TurnuvaAkisiTest'in ilk kısmı (FR-04.1). Sayfa sınıfları:
      TurnuvaFormuSayfasi, TurnuvaSayfasi.
   3. Adres: #/ liste, #/yeni form, #/turnuva/12 detay,
      #/turnuva/12/duzenle form. Tanınmayan adres listeyi açar.
   4. Kart: ad, durum, eşleştirme yöntemi, tur sayısı, tempo, Elo aralığı.
      Kullanıcının sahibi olduğu veya hakemi olduğu turnuvalar önce, sonra
      yeniden eskiye. Kartın tamamına tıklanır, klavyeyle de açılır.
   5. Form: ad, tempo, eşleştirme yöntemi, tur sayısı, en düşük ve en
      yüksek Elo. Tur sayısı yalnız Hollanda'da görünür ve gönderilir.
      Oluşturma ve düzenleme aynı formu kullanır.
   6. Eksik tur sayısı ile ters Elo aralığında sunucu alan adı vermez.
      Bu iki hatayı form ilgili kutunun altında gösterir.
   7. Olmayan turnuvada "Turnuva bulunamadı." ve listeye dönüş (FR-05.2).
   DUR ve anlat.

B. Hakem, başvuru, onay
   1. TurnuvaAkisiTest'i FR-07.1, FR-08.1 ve FR-09.1 ile uzat.
   2. Hakem atama: baş hakem ve masa hakemi için ayrı seçim. Satırda ad ve
      ID görünür. Atanmış hakem listede yeniden çıkmaz.
   3. Hakemlerin adını yalnız organizatör görebilir (API böyle). Diğer
      roller "Baş hakem atandı", atanan hakemin kendisi "Bu turnuvada
      görevlisiniz" görür.
   4. Başvuru listesi: ad, Elo, durum, Onayla.
   5. Elo'su aralık dışındaki oyuncu, Başvur düğmesi yerine nedeni görür.
      Başvurmamış oyuncunun aldığı 404 hata değildir.
   DUR ve anlat.

C. Tur, maç, puan
   1. Testler: TurnuvaAkisiTest'in sonu (FR-10.1, FR-11.1, FR-16.1),
      Fr12GeriAlmaTest (FR-12.1), Fr16BitirmeTest (FR-16.4). Son ikisi
      hazırlığını HazirTurnuva ile yapar.
   2. Tur göstergesi, maç satırları ve puan tablosu onaylanan taslaktaki
      gibi. Puanlar 1,5 biçiminde yazılır. BAY geçen oyuncuda rakip
      yerine "BAY" yazar, düğme yoktur.
   3. "Sonuç gir" üç seçenek açar: 1 – 0, ½ – ½, 0 – 1. Sonuç ve geri alma
      isteği maçın sürümünü taşır. Arada başkası değiştirdiyse sunucu
      reddeder, ekran yeni sonucu gösterir.
   4. Baş hakem: sonuçsuz maç varken sıradaki tur başlatılamaz ve nedeni
      yazar. İlk turda "Tur başlayınca başvuru ve hakem ataması kapanır"
      notu görünür. Bitirme onayında kaç turun oynandığı yazar.
   5. Yetkisi olmayan kullanıcı için maç ve puan isteği hiç gönderilmez.
   6. Bütün testler geçsin. "Sonuç gir" düğmesini geçici olarak boz,
      TurnuvaAkisiTest'in FR-11.1'de kaldığını gör, geri al.
   7. Ekranları 360 px'te ve yalnız klavyeyle dene. DUR ve anlat.

D. Pipeline
   1. Push için onay iste. Dalda dört aşama yeşil, Deploy atlanmış olmalı.
   2. main'e birleştirmek için yeniden onay iste. Canlıda ana adresi ve
      sürümü kontrol et. Canlıya test verisi yazma.
   3. 02, 07, 08, DURUM.md ve bu dosyanın kaydını güncelle. DUR ve anlat.
```

## Kabul kriterleri
- [x] **A:** Organizatör turnuva açıyor ve düzenliyor, oyuncu "Turnuva oluştur"u görmüyor
- [x] **A:** Detay açıkken yenileyince aynı turnuva geliyor
- [x] **B:** Hakem atama, başvuru ve onay ekrandan yapılıyor
- [x] **B2:** Gelmeyen hakem turnuva sürerken ekrandan değiştiriliyor
- [x] **C:** `TurnuvaAkisiTest` turnuvayı baştan sona oynuyor
- [x] **C:** Bozulan "Sonuç gir" düğmesini E2E yakaladı
- [x] **C:** Mevcut 101 unit ve integration testi ile 7 E2E testi değişmeden geçiyor
- [x] **C:** Ekranlar 360 px'te ve klavyeyle kullanılabiliyor
- [x] **C2:** Görünüm değişti, 19 E2E testi değişmeden geçti
- [x] **D:** Actions'ta bütün aşamalar yeşil, yeni ekranlar canlıda

## Uygulama kaydı
| Tarih | Sürüm | Araç/model | Sonuç | Commit |
|---|---|---|---|---|
| 29.12.2026 | v1, bölüm A | Claude Code / Opus 5.6 | 8 yeni E2E testi yazıldı, 7'si ekranlar yokken beklenen nedenle kaldı. FR-03.1'in oyuncu testi düğme hiç yokken de geçtiği için yanına organizatör testi eklendi. Ekranlardan sonra 15 E2E testi ve mevcut 101 test geçti. 360 px, klavye, olmayan turnuva ve yetkisiz adresler elle denendi. Satırı yazısıyla bulan `ListeliSayfa` eklendi, mevcut `Sayfa` değişmedi | `e1a34e0` |
| 29.12.2026 | v1, bölüm B | Claude Code / Opus 5.6 | `TurnuvaAkisiTest` hakem atama, 4 başvuru ve onayla uzadı, ekran yokken hakem seçiminde kaldı, sonra geçti. 15 E2E ve 101 unit ve integration testi geçti. Elo'su uygun olmayan oyuncu, çift basış, 360 px ve klavye elle denendi. Bulunan kusur: onaylarken turnuva başlamışsa hata mesajı kapanan listeyle birlikte kayboluyordu, mesaj sayfanın üstüne alındı | `b88a659` |
| 29.12.2026 | v2, bölüm B2 | Claude Code / Opus 5.6 | 9 unit, 6 integration ve 2 E2E testi yazıldı. Unit ve integration testleri kod yokken beklenen nedenle kaldı (boş metot, 404). E2E testleri ekrandan sonra ilk kez çalıştırıldı. Sonra 67 unit, 49 integration ve 17 E2E testi geçti. Testler ayrı kopyada, 8090 portunda çalıştı. 360 px, klavye ve eski ekrandan çıkarma elle denendi | `ecd2a13` |
| 29.12.2026 | v2, bölüm C | Claude Code / Opus 5.6 | `TurnuvaAkisiTest` iki tur ve bitirmeyle tamamlandı, `Fr12GeriAlmaTest` ve `Fr16BitirmeTest` yazıldı. Üçü de ekran yokken beklenen yerde kaldı, sonra 19 E2E, 67 unit ve 49 integration testi geçti. "Sonuç gir" düğmesi bir kopyada bozulunca ana test FR-11.1 adımında kaldı. BAY, klavye, 360 px, bayat ekran ve turnuvada olmayan oyuncu elle denendi. Bulunan kusur: uzun adlar dar kartta harf harf bölünüyordu, sonuç oyuncuların altına alındı | `e84386f` |
| 29.12.2026 | v2, bölüm D (ilk kısım) | Claude Code / Opus 5.6 | Dal push edildi. Build, Unit, Integration (MySQL 8.4) ve E2E yeşil, Deploy atlandı. `07` ve `08` güncellendi. `main`'e birleştirme ve canlı kontrol onay bekliyor | [çalışma](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52410097735) |
| 30.12.2026 | v3, bölüm C2 | Claude Code / Opus 5.6 | Bütün ekranlar yeniden giydirildi, backend ve test dosyaları değişmedi. 19 E2E, 67 unit ve 49 integration testi geçti. 11 ekran görünümü 1280 ve 360 px'te taşmasız, en düşük yazı kontrastı bakılan liste ve turnuva ekranında 6,09. Klavye ve filtre denendi. Bulunan kusur: puan tablosunda "0,5" ikiye bölünüyordu, düzeltildi | `1b2060e` |
| 30.12.2026 | v3, bölüm C2 (düzeltme) | Claude Code / Opus 5.6 | Fırat'ın isteğiyle maçlar yukarı alındı, hakem adları bütün rollere açıldı. 3 integration ve 1 E2E testi yazıldı, kod yokken beklenen nedenle kaldı (405, ekranda ad yok). Sonra 67 unit, 52 integration ve 20 E2E testi geçti. 7 görünüm 1280 ve 360 px'te taşmasız | `e8ec2ba`, `98cd63e` |
| 30.12.2026 | v3, tur sayısı önerisi | Claude Code / Opus 5.6 | 4 E2E denemesi yazıldı, 3'ü ekran yokken beklenen nedenle kaldı. Dördüncüsü eşitlik yokken notun çıkmadığını dener, baştan geçer. Sonra 24 E2E, 67 unit ve 52 integration testi geçti. Backend değişmedi | `85e2cd8` |
| 30.12.2026 | v3, bölüm D | Claude Code / Opus 5.6 | Dalın pipeline'ı yeşil çıktı, `main`'e düz birleştirildi. `main`'de Deploy dahil beş aşama yeşil. Canlı sürüm `6663b56` olarak doğrulandı | [çalışma](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52634416534) |
| 30.12.2026 | v3, arama ve ad etiketi | Claude Code / Opus 5.6 | Fırat'ın üç isteği (kurum adı, turnuva arama, sıralamada arama) ve "Siz" işareti eklendi. 6 E2E testi yazıldı, kod yokken beklenen nedenle kaldı. Sonra 30 E2E, 67 unit ve 56 integration testi geçti. Backend değişmedi | `d76d7a5` |
| 30.12.2026 | v3, arama (düzeltme) | Claude Code / Opus 5.6 | Fırat tek turnuvada aramanın çalıştığını fark edemedi. Kutunun altına sonuç sayısı eklendi. 3 test önce kaldı, sonra 30 E2E, 67 unit ve 56 integration testi geçti | `a303afd` |
| 31.12.2026 | v3, masa numarası | Claude Code / Opus 5.6 | Fırat hangi hakemin hangi masaya bakacağını sordu. Hakem turnuvaya atanır, her masaya sonuç girebilir; kural değişmedi. Hakemler masaları paylaşabilsin diye numara ekrana yazıldı. Test önce kaldı, sonra 31 E2E, 67 unit ve 56 integration testi geçti | `250b225` |
| 31.12.2026 | v3, BAY sırası | Claude Code / Opus 5.6 | Döner sistemde BAY 1. masaya yazılıyordu, maçlar Masa 2'den başlıyordu. `RoundRobinStrategy` Fırat'ın onayıyla değişti: yalnız sıra değişti, eşleşme ve renkler aynı. 4 test önce kaldı, sonra 72 unit, 56 integration ve 31 E2E testi geçti | `1f097f9` |
| 31.12.2026 | v3, girişten sonra liste | Claude Code / Opus 5.6 | Fırat giriş yapınca eski turnuvanın açıldığını gördü. Adres eski turnuvada kalmışsa giriş onu açıyordu, testler hep temiz adresle başladığı için yakalamamıştı. Test önce kaldı, sonra 32 E2E, 72 unit ve 56 integration testi geçti | `20c0f97` |
| 31.12.2026 | v3, başlangıç tarihi | Claude Code / Opus 5.6 | Fırat turnuva tarihinin olmadığını fark etti, planı onayladı. API yanıtına `baslangicTarihi`, şemaya `tournament_dates` eklendi; üç rapor testinin yalnız hazırlık satırı değişti. Testler önce kaldı, sonra 80 unit, 62 integration ve 34 E2E testi geçti. Eski veritabanının kopyasıyla da açıldı | `3c7e9e1` |
