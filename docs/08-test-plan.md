# 08: Test Planı

> Durum: **TASLAK**, onay bekliyor.

## Dört seviye, dört soru
| Seviye | Soru | Ne açılır? | Hız |
|---|---|---|---|
| **Unit** | Tek bir kural doğru mu? | Hiçbir şey, yalnız Java sınıfı | Milisaniyeler |
| **Integration** | API, servis ve veritabanı birlikte doğru mu? | Spring ve veritabanı | Saniyeler |
| **E2E** | Kullanıcı işini tarayıcıda bitirebiliyor mu? | Uygulama ve Chrome | En yavaş |
| **AI Agent** | Düşünmediğimiz bir durum var mı? | Uygulama ve yapay zekâ | Değişken |

Bir kural **onu yakalayabilen en hızlı seviyede** ayrıntılı test edilir. Üst seviyelerde aynı kuralın bütün ihtimalleri yeniden denenmez. Örneğin Elo sınırının bütün değerleri unit testte, "başvuru veritabanına kaydoluyor mu" integration testte, "oyuncu düğmeye basıp başvurabiliyor mu" E2E testte denenir.

## Klasör düzeni
```
src/test/java/com/yazilimtasarim/backend/
├── unit/                    ← bizim yazdıklarımız
│   ├── Fr04TurnuvaKurallariTest
│   ├── Fr07EloSiniriTest
│   └── Fr14PuanHesabiTest
├── integration/
│   ├── Fr01KayitTest
│   ├── Fr02OturumTest
│   └── Fr06HakemListesiTest
├── e2e/
│   ├── sayfalar/            ← her ekran için bir sınıf
│   │   ├── GirisSayfasi
│   │   ├── KayitSayfasi
│   │   ├── TurnuvalarSayfasi
│   │   ├── TurnuvaFormuSayfasi
│   │   └── TurnuvaSayfasi
│   ├── Fr01KayitTest
│   ├── Fr02GirisTest
│   └── TurnuvaAkisiTest     ← E2E-01
├── agent/                   ← AI Test Agent (`11`)
│   ├── kontrol/             ← karar kontrolleri (Strategy)
│   ├── Agent                ← senaryoları dener
│   └── AgentTest            ← pipeline'ın çalıştırdığı test
├── destek/                  ← ortak yardımcılar
│   ├── TestVerisi           ← kullanıcı bilgileri, unit testler için hazır nesneler
│   ├── ApiIstemcisi         ← istek gönderme
│   ├── HazirTurnuva         ← hakemleri ve oyuncuları hazır turnuva (Builder)
│   ├── CanliIzleyici        ← WebSocket ile canlı izleyen
│   ├── EntegrasyonTesti     ← integration sınıflarının ortak Spring ayarı
│   └── TarayiciTesti       ← e2e sınıfları için Chrome ve ekran görüntüsü
│
└── MatOps'tan gelen 6 test dosyası (yerinde kalır)
```

- **Klasör seviyeyi, dosya adı gereksinimi söyler.** `integration/Fr01KayitTest` = "FR-01'in integration testi".
- Aynı özelliğin testleri üç klasörde aynı `Fr..` numarasıyla durur.
- MatOps'tan gelen testlerin yeri ve içeriği değişmez. Seviyeye göre çalışabilmeleri için yalnız etiket satırı eklenir.

## Bir test nasıl yazılır?
```java
@Tag("integration")
@Tag("FR-01")
@DisplayName("FR-01 Kayıt")
class Fr01KayitTest extends EntegrasyonTesti {

    @Test
    @DisplayName("FR-01.2: Aynı e-postayla, büyük harfle bile, ikinci kayıt reddedilir")
    void ayniEpostaReddedilir() {
        // Hazırlık: bu e-postayla kayıtlı biri var
        var ilk = TestVerisi.kayit("Ada", Role.OYUNCU, 1500);
        api.basarili("POST", "/kayit", null, ilk);
        var ikinci = TestVerisi.kayit("Bora", Role.OYUNCU, 1600);
        ikinci.put("email", ilk.get("email").toString().toUpperCase(Locale.ROOT));

        // İşlem
        var yanit = api.gonder("POST", "/kayit", null, ikinci);

        // Kontrol
        assertThat(yanit.kod()).isEqualTo(409);
        assertThat(yanit.mesaj()).isEqualTo("Bu e-posta zaten kayıtlı.");
    }
}
```

Örnek kısaltılmıştır, `import` ve Spring ayarları gösterilmez.

| Kural | Neden |
|---|---|
| Her test **Hazırlık, İşlem, Kontrol** bölümlerinden oluşur | Her testi aynı şekilde okur ve anlatırsın |
| Bir test tek kabul koşulunu dener | Kalınca neyin bozulduğu adından anlaşılır |
| Görünen ad Türkçedir ve koşul numarasıyla başlar | Rapor, gereksinim listesi gibi okunur |
| Tekrar eden hazırlık `destek/` içindedir | Testte yalnız anlatılmak istenen kalır |
| Selenium ayrıntısı `sayfalar/` içindedir | Test "giriş yap" der, hangi kutunun doldurulduğunu sayfa sınıfı bilir |

Bir test 25 satırı geçiyorsa bölünür veya hazırlığı `destek/` içine taşınır. `TurnuvaAkisiTest` bunun dışındadır.

## Çalıştırma
| Ne | Komut |
|---|---|
| Unit | `.\mvnw.cmd test "-Dgroups=unit"` |
| Integration | `.\mvnw.cmd test "-Dgroups=integration"` |
| Tek özellik | `.\mvnw.cmd test "-Dgroups=FR-01"` |
| E2E (önce uygulama ve arayüz açılır) | `.\mvnw.cmd test -Pe2e` |
| AI Agent (önce uygulama açılır) | `.\mvnw.cmd test -Pagent`, rapor `target/agent/rapor.md` |
| Uygulamayı yerelde açma | `.\mvnw.cmd spring-boot:test-run` |

Son komut uygulamayı bellekteki H2 veritabanıyla açar, Docker veya MySQL istemez (26.12.2026'da denendi). Uygulama kapanınca veriler silinir. Etiketli komutlar etiketler eklendikten sonra (adım 3) çalışır.

## Test verisi
- Her test kendi kullanıcılarını ve turnuvasını oluşturur, başka testin verisine güvenmez.
- E-postalar `@example.test` ile biter ve her çalıştırmada farklıdır. Gerçek kişi bilgisi kullanılmaz.
- Şifreler çalışırken üretilir, dosyaya yazılmaz.

**Hazır turnuva** (`HazirTurnuva`): 1 organizatör, 1 baş hakem, 1 masa hakemi, 2 turlu Hollanda sistemi. Oyuncuları test kendisi yazar, çünkü sonucu belirleyen onların adı ve Elo'sudur.

## Mevcut testlerin karşılığı
MatOps'tan gelen 25 test `02`'deki koşullarla tek tek karşılaştırıldı (27.12.2026). Backend'de denenmesi gereken 56 koşulun 35'i tam denenmiş, 21'inin testi eksik veya yarım. Koşul koşul liste ve hangi testin neyi denediği [07](07-traceability.md)'dedir, burada tekrar edilmez.

## E2E testleri
| Test | Koşullar |
|---|---|
| `Fr01KayitTest` | FR-01.1, FR-01.3, FR-01.6 |
| `Fr02GirisTest` | FR-02.1, FR-02.2, FR-02.5, FR-02.6 |
| `Fr19ProfilEkraniTest` | FR-19.1, FR-19.4, FR-19.5, FR-19.6, FR-19.7 |
| `Fr03RolMenusuTest` | FR-03.1 |
| `Fr04TurnuvaDuzenlemeTest` | FR-04.6 |
| `Fr04TurSayisiUyarisiTest` | FR-04.7 |
| `Fr04TurnuvaSilmeTest` | FR-04.11 |
| `Fr05TurnuvaListesiTest` | FR-05.1, FR-05.3, FR-05.5 |
| `Fr05TurnuvaAramaTest` | FR-05.4 |
| `Fr06HakemDegistirmeTest` | FR-06.5, FR-06.6 |
| `Fr06HakemAdlariTest` | FR-06.11 |
| `Fr06HakemMusaitlikTest` | FR-06.12, FR-06.14 |
| `Fr12GeriAlmaTest` | FR-12.1 |
| `Fr14PuanDurumuTest` | FR-14.4, FR-14.5 |
| `Fr13DuzeltmeEkraniTest` | FR-13.4 |
| `Fr14GecmisTurTest` | FR-10.9, FR-14.7 |
| `Fr20OyuncuSayfasiTest` | FR-20.1 – FR-20.5, FR-20.8 |
| `Fr21CekilmeEkraniTest` | FR-21.1, FR-21.3, FR-21.6, FR-21.7 |
| `Fr17ItirazEkraniTest` | FR-16.2, FR-17.5, FR-17.7 |
| `Fr15CanliPuanTest` | FR-15.1, FR-15.4 |
| `Fr16BitirmeTest` | FR-16.4 |
| `Fr16EsitlikNotuTest` | FR-16.5 |
| `Fr18RaporIndirmeTest` | FR-18.4 |
| `TurnuvaAkisiTest` | E2E-01 ile birlikte FR-04.1, FR-07.1, FR-08.1, FR-09.1, FR-10.1, FR-11.1, FR-16.1 |

`TurnuvaAkisiTest` sunumun ana testidir. Dört rol sırayla giriş yapar ve turnuvayı baştan sona oynar. Yalnız hesapları API ile açar, turnuvayla ilgili her iş ekrandan yapılır. Diğer E2E testleri bütün hazırlığı API ile yapar, böylece hızlı kalır.

FR-05.1 boş bir listeye ihtiyaç duyar. Başka testler turnuva açtığı için bu test, tarayıcıda yalnız liste yanıtını boş liste ile değiştirir (karar K-2, prompt 07). Sunucunun boş liste döndürmesi burada denenmez.

## Test kalırsa ne yaparız?
1. Raporda hangi koşulun kaldığına bakılır.
2. Hata kodda mı, testte mi, gereksinimde mi bulunur.
3. Hata düzeltilir. Test gevşetilmez veya atlanmaz.
4. Hata daha önce hiçbir testin yakalamadığı bir durumsa kalıcı test eklenir.
