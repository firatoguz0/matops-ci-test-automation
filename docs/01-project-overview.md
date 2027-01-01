# 01: Proje Özeti

> Durum: **TASLAK**, onay bekliyor.

## Amaç
Bir web uygulamasının koddan canlıya kadar geçtiği bütün aşamaları otomatikleştirmek ve her aşamada farklı seviyede test uygulamak. **Asıl ürün, test ve CI/CD altyapısıdır.** Test edilen uygulama MatOps'tur.

## Test edilen uygulama: MatOps
Satranç turnuvalarını kayıttan sonuç raporuna kadar yöneten bir Spring Boot uygulaması. API'si hazırdır, kullanıcı arayüzü yoktur. Kaynak: [ugurhss/MatOps](https://github.com/ugurhss/MatOps).

| Rol | Kod | Ne yapar |
|---|---|---|
| Organizatör | `ORGANIZATOR` | Turnuva açar, hakem atar, başvuru onaylar, rapor alır |
| Baş hakem | `BAS_HAKEM` | Tur başlatır, sonuç düzeltir, iletilen itirazı karara bağlar, turnuvayı bitirir |
| Masa hakemi | `MASA_HAKEMI` | Sonuç girer ve geri alır, itiraz kaydeder, çözer veya iletir |
| Oyuncu | `OYUNCU` | Turnuvaya başvurur, puan durumunu izler |

## Pipeline
```
Code Commit → Build → Unit Test → Integration Test → E2E Test → AI Agent Test → Deploy
```
Bir aşama başarısızsa sonraki aşamalar **başlamaz**, uygulama yayına çıkmaz ve hata raporlanır.

| Aşama | Soru | Araç | Bugünkü durum |
|---|---|---|---|
| Code Commit | Değişiklik pipeline'ı başlattı mı? | Git, GitHub Actions | Var |
| Unit Test | Tek bir kural doğru mu? | JUnit 5 | Var |
| Integration Test | API, servis ve veritabanı birlikte çalışıyor mu? | JUnit 5, Spring Boot Test, MySQL | Var, pipeline'da MySQL ile |
| E2E Test | Kullanıcı işini tarayıcıda bitirebiliyor mu? | Selenium, JUnit 5 | Var, kayıt ve giriş akışı |
| AI Agent Test | Bizim düşünmediğimiz durum var mı? | LLM ve kendi yazacağımız agent | Yok |
| Deploy | Doğru sürüm yayında ve çalışıyor mu? | Docker, Railway | Var, yalnız `main`'de |

## Kapsam
**İçinde:** pipeline'ın tüm aşamaları, eksik testler, AI test agent'ı, React + TypeScript arayüz, arayüzün ihtiyaç duyduğu az sayıda yeni API yolu.

**Dışında:** mobil uygulama, ödeme, e-posta gönderimi, satranç tahtası veya hamle takibi, MatOps'un mevcut kurallarını değiştirmek. İki istisna vardır. FR-10.7: masa hakemi olmadan başlayan turnuva kilitlendiği için tur başlatma kuralı sıkılaştırıldı. FR-06.13: aynı hakem aynı anda iki turnuvada görev alamasın diye atama kuralı sıkılaştırıldı.

## Geliştirme yöntemi: PDD
Gereksinim → prompt → test → kod sırası izlenir ([00](00-ai-working-rules.md)). Her testin bağlı olduğu gereksinim [02](02-functional-requirements.md)'dedir.

MatOps hazır bir uygulama olduğu için gereksinimler ikiye ayrılır:
- **Mevcut:** Kod vardır. Gereksinim koddan çıkarılmıştır, işimiz testini tamamlamaktır.
- **Yeni:** Kod yoktur. Önce testi, sonra kodu yazılır.

## Başarı ölçütleri
| Ölçüt | Hedef |
|---|---|
| Pipeline | Altı aşama sırayla ve otomatik çalışır |
| Durdurma | Her test aşaması için bilerek bozulan kod, sonraki aşamaları ve deploy'u durdurur |
| Kapsama | Her P1 gereksiniminin en az bir geçen testi vardır, bunu pipeline denetler |
| E2E | Dört rolün ana iş akışı tarayıcıda baştan sona geçer |
| AI Agent | Mevcut testlerde olmayan senaryolar üretir, çalıştırır ve okunur bir rapor yazar |
| Deploy | Yayındaki sürümün son commit olduğu otomatik doğrulanır |
| Tasarım desenleri | Mevcut desenler korunur. Her desen, çözdüğü sorun ve kullanıldığı sınıfla gösterilebilir |

## Sunum senaryosu
1. Çalışan site ve son yeşil pipeline gösterilir.
2. Puan hesabı bilerek bozulur ve gönderilir. Unit Test kırmızı olur, sonraki aşamalar başlamaz, site eski haliyle çalışmaya devam eder.
3. Hata düzeltilip gönderilir. Bütün aşamalar geçer ve yeni sürüm kendiliğinden yayına çıkar.
4. AI Agent raporu açılır: hangi senaryoları üretti, ne buldu.
