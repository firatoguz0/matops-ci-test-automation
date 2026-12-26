# Prompt 03: Unit ve Integration Aşamaları (v1)

**Durum:** Tamam (27.12.2026).
**Ekle:** `00-ai-working-rules.md`, `08-test-plan.md`, `10-cicd-pipeline.md`
**Karşıladığı gereksinimler:** CI-02 (tamamı), CI-03 (sıra; gerçek MySQL adım 4'te), CI-08 (test raporları; ekran görüntüsü adım 6'da)

## Amaç
Bugün 25 testin hepsi tek kutuda çalışıyor. Bu adımın sonunda pipeline `Build → Unit Test → Integration Test` olur ve bir aşama kalırsa sonraki başlamaz.

## Prompt
```text
Rolün: Java ve CI/CD bilen kıdemli geliştirici. Ekli dokümanlar bağlayıcıdır.

Görev: Mevcut testleri seviyelerine ayır ve GitHub Actions'ta üç aşamada çalıştır.

0. Başlangıç
   - DURUM.md'yi oku. Çalışma dizini temiz mi bak, değilse dur ve sor.
   - docs/pdd-temel dalından ci/test-asamalari dalını aç.
   - Değişiklikten önce 25 testin geçtiğini gör.

1. Etiketler (yalnız sınıfın üstüne @Tag ve gerekiyorsa import satırı)
   - unit:        PairingTest, ReportTest
   - integration: MatOpsApiTest, DeveloperApiTest, TournamentFlowTest,
                  RestartUndoTest
   - MatOpsApiTest ve DeveloperApiTest org.junit.jupiter.api.* kullanıyor,
     onlara import ekleme.

2. .github/workflows/ci.yml
   - Üç iş: build, unit, integration.
     Görünen adları: "Build", "Unit Test", "Integration Test".
   - unit, build'e; integration, unit'e "needs" ile bağlı.
   - build: testsiz paketler (-DskipTests package), jar'ı dosya olarak yükler.
   - unit: -Dgroups=unit, integration: -Dgroups=integration.
     Integration bu adımda H2 ile çalışır.
   - Test işleri kalsa bile raporu yükler (if: always()) ve geçen/kalan
     sayısını pipeline sayfasına tablo olarak yazar. Rapor için üçüncü
     taraf action ekleme, kısa bir bash adımı yeter.
   - Aynı commit için testler iki kez başlamasın: pull request bu reponun
     kendi dalından geliyorsa push çalıştırması yeterlidir.
   - Her işe makul bir süre sınırı koy (timeout-minutes).

3. Doğrulama (bilgisayarda)
   - Yalnız unit, yalnız integration ve hepsini ayrı ayrı çalıştır.
   - Sayılar: unit 11, integration 14, toplam 25. Toplam tutmuyorsa
     etiketsiz kalan test vardır, bul.

4. Bitiş
   - Yapılanı sade Türkçeyle anlat, ci.yml'i satır satır açıkla.
   - İki commit at: test(...) etiketler için, ci(...) pipeline için.
     Mesaj tek satırdır, altına başka satır ekleme.
   - Push için onay iste. Onay gelirse Actions sonucunu kontrol et.

5. Durdurma denemesi (push onayından sonra, ayrıca onay alarak)
   - deneme/unit-hatasi dalında tek bir unit test beklentisini bilerek boz.
   - Unit Test kırmızı, Integration Test "atlandı" görünmeli.
   - Çalıştırma bağlantısını kaydet. Bu dal hiçbir yere birleştirilmez.

Yapma:
- Test gövdelerini, dosya yerlerini veya src/main altını değiştirme.
- pom.xml'e paket ekleme.
- MySQL, Docker, Selenium veya deploy ekleme; onların kendi adımları var.
- main'e birleştirme veya upstream'e push yapma.
```

## Kabul kriterleri
- [x] Unit 11, integration 14, toplam 25 test geçiyor (bilgisayarda)
- [x] `src/main` ve `pom.xml` değişmedi
- [x] Test dosyalarındaki tek fark etiket ve `import` satırları
- [x] Actions'ta üç kutu sırayla ve yeşil
- [x] Raporlar pipeline sayfasından indirilebiliyor
- [x] Bir push tek çalıştırma başlatıyor (pull request açıkken henüz denenmedi)
- [x] Unit test kalınca Integration Test başlamıyor (CI-02.1)

## Uygulama kaydı
| Tarih | Sürüm | Araç/model | Sonuç | Commit |
|---|---|---|---|---|
| 27.12.2026 | v1 | Claude Code / Opus 5.6 | Bilgisayarda unit 11, integration 14, toplam 25 geçti. [Actions'ta](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52015046218) üç aşama yeşil: 24, 22 ve 26 sn | `3827e31`, `0974dd8` |
| 27.12.2026 | v1 | Claude Code / Opus 5.6 | [Durdurma denemesi](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52016352163): `PairingTest` 3 yerine 4 masa bekledi. Unit Test kaldı, Integration Test atlandı, unit raporu yine yüklendi | `0f6a2cb` (`deneme/unit-hatasi`, birleştirilmez) |

Prompt'a ek iki küçük karar:
- Sonuç tablosunu iki aşama da kullandığı için sayım `scripts/test-ozeti.sh` dosyasına kondu.
- `-DfailIfNoTests=true` eklendi: etiket yanlış yazılır ve hiç test çalışmazsa aşama yeşil görünmez, kalır (denendi).
