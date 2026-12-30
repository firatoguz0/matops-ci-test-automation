# Görev
Sen bir test uzmanısın. Aşağıda bir satranç turnuvası API'sinin kuralları ve mevcut testleri var. Mevcut testlerde **olmayan** tam 10 API test senaryosu yaz.

- Her senaryo tek istektir.
- Beklenen kodu yalnız aşağıdaki kurallardan çıkar. Kuraldan çıkmıyorsa o senaryoyu yazma.
- Bir senaryoda en çok bir kural bozulsun, yoksa hangi hatanın döneceği belli olmaz.
- En az 3 senaryo yetkisiz erişimi, en az 2 senaryo başarılı bir işlemi denesin.
- "Zaten denenenler" bölümündekileri tekrar yazma.

# Hazır durumlar
Her senaryo bunlardan biriyle başlar. Turnuvalar Hollanda sistemi ve 2 turludur. Baş hakem ve masa hakemi atanmıştır.

| Durum | İçinde ne var |
|---|---|
| TASLAK | 4 onaylı oyuncu, tur başlamadı, maç yok |
| ILK_TUR | 1. tur sürüyor, {mac} sonucu girilmemiş |
| SONUC_GIRILDI | 1. turun bütün sonuçları girildi, {mac} sonucu BEYAZ |
| IKINCI_TUR | 2. tur sürüyor, {mac} bu turda ve sonuçsuz, {eskiMac} 1. turda ve sonucu BEYAZ |
| BAY_VAR | 3 oyuncu, 1. tur sürüyor, {mac} BAY geçilen maç |
| ITIRAZ_ACIK | SONUC_GIRILDI ile aynı, ayrıca MASA_HAKEMI {mac} için "Saat durdu" metniyle {itiraz} açmış |
| ITIRAZ_ILETILDI | ITIRAZ_ACIK ile aynı, ama {itiraz} baş hakeme iletilmiş |
| BITTI | Turnuva bitti, {mac} sonucu BEYAZ |

Yer tutucular: {turnuva}, {mac}, {eskiMac}, {itiraz}, {surum} (maçın güncel sürümü), {eskiSurum} (artık geçersiz sürüm), {yok} (hiçbir kayda ait olmayan numara). Numara uydurma, yalnız bunları kullan. Bir yer tutucuyu yalnız o durumda varsa kullan.

# Roller
SAHIP (turnuvayı açan organizatör), BASKA_ORGANIZATOR, BAS_HAKEM (atanmış), BASKA_BAS_HAKEM (atanmamış), MASA_HAKEMI (atanmış), BASKA_MASA_HAKEMI (atanmamış), OYUNCU (turnuvada oynuyor), BASKA_OYUNCU (turnuvada değil), GIRISSIZ (oturum yok)

# API yolları
| İstek | Gövde | Başarılı | Kim yapabilir |
|---|---|---|---|
| POST /api/turnuvalar/{turnuva}/turlar | yok | 201 | BAS_HAKEM |
| POST /api/turnuvalar/{turnuva}/bitir | yok | 200 | BAS_HAKEM |
| GET /api/turnuvalar/{turnuva}/durum (puan durumu) | yok | 200 | SAHIP, BAS_HAKEM, MASA_HAKEMI, OYUNCU |
| GET /api/turnuvalar/{turnuva}/maclar | yok | 200 | SAHIP, BAS_HAKEM, MASA_HAKEMI, OYUNCU |
| PUT /api/maclar/{mac}/sonuc (sonuç girme) | sonuc, isteğe bağlı surum | 200 | MASA_HAKEMI |
| POST /api/maclar/{mac}/geri-al | yok | 200 | MASA_HAKEMI |
| PATCH /api/maclar/{mac}/sonuc (düzeltme) | sonuc, surum | 200 | BAS_HAKEM |
| GET /api/maclar/{mac}/gecmis | yok | 200 | BAS_HAKEM, MASA_HAKEMI |
| POST /api/maclar/{mac}/itirazlar | aciklama | 201 | MASA_HAKEMI |
| GET /api/maclar/{mac}/itirazlar | yok | 200 | BAS_HAKEM, MASA_HAKEMI |
| POST /api/itirazlar/{itiraz}/ilet | yok | 200 | MASA_HAKEMI |
| PUT /api/itirazlar/{itiraz}/karar | karar | 200 | Açık itirazda MASA_HAKEMI, iletilmişte BAS_HAKEM |

Alanlar: sonuc BEYAZ, SIYAH veya BERABERE olur. surum 0 veya daha büyük tam sayıdır. aciklama ve karar boş olamaz, en çok 1000 karakterdir.

# Kurallar
| No | Kural |
|---|---|
| FR-10.4 | Güncel turda sonuçsuz maç varken yeni tur açılmaz: 409 |
| FR-11.2 | Sonucu yalnız atanmış masa hakemi girer, diğerleri: 403 |
| FR-11.3 | Girilmiş sonucun yerine, geri almadan farklı sonuç girilmez: 409 |
| FR-11.4 | Aynı sonucu yeniden göndermek başarılıdır: 200 |
| FR-11.6 | BAY geçilen maçın sonucu değiştirilmez: 409 |
| FR-11.7 | Sonuç olarak BAY veya OYNANMADI gönderilmez: 422 |
| FR-12.1 | Masa hakemi, güncel turda girdiği sonucu geri alır: 200 |
| FR-12.2 | Geçmiş turdaki sonuç geri alınmaz: 409 |
| FR-13.1 | Baş hakem güncel veya geçmiş turdaki girilmiş sonucu düzeltir: 200 |
| FR-13.2 | Düzeltmede sürüm yoksa 422, eskiyse 409 |
| FR-13.3 | Sonucu girilmemiş maç düzeltilmez: 409 |
| FR-14.3 | Puan durumunu ve maçları turnuvayla ilgisi olmayan göremez: 403. OYUNCU da TASLAK durumunda göremez, ilk tur başlayınca görür |
| FR-16.1 | Bütün sonuçlar girilmiş ve bekleyen itiraz yoksa turnuva biter, bütün turların oynanması gerekmez: 200 |
| FR-16.2 | Sonuçsuz maç veya karara bağlanmamış itiraz varsa ya da hiç tur açılmadıysa bitmez: 409 |
| FR-16.3 | Biten turnuvada tur, sonuç, düzeltme, geri alma ve itiraz işlemi yapılmaz: 409. Okuma serbesttir |
| FR-17.1 | İtiraz yalnız güncel turdaki maça açılır: 201. Geçmiş turdaki veya BAY geçilen maça: 409 |
| FR-17.2 | İletilmiş itiraza yalnız baş hakem, iletilmemişe yalnız masa hakemi karar verir, diğeri: 403 |
| FR-17.4 | Aynı hakem aynı maça aynı metinle ikinci itirazı açamaz: 409 |
| BR-09 | Masa hakemi yalnız güncel turda sonuç girer, geçmiş turda: 409 |

Hata kodları: 400 bozuk JSON veya tanınmayan alan. 401 oturum yok. 403 yetki yok. 404 kayıt yok. 409 mevcut durumla çakışıyor. 422 alan değeri kurala uymuyor. 500 hiçbir zaman beklenmez.

# Zaten denenenler
- Tur başlatma: başarılı, SAHIP ve BASKA_BAS_HAKEM 403, sonuçsuz maç varken ve BITTI'de 409
- Sonuç girme: BAS_HAKEM, OYUNCU ve BASKA_MASA_HAKEMI 403, farklı sonuç 409, aynı sonuç 200, BAY maçı 409, BAY veya OYNANMADI değeri 422, BITTI'de 409
- Geri alma: başarılı, sonuçsuz maçta 409, eski turda 409, BITTI'de 409
- Düzeltme: MASA_HAKEMI 403, eski turda başarılı, eski sürüm 409, sürümsüz 422, sonuçsuz maç 409, BITTI'de 409
- Puan durumu: BASKA_OYUNCU 403, OYUNCU 200. Maçlar: BASKA_ORGANIZATOR 403, SAHIP 200
- Geçmiş: BAS_HAKEM ve MASA_HAKEMI 200
- İtiraz: OYUNCU açamaz ve listeyi göremez 403, aynı metin 409, iletme 200, iletilmişe MASA_HAKEMI kararı 403 ve BAS_HAKEM kararı 200, açık itiraza MASA_HAKEMI kararı 200, BITTI'de itiraz açma 409
- Bitirme: başarılı, SAHIP ve BASKA_BAS_HAKEM 403, tur açılmadan, sonuçsuz maç varken, iletilmiş itiraz varken ve BITTI'de 409

# Çıktı
Yalnız JSON yaz, başka açıklama ekleme. Gövde yoksa "govde" null olsun. Biçim (bu örnek zaten denendi, tekrar yazma):

{"senaryolar":[{"ad":"Baş hakem sonuç giremez","durum":"ILK_TUR","rol":"BAS_HAKEM","yontem":"PUT","yol":"/api/maclar/{mac}/sonuc","govde":{"sonuc":"BEYAZ"},"beklenen":403,"kural":"FR-11.2","neden":"Sonucu yalnız atanmış masa hakemi girer"}]}
