# Prompt 09: Arayüzü Tamamlama

**Durum:** Bitti (01.01.2027). Ön bölüm, A ve B `main`'de ve canlıda. C (karanlık mod) yapılmadı.
**Ekle:** `00-ai-working-rules.md`, `02-functional-requirements.md`, `06-yetki-tablosu.md`, `08-test-plan.md`, prompt 06'nın "Tasarım kuralları" bölümü

## Bölümler
Her bölüm kendi testleriyle biter, kullanıcı dener, sonra sıradakine geçilir.

| Bölüm | İş | Not |
|---|---|---|
| Ön | Hakem müsaitliği ve taslak turnuva silme | Kullanıcı istedi (01.01.2027) |
| A | Canlı puan, rapor indirme, itiraz, baş hakem düzeltmesi | Biri dışında API hazır |
| B | Profil sayfası: turnuvalarım, ad, şifre, Elo | Yeni API yolları ister |
| C | Karanlık mod | Yapılmadı (01.01.2027), süre adım 10'a ayrıldı |
| – | Hesap silme | Yapılmayacak (kullanıcı kararı, 01.01.2027) |

## Ön bölüm: hakem müsaitliği ve turnuva silme
**Neden:** Aynı hakem istenildiği kadar turnuvaya atanabiliyordu. Yanlış açılan turnuva da silinemiyordu.

| Kural | Ayrıntı |
|---|---|
| Meşgul hakem | Bitmemiş (taslak veya süren) bir turnuvada görevli hakem. Seçeneklerde görünmez, atanmak istenirse 409 döner |
| Yeniden müsait | Turnuvası bitince, taslağı silinince veya görevden çıkınca |
| Turnuva silme | Yalnız sahibi, yalnız taslakta. Başvurular da silinir. Ekranda önce onay sorulur |

- **Tarihe neden bakılmaz?** Turnuvanın bitiş tarihi yoktur, iki turnuvanın çakıştığı kesin bilinemez.
- **Aynı anda iki atama:** sunucu hakemin satırını kilitler, ikinci istek ilkinin bitmesini bekler ve 409 alır.
- **API:** `GET /api/hakemler` aynı kalır. `GET /api/hakemler?musait=true` yalnız müsait olanları verir.
- **Eski veriler:** zaten iki turnuvada olan hakem yerinde kalır, kural yeni atamalara uygulanır.
- **Agent:** her hazır durum kendi hakemlerini açar, yoksa ikinci senaryoda hakem meşgul olurdu.

Koşullar: FR-04.11, FR-04.12, FR-06.12 – FR-06.14.

**Görünüm (kullanıcı seçti, 01.01.2027):** Turnuva sayfasının bütün bölümlerinde koyu başlık şeridi, kişiler baş harfli kartlarda, boş görev kesik çizgili kutuda. Liste kendiliğinden yenilenmez, seçim kutusunun altında "Listeyi yenile" vardır. Turnuva kartında tarih üst şeritte, durumun yanında, daha küçük ve soluktur.

## Bölüm A
| Sıra | Ekranda ne olur | Nasıl |
|---|---|---|
| A1 | **Canlı puan:** biri sonuç girince açık sayfalar yenilenmeden değişir | Sayfa `/ws`'e bağlanır. Olay gelince veriyi sunucudan yeniden okur, böylece maç, puan ve durum hep aynı kaynaktan gelir. Bağlantı koparsa yeniden bağlanır, yetki yüzünden kapatıldıysa denemez |
| A2 | **Rapor:** turnuva sahibi biten turnuvada "PDF indir" ve "CSV indir" görür | Dosya oturum bilgisiyle istenir. Anahtar adrese yazılmaz |
| A3 | **İtiraz:** masa hakemi güncel turdaki maça itiraz açar, kendisi karar verir veya baş hakeme iletir. Baş hakem iletilene karar verir | İki hakem de turnuvanın itirazlarını tek listede görür. Oyuncu yalnız kendi maçlarındakini görür (kullanıcı kararı, 01.01.2027), organizatör görmez |
| A4 | **Düzeltme:** baş hakem girilmiş bir sonucu, geçmiş turda da olsa düzeltir | Eski tur, tur çizgisine basılarak açılır (FR-14.7, yapıldı) |

**Yeni API yolu (A3):** `GET /api/turnuvalar/{id}/itirazlar`, turnuvanın bütün itirazlarını atanmış hakemlere verir. Bugün itirazlar yalnız tek tek maçtan okunuyor: 16 maçlık turda her yenilemede 16 istek gerekirdi ve geçmiş turda kalmış bir itiraz gözden kaçardı. O itiraz kapanmadan turnuva da bitmez (FR-16.2).

**Bu bölümde yok:** sonuç geçmişinin ekranı. Onaylı oyuncu taslakta canlı yayına bağlanamaz (FR-14.6), ilk turun başladığını sayfayı yenileyince görür.

### Onaylanınca `02`'ye eklenecek koşullar
| Koşul | Durum | Beklenen | Seviye |
|---|---|---|---|
| FR-13.4 | Baş hakem geçmiş turdaki sonucu ekrandan düzeltir | Puan değişir, güncel turun eşleşmeleri aynı kalır | E |
| FR-17.5 | Masa hakemi itiraz açıp iletir, baş hakem karar verir | Karar iki ekranda da yazar | E |
| FR-17.6 | Turnuvanın itirazları istenir | Atanmış hakemler bütün turların itirazlarını görür, diğerleri 403 alır | I |

FR-15.1, FR-15.4 ve FR-18.4 `02`'dedir, testleri yazıldı.

### Onaylanınca izin verilen değişiklikler
Bunların dışındaki her mevcut dosya değişikliği yeniden sorulur. `schema.sql`, mevcut API yanıtları ve yeni paket yok.

1. **Backend, yalnız yeni yol için:** `ApiRoutes`'a bir satır, `AppealController`, `AppealService` ve `AppealRepository`'ye birer yeni metot. Mevcut metotlar değişmez.
2. **`api-test.html`'e bir satır:** mevcut bir test her API yolunun bu sayfada olmasını ister.
3. **`06`'ya bir satır:** agent'ın ve yetki testinin kullandığı tablo.
4. **Arayüz:** `TurnuvaEkrani`, `TurBolumu`, `MacSatiri`, `TurYonetimiBolumu`, `api.ts`, `maclar.ts`, `izinler.ts`, `turnuvaDetayi.ts`, `metinler.ts`, `genel.css` ve yeni dosyalar.
5. **Test desteği:** `TarayiciTesti`'ne indirme klasörü, `HazirTurnuva` ve `TurnuvaSayfasi`'na yeni metotlar. Mevcut testler değişmez.
6. **Dokümanlar:** `02`, `06`, `07`, `DURUM.md` ve bu dosya.

### Kabul kriterleri
- [x] Oyuncunun açık sayfasında puan, yenilemeden değişti
- [x] PDF ve CSV indi, Türkçe harfler doğru
- [x] İtiraz açıldı, iletildi, karara bağlandı
- [x] Geçmiş turdaki sonuç düzeltildi, eşleşmeler değişmedi
- [x] 360 px genişlikte taşma yok, klavyeyle kullanılabiliyor
- [x] Mevcut unit, integration ve E2E testleri geçiyor

## Profil sayfası
**Neden:** Kullanıcı kendi bilgilerini ve turnuvalarını tek yerde göremiyor, yanlış yazdığı adı veya eskiyen Elo'yu düzeltemiyor. Üst çubuktaki ada basınca açılır.

| Bölüm | Kural |
|---|---|
| Turnuvalarım | Açtığı, hakem olduğu veya başvurduğu turnuvalar |
| Ad | Başlamış turnuvada eski ad kalır, çünkü oyuncu listesi ilk turda kaydedilir |
| Şifre | Eski şifre sorulur. Değişince diğer cihazlardaki oturumlar kapanır, bu oturum açık kalır |
| Elo | Yalnız oyuncuda görünür. Başlamış turnuvada eski Elo kalır, yeni başvurularda yeni Elo geçerlidir |

Koşullar adımın başında numaralanıp `02`'ye eklenir:
- Oyuncu, taslak bir turnuvaya başvurmuşken Elo'sunu o turnuvanın aralığı dışına çıkarırsa 409 alır, eski Elo kalır. Yoksa düşük Elo'yla girip sonra yükseltebilirdi (FR-04.5'in oyuncu tarafı).
- Oyuncu olmayan biri Elo gönderirse 422.
- Eski şifre yanlışsa 422. 401 dönmez, çünkü arayüz 401'de oturumu kapatır.
- Yeni şifre kayıttaki kurala uyar (en az 8 karakter).

`schema.sql` ve mevcut API yanıtları değişmez, yalnız yeni adresler eklenir.

**Bilinen sınırlama:** Gerçekte Elo'yu federasyon belirler. Burada oyuncu kayıtta olduğu gibi kendisi yazar.

## Oyuncu sayfası
Kullanıcının isteği (01.01.2027). Turnuva sayfası dolu olduğu için ayrı sayfadır, puan durumundaki ada basınca açılır. İki parça:

1. **Turnuvadaki durumu ve maçları** (FR-20.1 – FR-20.5). Veri `GET /api/turnuvalar/{id}/durum` ve `/maclar` adreslerinden gelir, sunucu değişmez.
2. **Genel istatistik ve grafik:** bütün turnuvalardaki galibiyet, beraberlik ve yenilgi. Yeni adres: `GET /api/oyuncular/{id}/istatistik`. Giriş yapmış herkes toplamı görür. Turnuva turnuva dökümü ve maçları yalnız o turnuvanın puan durumunu görebilenler görür (FR-20.6 – FR-20.8). Sonuçsuz maç ve BAY sayılmaz. Grafik için paket eklenmez.

## Çekilme
Kullanıcının isteği (01.01.2027): gelmeyen oyuncunun maçı girilemeyince tur kilitleniyordu. Kurallar BR-11 ve FR-21'dedir.

- Turnuva başlamadan oyuncu başvurusunu geri çeker: `DELETE /api/turnuvalar/{id}/kayitlar/ben`.
- Turnuva sürerken oyuncu çekilir (`POST /api/turnuvalar/{id}/cekil`) veya baş hakem onu çeker (`POST /api/turnuvalar/{id}/oyuncular/{oyuncuId}/cekil`).
- Çekilenler yeni `tournament_withdrawals` tablosundadır, mevcut tablolar değişmez. Puan durumu yanıtına `cekildi` alanı eklendi.
- Eşleştirme yöntemlerinin farkı `Pairing.keepsWithdrawn()` ile belirlenir, stratejilerin kodu değişmez.

## Karanlık mod
Açık, koyu veya cihazın ayarı. Seçim tarayıcıda saklanır, veritabanına yazılmaz. Renkler yalnız `renkler.css`'te değişir, yazı kontrastı iki modda da en az 4,5 olur.

## Uygulama kaydı
| Tarih | Sürüm | Araç/model | Sonuç | Commit |
|---|---|---|---|---|
| 01.01.2027 | Ön bölüm | Claude Opus 5.6 | Unit ve integration 305/305, E2E 36/36, agent anahtarsız 10/10. Hakem kilidi kaldırılınca aynı hakemi 6 turnuva birden aldı, kilitle biri. Onayla değişen eski dosyalar: `MatOpsApiTest` (her test kendi hakemleri, 405 denemesi `/turnuvalar` adresinde), `turnuva_seeder.py` (önce biten örnek) | `f3550dd` |
| 01.01.2027 | Ön bölüm, görünüm | Claude Opus 5.6 | E2E 37/37, 360 px'te taşma yok. Hakem değiştirme testi bir kez kaldı: açık seçim kutusundaki adı atanmış kart sanıyordu. Artık kutunun kapanmasını bekliyor | `3188d49` |
| 01.01.2027 | Ön bölüm, bütün roller | Claude Opus 5.6 | E2E 37/37. Dört rolün turnuva sayfasına gözle bakıldı, 360 px'te taşma yok | `8bbc638` |
| 01.01.2027 | A1, canlı puan | Claude Opus 5.6 | İki yeni test önce kaldı, sonra geçti. Unit ve integration 305/305. E2E 39/39 (birinde Chrome yük altında açılamadı, yeniden çalışınca geçti). Denerken bulundu: turnuva okuma sürerken biterse hakem iki listede birden geliyordu, düzeltildi | `f87156d` |
| 01.01.2027 | A2, rapor indirme | Claude Opus 5.6 | Test önce kaldı, sonra geçti. Yetki bilerek bozulunca baş hakem testi kaldı. Unit ve integration 305/305, E2E 41/41 | `6a70a2b` |
| 01.01.2027 | A2, CSV biçimi ve düğme rengi | Claude Opus 5.6 | Kullanıcı CSV'yi Excel'de açınca her satır tek sütuna düştü. Onayla sütunlar `;`, puan `2,5` oldu, üç eski test yeni biçime çevrildi (önce kaldı, sonra geçti). Türkçe Excel'de açıldı: 5 sütun, puanlar sayı. Beyaz düğmeler basılınca yeşile döner | `575de42`, `28806b6` |
| 01.01.2027 | Geçmiş turlar ve BAY yazısı | Claude Opus 5.6 | Kullanıcının önerisi: tur çizgisine basınca o turun maçları gelir. İki test önce kaldı, sonra geçti. Unit 187/187, E2E 43/43, 360 px'te taşma yok. Backend değişmedi | `178f3ef` |
| 01.01.2027 | A3, itiraz | Claude Opus 5.6 | Sunucu testi önce 404 ile, iki ekran testi düğme olmadığı için kaldı, sonra geçtiler. Unit ve integration 307/307, agent anahtarsız geçti. E2E 45/45 (birinde Chrome yük altında açılamadı, yeniden çalışınca geçti). Karar bekleyen itiraz varken "Turnuvayı bitir" kapalıdır ve nedeni yazar. 360 px'te taşma yok | `c306927` |
| 01.01.2027 | A3, oyuncunun itirazları | Claude Opus 5.6 | Kullanıcının isteği: oyuncu kendi maçındaki itirazı ve kararını görür. Yeni adres `GET /api/turnuvalar/{id}/itirazlar/ben`. Canlı yayın itirazı yalnız hakeme haber verir, oyuncu sayfa yenilenince görür. İki test önce kaldı, sonra geçti. Unit ve integration 309/309, E2E 46/46, agent anahtarsız geçti | `e6aeeeb` |
| 01.01.2027 | A4, sonuç düzeltme | Claude Opus 5.6 | Test önce düğme olmadığı için kaldı, sonra geçti. Unit ve integration 309/309, E2E 47/47, agent anahtarsız geçti. 360 px'te taşma yok. Backend değişmedi. Bölüm A bitti | `24b4808` |
| 01.01.2027 | `main`'e birleştirme | Claude Opus 5.6 | `7179cb3`. GitHub'da Build, Unit, Integration (MySQL), E2E ve AI Agent geçti. Deploy, Railway'e gönderme adımında kaldı ([çalışma](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/53167299236)) | `7179cb3` |
| 01.01.2027 | Profil: ad, Elo, şifre | Claude Opus 5.6 | Koşullar FR-19.1 – FR-19.5. Sunucu ve ekran testleri önce kaldı, sonra geçti. Unit ve integration 320/320, E2E 49/49, agent anahtarsız geçti. 360 px'te uzun e-posta etiketi bölüyordu, düzeltildi. Kalan: Turnuvalarım | `6f4262d` |
| 01.01.2027 | Profil düğmesi, çıkışın taşınması | Claude Opus 5.6 | Kullanıcının isteği: ada basıldığı belli olmuyordu. Sağ üstte Profil düğmesi var, çıkış profil sayfasında (FR-19.6). Unit ve integration 320/320, E2E 50/50 | `95fe678` |
| 01.01.2027 | Turnuvalarım | Claude Opus 5.6 | `GET /api/ben/turnuvalar` (FR-19.7). Testler önce kaldı, sonra geçti. Çıkış düğmesi kırmızı ve sayfanın sağ üstünde. Unit ve integration 323/323, E2E 51/51, agent anahtarsız 11 test geçti. Profil sayfası bitti | `a890f13` |
| 01.01.2027 | `main`'e birleştirme, adım 9'un sonu | Claude Opus 5.6 | GitHub'da altı aşama da geçti, canlı sürüm `3dcc0fa` ([çalışma](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/53173727723)) | `3dcc0fa` |
| 01.01.2027 | Son görünüm düzeltmeleri | Claude Opus 5.6 | Oyuncunun maçı başta ve işaretli (FR-10.12), başvurduğu turnuva listede işaretli ve başta (FR-05.5). İki test önce kaldı, sonra geçti. Silme düğmesi kırmızı, giriş sayfasında kısa tanıtım; ikisine gözle bakıldı. Unit ve integration 323/323, E2E 53/53, 360 px'te taşma yok. Sunucu değişmedi | `bbab938` |
| 01.01.2027 | Giriş sayfası | Claude Opus 5.6 | Sol taraf büyük tahtayla denendi (`492e27f`), kullanıcı beğenmedi. Kısa tanıtım yazıları da kaldırıldı, sayfa ilk halinde | `f94d0f0` |
| 01.01.2027 | Oyuncu sayfası, maçlar | Claude Opus 5.6 | Puan durumundaki ada basınca açılır (FR-20.1 – FR-20.5). Beş test önce kaldı, sonra geçti. Unit ve integration 323/323, E2E 58/58, 360 px'te taşma yok. Kullanıcının isteğiyle sütun başlıkları eklendi. Sunucu değişmedi | `e98e0b6` |
| 01.01.2027 | Oyuncu sayfası, genel istatistik | Claude Opus 5.6 | `GET /api/oyuncular/{id}/istatistik` ve grafik (FR-20.6 – FR-20.8). Sunucu testleri önce kaldı, sonra geçti. `SenaryoAyiklama` ve `Ai04YetkiTablosuTest` yeni adresteki numarayı tanısın diye birer satır aldı. Unit ve integration 332/332, E2E 59/59, agent anahtarsız 11 test geçti. 360 px'te taşma yok | `e2a4c1e` |
| 01.01.2027 | Çekilme | Claude Opus 5.6 | FR-21. Sunucu ve ekran testleri önce kaldı, sonra geçti. Onay ile geri çekme aynı anda gelince organizatör 500 alıyordu, test yakaladı, artık 409 alır. Unit ve integration 348/348, E2E 62/62, agent anahtarsız 11 test geçti. 360 px'te taşma yok | `feat(cekilme)` |
