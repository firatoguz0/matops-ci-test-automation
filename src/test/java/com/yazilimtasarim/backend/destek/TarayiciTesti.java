package com.yazilimtasarim.backend.destek;

import com.yazilimtasarim.backend.app.models.auth.Role;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/** Her testte ekransız ve boş profilli yeni bir Chrome açar. Uygulamayı kendisi açmaz, çalışan uygulamaya bağlanır. */
public abstract class TarayiciTesti {
    private static final Path GORUNTULER = Path.of("target", "e2e-goruntuleri");

    public record Kullanici(String ad, String eposta, String sifre) {}

    protected final String adres = System.getProperty("matops.adres", "http://localhost:5173");
    protected final ApiIstemcisi api = new ApiIstemcisi(adres);
    protected WebDriver tarayici;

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
        tarayici = new ChromeDriver(new ChromeOptions().addArguments("--headless=new", "--window-size=1280,900"));
    }

    /** Hazırlık adımı: API ile kayıt olmuş bir oyuncu. */
    protected Kullanici kayitliOyuncu(String ad) {
        Map<String, Object> kayit = TestVerisi.kayit(ad, Role.OYUNCU, 1500);
        api.basarili("POST", "/kayit", null, kayit);
        return new Kullanici(ad, kayit.get("email").toString(), kayit.get("sifre").toString());
    }

    private void goruntuKaydet(ExtensionContext test) throws IOException {
        Files.createDirectories(GORUNTULER);
        String ad = test.getRequiredTestClass().getSimpleName() + "-" + test.getRequiredTestMethod().getName() + ".png";
        Files.write(GORUNTULER.resolve(ad), ((TakesScreenshot) tarayici).getScreenshotAs(OutputType.BYTES));
    }
}
