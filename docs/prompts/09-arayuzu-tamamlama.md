# Prompt 09: Arayüzü Tamamlama (taslak)

**Durum:** Taslak. Profil planı onaylandı (30.12.2026), diğer bölümler adımın başında yazılır.
**Ekle:** `00-ai-working-rules.md`, `02-functional-requirements.md`, `08-test-plan.md`, prompt 06'nın "Tasarım kuralları" bölümü

## Bölümler
| Sıra | İş | Not |
|---|---|---|
| 1 | İtiraz, rapor, canlı puan (FR-15.1), baş hakem düzeltmesi | API hazır, ayrıntı adımın başında yazılır |
| 2 | Profil sayfası | Aşağıda |
| 3 | Karanlık mod | En sona bırakılır, süre yetmezse yapılmaz |

## Profil sayfası
**Neden:** Kullanıcı kendi bilgilerini ve turnuvalarını tek yerde göremiyor, yanlış yazdığı adı veya eskiyen Elo'yu düzeltemiyor. Üst çubuktaki ada basınca açılır.

| Bölüm | Kural |
|---|---|
| Turnuvalarım | Açtığı, hakem olduğu veya başvurduğu turnuvalar |
| Ad | Başlamış turnuvada eski ad kalır, çünkü oyuncu listesi ilk turda kaydedilir |
| Şifre | Eski şifre sorulur. Değişince diğer cihazlardaki oturumlar kapanır, bu oturum açık kalır |
| Elo | Yalnız oyuncuda görünür. Başlamış turnuvada eski Elo kalır, yeni başvurularda yeni Elo geçerlidir |
| Hesap silme | Sayfanın en altındadır. Şifre sorulur, geri alınamayacağı yazılır |

Koşullar adımın başında numaralanıp `02`'ye eklenir:
- Oyuncu, taslak bir turnuvaya başvurmuşken Elo'sunu o turnuvanın aralığı dışına çıkarırsa 409 alır, eski Elo kalır. Yoksa düşük Elo'yla girip sonra yükseltebilirdi (FR-04.5'in oyuncu tarafı).
- Oyuncu olmayan biri Elo gönderirse 422.
- Eski şifre yanlışsa 422. 401 dönmez, çünkü arayüz 401'de oturumu kapatır.
- Yeni şifre kayıttaki kurala uyar (en az 8 karakter).

### Hesap silme (öneri, adımın başında onaylanır)
Maç, sonuç geçmişi ve itiraz kayıtları hesaba bağlıdır. Hepsi silinirse rakiplerin puanı da bozulur, bu yüzden duruma göre davranılır:

| Durum | Ne olur |
|---|---|
| Süren bir turnuvada sahip, hakem veya oyuncu | 409, hangi turnuva olduğu yazar. Hakemse önce organizatör onu değiştirir |
| Yalnız taslak turnuvaya bağlı | Başvurusu ve hakemliği kalkar, kendi açtığı taslaklar da silinir. Silinecekler önceden yazar. Hesap tamamen silinir |
| Bitmiş turnuvada yer almış | Maçlar ve puanlar kalır. Ad "Silinmiş hesap" olur, e-posta ve şifre silinir, bir daha giriş yapılamaz |
| Hiç turnuvası yok | Hesap tamamen silinir |

Hepsinde açık oturumlar kapanır ve aynı e-postayla yeniden kayıt olunabilir.

`schema.sql` ve mevcut API yanıtları değişmez, yalnız yeni adresler eklenir.

**Bilinen sınırlama:** Gerçekte Elo'yu federasyon belirler. Burada oyuncu kayıtta olduğu gibi kendisi yazar.

## Karanlık mod
Açık, koyu veya cihazın ayarı. Seçim tarayıcıda saklanır, veritabanına yazılmaz. Renkler yalnız `renkler.css`'te değişir, yazı kontrastı iki modda da en az 4,5 olur.

## Uygulama kaydı
| Tarih | Sürüm | Araç/model | Sonuç | Commit |
|---|---|---|---|---|
