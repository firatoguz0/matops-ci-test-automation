# 06: Yetki Tablosu

> Durum: Onaylandı (01.01.2027, prompt 08 ile).

Hangi istek kime açık? Tablo koddan çıkarıldı, yeni kural eklemez. AI Agent bu dosyayı okur: **tabloya göre yetkisiz birinin isteği kabul edilirse kesin hatadır** (AI-04.2).

## Kişiler
Rol tek başına yetmez, kişinin o turnuvayla ilişkisi de önemlidir (BR-01). Bu yüzden her rol ikiye ayrılır.

| Kişi | Kim |
|---|---|
| `SAHIP` | Turnuvayı açan organizatör |
| `BASKA_ORGANIZATOR` | Başka bir organizatör |
| `BAS_HAKEM` | Turnuvaya atanmış baş hakem |
| `BASKA_BAS_HAKEM` | Atanmamış baş hakem |
| `MASA_HAKEMI` | Turnuvaya atanmış masa hakemi |
| `BASKA_MASA_HAKEMI` | Atanmamış masa hakemi |
| `OYUNCU` | Turnuvada onaylı oyuncu |
| `BASKA_OYUNCU` | Turnuvaya başvurmamış oyuncu |
| `GIRISSIZ` | Oturumu olmayan |

## Tablo nasıl okunur?
- "Yetkili" sütununda **olmayan** herkes 403 alır. `GIRISSIZ` ise 401 alır.
- `GIRISLI`: oturumu olan herkes. `HERKES`: oturumu olmayan da.
- Yetkili olmak işlemin başarılı olacağı anlamına gelmez. Örneğin baş hakem, sonuçsuz maç varken tur açmak isterse 409 alır.

## Tablo
| Yöntem | Yol | Ne yapar | Ne zaman | Yetkili |
|---|---|---|---|---|
| GET | `/api/durum` | Servis durumu ve sürüm | Her zaman | HERKES |
| POST | `/api/kayit` | Kayıt | Her zaman | HERKES |
| POST | `/api/giris` | Giriş | Her zaman | HERKES |
| GET | `/api/ben` | Kendi bilgileri | Her zaman | GIRISLI |
| PUT | `/api/ben` | Kendi adını ve Elo'sunu değiştirme | Her zaman | GIRISLI |
| GET | `/api/ben/turnuvalar` | Kendi turnuvaları | Her zaman | GIRISLI |
| PUT | `/api/ben/sifre` | Kendi şifresini değiştirme | Her zaman | GIRISLI |
| POST | `/api/cikis` | Çıkış | Her zaman | GIRISLI |
| GET | `/api/hakemler` | Atanabilecek hakemler | Her zaman | SAHIP, BASKA_ORGANIZATOR |
| GET | `/api/oyuncular/{id}/istatistik` | Oyuncunun genel istatistiği | Her zaman | GIRISLI |
| GET | `/api/turnuvalar` | Turnuva listesi | Her zaman | GIRISLI |
| POST | `/api/turnuvalar` | Turnuva açma | Her zaman | SAHIP, BASKA_ORGANIZATOR |
| GET | `/api/turnuvalar/{id}` | Turnuva detayı | Her zaman | GIRISLI |
| PUT | `/api/turnuvalar/{id}` | Ayar değiştirme | Her zaman | SAHIP |
| DELETE | `/api/turnuvalar/{id}` | Taslak turnuvayı silme | Her zaman | SAHIP |
| GET | `/api/turnuvalar/{id}/hakemler` | Atanmış hakemler | Her zaman | GIRISLI |
| POST | `/api/turnuvalar/{id}/hakemler` | Hakem atama | Her zaman | SAHIP |
| PUT | `/api/turnuvalar/{id}/hakemler/{hakemId}` | Hakem değiştirme | Her zaman | SAHIP |
| DELETE | `/api/turnuvalar/{id}/hakemler/{hakemId}` | Hakem çıkarma | Her zaman | SAHIP |
| POST | `/api/turnuvalar/{id}/kayitlar` | Başvuru | Her zaman | OYUNCU, BASKA_OYUNCU |
| GET | `/api/turnuvalar/{id}/kayitlar` | Başvuru listesi | Her zaman | SAHIP |
| GET | `/api/turnuvalar/{id}/kayitlar/ben` | Kendi başvurusu | Her zaman | OYUNCU, BASKA_OYUNCU |
| DELETE | `/api/turnuvalar/{id}/kayitlar/ben` | Kendi başvurusunu geri çekme | Her zaman | OYUNCU, BASKA_OYUNCU |
| PATCH | `/api/kayitlar/{id}` | Başvuru onaylama | Her zaman | SAHIP |
| POST | `/api/turnuvalar/{id}/turlar` | Tur başlatma | Her zaman | BAS_HAKEM |
| GET | `/api/turnuvalar/{id}/durum` | Puan durumu | İlk tur başlamadan | SAHIP, BAS_HAKEM, MASA_HAKEMI |
| GET | `/api/turnuvalar/{id}/durum` | Puan durumu | İlk tur başlayınca | SAHIP, BAS_HAKEM, MASA_HAKEMI, OYUNCU |
| GET | `/api/turnuvalar/{id}/maclar` | Maç listesi | İlk tur başlamadan | SAHIP, BAS_HAKEM, MASA_HAKEMI |
| GET | `/api/turnuvalar/{id}/maclar` | Maç listesi | İlk tur başlayınca | SAHIP, BAS_HAKEM, MASA_HAKEMI, OYUNCU |
| POST | `/api/turnuvalar/{id}/cekil` | Turnuvadan çekilme | Her zaman | OYUNCU |
| POST | `/api/turnuvalar/{id}/oyuncular/{oyuncuId}/cekil` | Gelmeyen oyuncuyu turnuvadan çekme | Her zaman | BAS_HAKEM |
| POST | `/api/turnuvalar/{id}/bitir` | Turnuvayı bitirme | Her zaman | BAS_HAKEM |
| GET | `/api/turnuvalar/{id}/rapor` | PDF veya CSV rapor | Her zaman | SAHIP |
| PUT | `/api/maclar/{id}/sonuc` | Sonuç girme | Her zaman | MASA_HAKEMI |
| POST | `/api/maclar/{id}/geri-al` | Sonucu geri alma | Her zaman | MASA_HAKEMI |
| PATCH | `/api/maclar/{id}/sonuc` | Baş hakem düzeltmesi | Her zaman | BAS_HAKEM |
| GET | `/api/maclar/{id}/gecmis` | Sonuç geçmişi | Her zaman | BAS_HAKEM, MASA_HAKEMI |
| POST | `/api/maclar/{id}/itirazlar` | İtiraz açma | Her zaman | MASA_HAKEMI |
| GET | `/api/maclar/{id}/itirazlar` | İtiraz listesi | Her zaman | BAS_HAKEM, MASA_HAKEMI |
| GET | `/api/turnuvalar/{id}/itirazlar` | Turnuvanın bütün itirazları | Her zaman | BAS_HAKEM, MASA_HAKEMI |
| GET | `/api/turnuvalar/{id}/itirazlar/ben` | Oyuncunun kendi maçlarındaki itirazlar | Her zaman | OYUNCU, BASKA_OYUNCU |
| POST | `/api/itirazlar/{id}/ilet` | Baş hakeme iletme | Her zaman | MASA_HAKEMI |
| PUT | `/api/itirazlar/{id}/karar` | İtiraza karar | İtiraz açıkken | MASA_HAKEMI |
| PUT | `/api/itirazlar/{id}/karar` | İtiraza karar | İtiraz iletilince | BAS_HAKEM |
| PUT | `/api/itirazlar/{id}/karar` | İtiraza karar | Karar verilince | BAS_HAKEM, MASA_HAKEMI |

Son satırdaki yetkililer 403 değil 409 alır: karar verilmiş itiraza yeniden karar verilemez (FR-17.3).

`/api/dev/...` yolları tabloda yoktur. Yalnız geliştiricinin bilgisayarında `local` profiliyle açılır, pakette ve canlıda 404 döner.

## Hangi hata önce gelir?
Bir istekte birden çok yanlış varsa genellikle şu sırayla ilk bulunan döner:

1. Oturum yok: **401**
2. Gövde bozuk veya alan geçersiz: **415, 400, 422**
3. Kayıt yok: **404**
4. Yetki yok: **403**
5. İş kuralına aykırı: **409** veya **422**

Örnek: Yetkisiz biri eksik gövde gönderirse 403 değil 422 alır. Bu bir açık değildir, istek yine reddedilir.

Başvuru yapma, kendi başvurusunu görme ve geri çekme, başvuru onaylama ve turnuvadan çekilme yollarında rol, kayıttan **önce** denetlenir: yanlış roldeki kişi olmayan bir kayıt için de 403 alır.

## Tablo değişirse
Yeni bir API yolu eklenince veya bir yetki değişince bu tablo da değişir. Tablonun koda uyduğunu `integration/Ai04YetkiTablosuTest` denetler (AI-04.5).
