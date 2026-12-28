package com.yazilimtasarim.backend.e2e.sayfalar;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Aynı data-testid'yi taşıyan satırları olan ekranlar. Satır, içindeki yazıyla (turnuva veya kişi adı) bulunur. */
abstract class ListeliSayfa extends Sayfa {
    private static final Duration EN_COK = Duration.ofSeconds(5);

    protected ListeliSayfa(WebDriver tarayici) { super(tarayici); }

    protected WebElement satir(String testId, String yazi) {
        return new WebDriverWait(tarayici, EN_COK)
                .withMessage("Ekranda görünmedi: " + testId + " içinde \"" + yazi + "\"")
                .until(t -> t.findElements(By.cssSelector("[data-testid='" + testId + "']")).stream()
                        .filter(satir -> satir.getText().contains(yazi)).findFirst().orElse(null));
    }
}
