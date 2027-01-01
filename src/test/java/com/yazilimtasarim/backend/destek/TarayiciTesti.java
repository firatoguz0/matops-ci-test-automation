package com.yazilimtasarim.backend.destek;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.destek.ApiIstemcisi.Hesap;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Her testte boş profilli yeni bir Chrome açar. Uygulamayı kendisi açmaz, çalışan uygulamaya bağlanır.
 * Chrome ekransızdır. Testi izlemek için: -Dmatops.tarayici=gorunur
 */
public abstract class TarayiciTesti {
    private static final Path GORUNTULER = Path.of("target", "e2e-goruntuleri");
    private static final Path INDIRILENLER = Path.of("target", "e2e-indirilenler").toAbsolutePath();

    public record Kullanici(String ad, String eposta, String sifre) {}

    protected final String adres = System.getProperty("matops.adres", "http://localhost:5173");
    protected final ApiIstemcisi api = new ApiIstemcisi(adres);
    protected WebDriver tarayici;
    private final Path indirmeKlasoru = INDIRILENLER.resolve(UUID.randomUUID().toString());

    /** Testten sonra çalışır. Test kaldıysa tarayıcı kapanmadan önce ekranın görüntüsünü alır. */
    @RegisterExtension
    final AfterEachCallback bitince = test -> {
        if (tarayici == null) return;
        try {
            if (test.getExecutionException().isPresent()) goruntuKaydet(test);
        } finally {
            tarayici.quit();
        }
    };

    @BeforeEach
    void tarayiciyiAc() {
        // Profil verilmediği için Chrome geçici bir profil kullanır: testler birbirinin oturumunu görmez.
        var ayarlar = new ChromeOptions().addArguments("--window-size=1280,900")
                .setExperimentalOption("prefs", Map.of("download.default_directory", indirmeKlasoru.toString()));
        if (!"gorunur".equals(System.getProperty("matops.tarayici"))) ayarlar.addArguments("--headless=new");
        tarayici = new ChromeDriver(ayarlar);
    }

    /** Hazırlık adımı: API ile kayıt olmuş bir oyuncu. */
    protected Kullanici kayitliOyuncu(String ad) { return kayitliOyuncu(ad, 1500); }

    protected Kullanici kayitliOyuncu(String ad, int elo) { return kaydet(TestVerisi.kayit(ad, Role.OYUNCU, elo)); }

    /** Hazırlık adımı: API ile kayıt olmuş, oyuncu dışında bir rol. */
    protected Kullanici kayitli(String ad, Role rol) { return kaydet(TestVerisi.kayit(ad, rol, null)); }

    /** Hazırlık adımı: API ile açılmış, 3 turlu taslak turnuva. */
    protected void turnuvaAc(Kullanici organizator, String ad) {
        api.basarili("POST", "/turnuvalar", hesap(organizator),
                Map.of("ad", ad, "tempo", "15+10", "eslestirmeTuru", "HOLLANDA", "turSayisi", 3));
    }

    /** Ekrandan giriş yapacak kişinin API hesabı. HazirTurnuva kurulumuna verilir. */
    protected Hesap hesap(Kullanici kisi) {
        var giris = api.girisYap(kisi.eposta(), kisi.sifre()).govde();
        return new Hesap(giris.path("kullanici").path("id").asLong(), giris.path("token").asText());
    }

    /** Tarayıcının bu testte indirdiği dosya. İnmesi bitene kadar beklenir, Chrome asıl adı en son verir. */
    protected Path indirilen(String dosyaAdi) {
        var dosya = indirmeKlasoru.resolve(dosyaAdi);
        new WebDriverWait(tarayici, Duration.ofSeconds(10)).withMessage("İnmedi: " + dosyaAdi)
                .until(t -> dosya.toFile().length() > 0);
        return dosya;
    }

    /** Listelerde başka testlerin turnuvaları ve hakemleri de vardır. Test kendininkini bu adla bulur. */
    protected static String benzersiz(String ad) { return ad + " " + UUID.randomUUID().toString().substring(0, 8); }

    private Kullanici kaydet(Map<String, Object> kayit) {
        api.basarili("POST", "/kayit", null, kayit);
        return new Kullanici(kayit.get("ad").toString(), kayit.get("email").toString(), kayit.get("sifre").toString());
    }

    private void goruntuKaydet(ExtensionContext test) throws IOException {
        Files.createDirectories(GORUNTULER);
        String ad = test.getRequiredTestClass().getSimpleName() + "-" + test.getRequiredTestMethod().getName() + ".png";
        Files.write(GORUNTULER.resolve(ad), ((TakesScreenshot) tarayici).getScreenshotAs(OutputType.BYTES));
    }
}
