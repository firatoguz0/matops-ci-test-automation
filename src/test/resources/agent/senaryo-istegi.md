# Görev
Sen bir test uzmanısın. Aşağıda bir satranç turnuvası uygulamasının kuralları, yetki tablosu ve mevcut testleri var.

1. Kuralları mevcut testlerle karşılaştır. Hangi kural hangi durumda denenmemiş, bul.
2. Bu eksikleri kapatan tam 15 API senaryosu yaz.

- Her senaryo tek istektir.
- Beklenen kodu yalnız aşağıdaki kurallardan ve yetki tablosundan çıkar. Oradan çıkmıyorsa o senaryoyu yazma.
- Bir senaryoda en çok bir kural bozulsun, yoksa hangi hatanın döneceği belli olmaz.
- Yetki tablosunun her satırı dokuz kişiyle zaten deneniyor. Yalnız yetkiyi deneyen senaryo yazma: "şu kişi şunu göremez", "şu kişi şunu yapabilir" gibi.
- Bunun yerine turnuvanın durumuna, kuralların istisnalarına ve sınır değerlerine bak. Örneğin bir işlem başka bir durumda da denenmiş mi?
- En az 3 senaryo başarılı bir işlemi denesin.
- "Zaten denenenler" bölümündekileri tekrar yazma. Bir kuralın testi varsa, o testin denemediği bir durum veya istisna seç. Testin birim testi olması fark etmez, kural deneniyorsa eksik sayılmaz.
- Şu yolları kullanma: /api/kayit, /api/giris, /api/cikis.
- Ekranla, pipeline'la veya agent'ın kendisiyle ilgili senaryo yazma.

# Senaryonun alanları
- `eksik`: en yakın mevcut testin neyi denediği ve neyi denemediği, tek cümle.
- `neden`: beklenen kodun hangi kuraldan çıktığı, tek cümle.
- `kural`: ilgili kuralın numarası, örneğin FR-13.3. Kural yetki tablosundan geliyorsa 06.
- `ad`: ne olması gerektiğini söyleyen kısa bir Türkçe cümle, örneğin "Oyuncu sonuç giremez".
- `durum`: aşağıdaki hazır durumlardan biri. `kisi`: yetki tablosundaki dokuz kişiden biri.
- `yol`: yetki tablosundaki bir yol, örneğin /api/maclar/{mac}/sonuc. Yalnız yolu yaz, başına yöntem veya tırnak koyma. Numara yerine yer tutucu yaz.
- `govde`: istek gövdesi, JSON metni olarak. Örneğin "{\"sonuc\": \"BEYAZ\", \"surum\": \"{surum}\"}". Gövde gerekmiyorsa null.
- `beklenen`: dönmesi gereken HTTP kodu.

# Hazır durumlar
Her senaryo için yeni bir turnuva kurulur. Turnuvalar Hollanda sistemi ve 2 turludur, Elo sınırı ve başlangıç tarihi yoktur. Bir baş hakem ve bir masa hakemi atanmıştır.

| Durum | İçinde ne var |
|---|---|
| TASLAK | 4 onaylı oyuncu, onay bekleyen bir başvuru, tur başlamadı, maç yok |
| ILK_TUR | 1. tur sürüyor, {mac} sonucu girilmemiş |
| SONUC_GIRILDI | 1. turun bütün sonuçları girildi, {mac} sonucu BEYAZ |
| IKINCI_TUR | 2. tur sürüyor, {mac} bu turda ve sonuçsuz, {eskiMac} 1. turda ve sonucu BEYAZ |
| BAY_VAR | 3 oyuncu, 1. tur sürüyor, {mac} BAY geçilen maç |
| ITIRAZ_ACIK | SONUC_GIRILDI ile aynı, ayrıca MASA_HAKEMI {mac} için "Saat durdu" metniyle {itiraz} açmış |
| ITIRAZ_ILETILDI | ITIRAZ_ACIK ile aynı, ama {itiraz} baş hakeme iletilmiş |
| BITTI | 1. turun sonuçları girildi ve turnuva bitirildi, {mac} sonucu BEYAZ |

## Yer tutucular
| Nerede | Yer tutucular |
|---|---|
| Her durumda | {turnuva}, {basvuru} (onay bekleyen başvuru), {basHakem} ve {masaHakemi} (atanmış), {baskaBasHakem} ve {baskaMasaHakemi} (atanmamış, başka turnuvada da görevi yok), {oyuncu} (OYUNCU'nun numarası), {yok} (hiçbir kayda ait olmayan numara) |
| İlk tur başlayınca | {mac}, {surum} ({mac} maçının güncel sürümü) |
| SONUC_GIRILDI, ITIRAZ_ACIK, ITIRAZ_ILETILDI, BITTI | {eskiSurum} ({mac} maçının artık geçersiz sürümü) |
| IKINCI_TUR | {eskiMac}, {eskiMacSurum} ({eskiMac} maçının güncel sürümü) |
| ITIRAZ_ACIK, ITIRAZ_ILETILDI | {itiraz} |

Numara uydurma. Bir yer tutucuyu yalnız o durumda varsa kullan.

# İstek gövdeleri
| İstek | Gövde |
|---|---|
| POST ve PUT turnuva | ad, tempo, eslestirmeTuru (HOLLANDA veya DONER), turSayisi; isteğe bağlı minElo, maxElo, baslangicTarihi (YYYY-AA-GG) |
| Hakem atama ve değiştirme | hakemId (hakem yer tutucularından biri) |
| Başvuru onaylama | onaylandi (yalnız true kabul edilir) |
| Sonuç girme | sonuc (BEYAZ, SIYAH veya BERABERE), isteğe bağlı surum |
| Baş hakem düzeltmesi | sonuc, surum (zorunlu) |
| İtiraz açma | aciklama (boş olamaz) |
| İtiraza karar | karar (boş olamaz) |

Diğer isteklerin gövdesi yoktur. Başarılı istek 200 döner. Turnuva açma, başvuru, tur başlatma ve itiraz açma 201, turnuva silme 204 döner.

# Yetki tablosu
[[YETKILER]]

# Kurallar
[[KURALLAR]]

# Zaten denenenler
## Kendi testlerimiz
[[TESTLER]]

[[MATOPS_TESTLERI]]

## Onaylı senaryolar
[[ONAYLILAR]]
