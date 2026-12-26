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
│   │   └── TurnuvaSayfasi
│   ├── Fr02GirisTest
│   └── TurnuvaAkisiTest     ← E2E-01
├── destek/                  ← ortak yardımcılar
│   ├── TestVerisi           ← hazır kullanıcı ve turnuva
│   └── ApiIstemcisi         ← istek gönderme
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
class Fr01KayitTest {

    @Test
    @DisplayName("FR-01.2: Aynı e-postayla ikinci kayıt reddedilir")
    void ayniEpostaReddedilir() {
        // Hazırlık: bu e-postayla kayıtlı biri var
        String eposta = TestVerisi.yeniEposta();
        api.kayitOl(eposta, OYUNCU);

        // İşlem: aynı e-posta büyük harfle gönderilir
        var yanit = api.kayitOl(eposta.toUpperCase(Locale.ROOT), OYUNCU);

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
| E2E (önce uygulama açılır) | `.\mvnw.cmd test "-Dgroups=e2e"` |
| Uygulamayı yerelde açma | `.\mvnw.cmd spring-boot:test-run` |

Son komut uygulamayı bellekteki H2 veritabanıyla açar, Docker veya MySQL istemez (26.12.2026'da denendi). Uygulama kapanınca veriler silinir. Etiketli komutlar etiketler eklendikten sonra (adım 3) çalışır.

## Test verisi
- Her test kendi kullanıcılarını ve turnuvasını oluşturur, başka testin verisine güvenmez.
- E-postalar `@example.test` ile biter ve her çalıştırmada farklıdır. Gerçek kişi bilgisi kullanılmaz.
- Şifreler çalışırken üretilir, dosyaya yazılmaz.

**Hazır turnuva** (`TestVerisi`): 1 organizatör, 1 baş hakem, 1 masa hakemi, 1800'den başlayıp 100'er azalan Elo'lu 4 oyuncu, 2 turlu Hollanda sistemi.

## Mevcut testlerin karşılığı
MatOps'tan gelen 25 test `02`'deki koşullarla tek tek karşılaştırıldı (27.12.2026). Backend'de denenmesi gereken 56 koşulun 35'i tam denenmiş, 21'inin testi eksik veya yarım. Koşul koşul liste ve hangi testin neyi denediği [07](07-traceability.md)'dedir, burada tekrar edilmez.

## E2E testleri
| Test | Koşullar |
|---|---|
| `Fr01KayitTest` | FR-01.1, FR-01.3 |
| `Fr02GirisTest` | FR-02.1, FR-02.2 |
| `Fr03RolMenusuTest` | FR-03.1 |
| `Fr05TurnuvaListesiTest` | FR-05.1 |
| `Fr12GeriAlmaTest` | FR-12.1 |
| `Fr15CanliPuanTest` | FR-15.1 |
| `TurnuvaAkisiTest` | E2E-01 ile birlikte FR-04.1, FR-07.1, FR-08.1, FR-09.1, FR-10.1, FR-11.1, FR-16.1 |

`TurnuvaAkisiTest` sunumun ana testidir. Dört rol sırayla giriş yapar ve turnuvayı baştan sona oynar. Hazırlığını da arayüzden yapar. Diğer E2E testleri hazırlığı API ile yapar, böylece hızlı kalır.

FR-05.1 boş bir listeye ihtiyaç duyar. Başka testler turnuva açtığı için bu testte liste yanıtı boş veritabanıyla açılan ayrı bir uygulamadan gelir veya koşul arayüz bileşen testine taşınır. Karar adım 7'de verilir.

## Test kalırsa ne yaparız?
1. Raporda hangi koşulun kaldığına bakılır.
2. Hata kodda mı, testte mi, gereksinimde mi bulunur.
3. Hata düzeltilir. Test gevşetilmez veya atlanmaz.
4. Hata daha önce hiçbir testin yakalamadığı bir durumsa kalıcı test eklenir.
