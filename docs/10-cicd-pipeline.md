# 10: CI/CD Pipeline

> Durum: **TASLAK**, onay bekliyor.

Araç: **GitHub Actions**. Dosya: `.github/workflows/ci.yml`.

## Akış
```
git push
   │
   ▼
┌────────┐   ┌───────────┐   ┌──────────────────┐   ┌──────────┐   ┌───────────────┐   ┌────────┐
│ Build  │──▶│ Unit Test │──▶│ Integration Test │──▶│ E2E Test │──▶│ AI Agent Test │──▶│ Deploy │
└────────┘   └───────────┘   └──────────────────┘   └──────────┘   └───────────────┘   └────────┘
                   │                  │                   │                │
                   └──────── biri kalırsa: DUR, raporla, deploy etme ──────┘
```

Her kutu GitHub Actions'ta ayrı bir iştir (`job`). Bir iş `needs` ile öncekine bağlıdır: önceki geçmezse sonraki başlamaz ve "atlandı" görünür.

## Aşamalar
| Aşama | Ne yapar | Ne zaman kalır | Raporu |
|---|---|---|---|
| **Build** | Arayüzü ve Java kodunu derler, tek paket yapar | Kod derlenmez | Derleme çıktısı |
| **Unit** | `unit` etiketli testler | Bir test kalırsa | JUnit raporu |
| **Integration** | `integration` etiketli testler, gerçek MySQL ile | Bir test kalırsa | JUnit raporu |
| **E2E** | Docker paketini MySQL ve 512 MB bellekle açar, sürümünü ve canlı yayın bağlantısını denetler, `e2e` testlerini ekransız Chrome'da çalıştırır | Paket açılmaz veya bir test kalırsa | JUnit raporu ve hata anının ekran görüntüsü |
| **AI Agent** | Aynı paketi aynı ayarlarla açar, agent'ı çalıştırır (`11`) | Paket açılmaz veya kesin hata bulunursa (AI-04) | Türkçe agent raporu sayfada, indirilen dosyada ayrıca modelin cevapları ve uygulama logu |
| **Deploy** | Aynı paketi yayına alır, siteyi kontrol eder | Site açılmaz veya sürüm eskiyse | Yayın adresi ve sürüm |

**Paket bir kez üretilir.** E2E'de denenen, agent'ın denediği ve yayına çıkan aynı pakettir. Her aşamada yeniden derlense test edilenle yayınlanan farklı olabilirdi.

## Ne zaman çalışır?
| Olay | Build ve testler | Deploy |
|---|---|---|
| Herhangi bir dala push | Evet | Hayır |
| Pull request | Evet | Hayır |
| `main` dalına push veya birleştirme | Evet | Evet, hepsi geçerse |

Pull request bu reponun kendi dalından geliyorsa testler yalnız push ile çalışır, aynı commit iki kez denenmez.

## Veritabanı
| Yer | Veritabanı |
|---|---|
| Unit | Yok |
| Integration, kendi bilgisayarında | H2 (bellekte) |
| Integration, pipeline'da | MySQL 8.4 |
| E2E ve AI Agent, pipeline'da | MySQL 8.4 |
| Canlı | MySQL 8.4 |

**Risk:** Mevcut testler bugüne kadar yalnız H2 ile çalıştı. MySQL'de ilk denemede farklılık çıkabilir. Çıkarsa bu, canlıda karşılaşacağımız bir hatayı erken bulduk demektir.

`RestartUndoTest` kendi H2 veritabanını kurar. İçeriği değişmeyeceği için pipeline'da da H2 ile çalışır.

## Sürüm doğrulaması
Deploy'dan sonra yalnız "site açılıyor mu" diye bakmak yetmez, eski sürüm de yanıt verebilir. Bunun için `/api/durum` yanıtına commit numarası eklenir:

```json
{"durum": "AKTIF", "proje": "MatOps", "surum": "33abb7a"}
```

Pipeline yanıt gelene kadar belirli bir süre dener. Numara yeni commit'le aynı değilse deploy başarısız sayılır. Bu, mevcut bir API yanıtına alan eklediği için uygulanmadan önce kullanıcıdan onay alınır.

## Raporlar
- Her aşamanın sonunda kaç testin geçtiği pipeline sayfasında tablo olarak görünür.
- Raporlar indirilebilir dosya olarak eklenir. Aşama kalsa da rapor yüklenir.
- Loglara ve raporlara şifre, token veya anahtar yazılmaz.

## Gizli bilgiler
GitHub'da **Settings → Secrets and variables → Actions** bölümünde tutulur. Değerleri kullanıcı kendisi girer.

| İçerik | Kullanan aşama |
|---|---|
| Gemini anahtarı (`GEMINI_API_KEY`). Yoksa yalnız onaylı senaryolar denenir | AI Agent |
| Railway proje anahtarı (`RAILWAY_TOKEN`) | Deploy |

Gizli olmayan iki ayar **Variables** sekmesindedir: `RAILWAY_SERVICE` (servis adı) ve `SITE_ADRESI`.

Canlı veritabanının bağlantı bilgisi pipeline'da değil, Railway'in kendi ayarlarında durur.

## Durdurma denemeleri
"Pipeline gerçekten duruyor mu?" sorusunun kanıtı. Her deneme ayrı bir dalda ve pull request'te yapılır, `main` bozulmaz. Çalıştırma bağlantıları `07`'ye yazılır.

| Deneme | Bilerek bozulan | Beklenen |
|---|---|---|
| D-1 | Beraberlik 0,5 yerine 1 puan verir | Unit kalır, sonrası atlanır |
| D-2 | Turnuva sahibi olmayan biri onaylayabilir | Integration kalır, sonrası atlanır |
| D-3 | Giriş düğmesi çalışmaz | E2E kalır, ekran görüntüsü eklenir, sonrası atlanır |
| D-4 | Mevcut testlerin bakmadığı bir istekte 500 döner | AI Agent kalır, deploy atlanır |

D-1 sunumda canlı gösterilir: hata ilk aşamada yakalandığı için sonuç en hızlı bunda görünür.

## Kurulum sırası
| Adım | Pipeline'a eklenen |
|---|---|
| 3 | Build, Unit, Integration (H2) |
| 4 | Integration'da MySQL |
| 5 | Docker paketi ve Deploy |
| 6 | E2E |
| 8 | AI Agent |
| 10 | Testi olmayan P1 gereksinimi denetimi (CI-09), durdurma denemeleri |

## Yayın platformu
**Railway**, uygulama ve MySQL birlikte (karar 27.12.2026). Ücretsiz plan kullanılır.

Nedeni: canlıda da testlerdeki gibi gerçek MySQL çalışır, WebSocket ve pipeline'dan deploy desteklenir. Aiven ücretsiz MySQL'i 21.12.2026'da kapattı. TiDB Cloud MySQL değil, uyumlu bir üründür ve `CHECK` kuralları varsayılan olarak kapalıdır.

## Bekleyen kararlar
| Karar | Ne zaman |
|---|---|
| Yok. Yapay zekâ servisi seçildi: Gemini ücretsiz plan (`11`) | |
