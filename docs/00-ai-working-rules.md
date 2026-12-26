# 00: AI Çalışma Kuralları

> Durum: **TASLAK**, onay bekliyor.

Bu dosya **her prompt ile birlikte** yapay zekâya verilir.

## Öncelik
Projenin ana konusu ve sunulacak kısmı **testler ve CI/CD pipeline'ıdır**. Arayüz ve uygulama, test edilecek ürünü oluşturur. Zaman daralırsa ekran sayısı azaltılır, test aşaması azaltılmaz.

## Çalışma sırası
Her iş şu sırayla ilerler. Adım atlanmaz.

1. **Gereksinim:** `02` içinde kodu ve kabul koşulları yazılır.
2. **Prompt:** `prompts/` altında kapsamı ve sınırı yazılır. **Kullanıcı onaylamadan kod yazılmaz.**
3. **Test:** Kabul koşullarının testi yazılır ve beklenen sebeple kaldığı görülür.
4. **Kod:** Testi geçirecek kadar kod yazılır.
5. **İnceleme:** Ne yapıldığı sade Türkçeyle anlatılır, kullanıcı dener.
6. **Commit:** Testler geçince tek konulu commit atılır. Push ve `main`'e birleştirme kullanıcının onayıyla yapılır.

Kodu zaten var olan (**Mevcut**) özelliklerde 4. adım yoktur, eksik testi yazılır.

## Genel
1. Kaynak doğruluk dokümanlardır. Dokümanda olmayan ekran, tablo, alan, rol, API yolu veya paket eklenmez. Gerekiyorsa önce sorulur.
2. Bir prompt'ta yalnız o prompt'un kapsamı değişir.
3. Belirsizlikte varsayım yapılmaz, soru yazılır.
4. Gereksinim değişirse önce doküman, sonra test, sonra kod değişir.
5. Kullanıcının önerisinden daha iyi bir yol varsa gerekçesiyle söylenir, kararı kullanıcı verir.

## Test kuralları
1. Her test bir gereksinime bağlıdır: `@Tag("FR-11")` etiketi taşır, adı kabul koşuluyla başlar: `@DisplayName("FR-11.2: ...")`.
2. Her test seviyesini etiketle belirtir: `unit`, `integration` veya `e2e`.
3. **Kalan testi geçirmek için test gevşetilmez, silinmez veya atlanmaz.** Önce hatanın kodda mı, testte mi, gereksinimde mi olduğu bulunur.
4. Testler birbirinden bağımsızdır, her test kendi verisini oluşturur.
5. Unit test Spring'i ve veritabanını açmaz.
6. Selenium öğeleri `data-testid` ile bulur. `Thread.sleep` kullanılmaz, beklenen durum beklenir.
7. Çalıştırılmayan test "geçti" diye yazılmaz.

## AI Agent kuralları
1. Yapay zekâ senaryo **önerir** ve sonucu **yorumlar**. Testin geçip geçmediğine kod karar verir.
2. Yapay zekâya şifre, token, API anahtarı veya gerçek kişi verisi gönderilmez.
3. Agent yalnız test ortamına istek atar, canlı ortama atmaz.

## Mimari ve desenler
MatOps'un katman düzeni ve [tasarım desenleri](tasarim-desenleri.md) korunur. Onay alınmadan değiştirilmez.

1. Yeni kod mevcut desene uyar:

| İhtiyaç | Uyulacak desen |
|---|---|
| Yeni eşleştirme yöntemi | Strategy: yeni bir `PairingStrategy` |
| Turnuva durumuna bağlı izin | State: `TournamentStatus` |
| Sonuç girme ve geri alma | Command: `EnterScoreCommand` |
| Yeni canlı olay | Observer: `TournamentPublisher` ve bir dinleyici |
| Yeni rapor biçimi | Factory Method: yeni bir `ReportCreator` |
| Turnuva oluşturma | Builder: `Tournament.Builder` |
| Tur, skor ve puan işlemleri | Facade: `TournamentFacade` |
| Veritabanı sorgusu | Repository |
| İstek ve yanıt alanları | DTO: `requests` ve `resources` |
| AI Agent'ın yapay zekâ servisine bağlanması (yeni) | Adapter |
| AI Agent'ın sonuç kontrolleri (yeni) | Strategy |
| Selenium ekran sınıfları (yeni) | Page Object |
| Test verisi hazırlama (yeni) | Builder |

2. Şunlardan önce **nedeni anlatılır ve onay alınır:** mevcut sınıfı taşımak, silmek, yeniden adlandırmak veya bölmek; metot imzasını, API yanıtını, `schema.sql`'i ya da mevcut bir testi değiştirmek.
3. Bir desen testi zorlaştırıyorsa desen bozulmaz, sorun kullanıcıya anlatılır.

## Kod
**Backend (Java):** Mevcut düzen korunur: `routes → controllers → services → repositories`. İş kuralı ve yetki denetimi `services` ve `models` katmanındadır.

**Arayüz (React + TypeScript):** `screens → services → API`. Ekranlar API'yi doğrudan çağırmaz. TypeScript'te `any` kullanılmaz. Her ekran yükleniyor, hata ve boş durumlarını gösterir.

Kullanıcıya görünen metinler Türkçedir.

## Güvenlik
- Şifre, anahtar ve bağlantı bilgisi koda veya Git'e yazılmaz. Pipeline'da GitHub Secrets kullanılır.
- Arayüzde düğme gizlemek yetkilendirme sayılmaz, kural sunucuda da vardır.

## Kayıt
Ayrı bir kayıt defteri yoktur. Adım bitince ilgili prompt dosyasının sonundaki **Uygulama kaydı** bölümüne şunlar yazılır: tarih, kullanılan araç/model, sonuç (test sayısı) ve commit. Ardından `07` ve `DURUM.md` güncellenir.
