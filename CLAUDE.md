# MatOps CI/CD ve Test Otomasyonu

MatOps satranç turnuvası uygulaması üzerinde uçtan uca CI/CD ve test otomasyonu projesi. Java 17 kaynak düzeyi, Spring Boot 3.4, MySQL; arayüz React + TypeScript. PDD yaklaşımı. Kullanıcıyla Türkçe konuş.

**Asıl konu ve sunulacak kısım testler ve pipeline'dır.** Uygulama, test edilecek üründür.

## Teknik sabitler
- Pipeline: `Commit → Build → Unit → Integration → E2E → AI Agent → Deploy`. Kalan aşama sonrakileri durdurur.
- Backend düzeni: `src/main/java/com/yazilimtasarim/backend/{routes,app/{http,services,repositories,models,events,observers,security,exceptions}}`.
- Onaysız yeni paket ekleme.
- Doğrulama: her kod adımından sonra `.\mvnw.cmd clean test` çalıştır (`JAVA_HOME` = JDK 21).

## Mimari ve desenler korunur
Tasarım desenleri (`docs/tasarim-desenleri.md`) ve katman düzeni projenin parçasıdır: Strategy, State, Command, Observer, Singleton, Factory Method, Builder, Facade, Repository, DTO.
- Şunları yapmadan önce **nedenini anlat ve onay al:** mevcut sınıfı taşımak, silmek, yeniden adlandırmak veya bölmek; metot imzasını, API yanıtını, `schema.sql`'i ya da mevcut bir testi değiştirmek.
- Yeni kod mevcut desene uyar. Örneğin yeni rapor biçimi yeni bir `ReportCreator` alt sınıfı olur, `if` zinciri olmaz.

## Kullanıcıyla çalışma tarzı
- İşe başlamadan **ne yapacağını ve nedenini** sade Türkçeyle anlat, onay bekle.
- Bir seferde tek adım. İstenmeden sonraki adıma geçme.
- Adım bitince nasıl deneneceğini madde madde söyle ve önemli kısmı açıkla (sunumda sorulacak).
- Kullanıcının önerisinden daha iyi bir yol varsa gerekçesiyle söyle, kararı kullanıcı verir.
- Alt ajan kullanma. Tek istisna, teslimden önce kullanıcı onayıyla yapılacak bağımsız inceleme.

## Commit
- Biçim: `tür(kapsam): Türkçe açıklama`. Türler: `feat`, `fix`, `test`, `docs`, `ci`, `build`, `refactor`.
- Bir commit tek konu içerir. Testler geçmeden kod commit edilmez.
- Push ve `main`'e birleştirme için onay al. `upstream` (asıl MatOps) reposuna hiçbir zaman push yapma.

## Her oturumda
1. Önce `DURUM.md` ve `docs/00-ai-working-rules.md` dosyalarını oku.
2. Yalnız yapılacak adımın prompt dosyasını (`docs/prompts/`) ve onun "Ekle:" satırındaki dokümanları oku.
3. Adım bitince `DURUM.md`'yi ve prompt dosyasının "Uygulama kaydı" bölümünü güncelle.
4. Gereksinim değişirse önce doküman, sonra test, sonra kod değişir.
