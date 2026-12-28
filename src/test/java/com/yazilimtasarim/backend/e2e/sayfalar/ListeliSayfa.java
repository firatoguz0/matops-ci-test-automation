package com.yazilimtasarim.backend.e2e.sayfalar;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Aynı data-testid'yi taşıyan satırları olan ekranlar. Satır, içindeki yazıyla (turnuva veya kişi adı) bulunur. */
abstract class ListeliSayfa extends Sayfa {
    private static final Duration EN_COK = Duration.ofSeconds(5);

    protected ListeliSayfa(WebDriver tarayici) { super(tarayici); }

    protected WebElement satir(String testId, String yazi) {
        // Satırlar okunurken ekran yenilenebilir, o zaman yeniden bakılır.
        return new WebDriverWait(tarayici, EN_COK).ignoring(StaleElementReferenceException.class)
                .withMessage("Ekranda görünmedi: " + testId + " içinde \"" + yazi + "\"")
                .until(t -> t.findElements(By.cssSelector("[data-testid='" + testId + "']")).stream()
                        .filter(satir -> satir.getText().contains(yazi)).findFirst().orElse(null));
    }

    /** Satırın içindeki öğe: düğme, sonuç, puan. Satır yenilenip öğe görünene kadar beklenir. */
    protected WebElement satirdaki(String satirId, String yazi, String ogeId) {
        var secici = By.cssSelector("[data-testid='" + ogeId + "']");
        return new WebDriverWait(tarayici, EN_COK).ignoring(StaleElementReferenceException.class)
                .withMessage("Ekranda görünmedi: \"" + yazi + "\" satırında " + ogeId)
                .until(t -> satir(satirId, yazi).findElements(secici).stream().findFirst().orElse(null));
    }
}
