package com.yazilimtasarim.backend.e2e.sayfalar;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Bütün ekran sınıflarının ortak işleri. Öğeler data-testid ile bulunur, sabit süre değil öğenin kendisi beklenir. */
abstract class Sayfa {
    private static final Duration EN_COK = Duration.ofSeconds(5);

    protected final WebDriver tarayici;

    protected Sayfa(WebDriver tarayici) { this.tarayici = tarayici; }

    /** Öğe görünene kadar bekler. Süre dolarsa test, görünmeyen öğenin adıyla kalır. */
    protected WebElement bekle(String testId) {
        return new WebDriverWait(tarayici, EN_COK)
                .withMessage("Ekranda görünmedi: " + testId)
                .until(ExpectedConditions.visibilityOfElementLocated(secici(testId)));
    }

    /** Öğe kapanana kadar bekler. */
    protected void kapanmasiniBekle(String testId) {
        new WebDriverWait(tarayici, EN_COK).withMessage("Ekranda kaldı: " + testId)
                .until(ExpectedConditions.numberOfElementsToBe(secici(testId), 0));
    }

    /** Beklemeden, öğe şu anda sayfada var mı diye bakar. */
    protected boolean varMi(String testId) { return !tarayici.findElements(secici(testId)).isEmpty(); }

    protected void yaz(String testId, String deger) {
        var kutu = bekle(testId);
        kutu.clear();
        kutu.sendKeys(deger);
    }

    protected void tikla(String testId) { bekle(testId).click(); }

    protected String metin(String testId) { return bekle(testId).getText(); }

    /** Beklemeden, o anda görünen bütün öğelerin yazıları. */
    protected List<String> metinler(String testId) {
        return tarayici.findElements(secici(testId)).stream().map(WebElement::getText).toList();
    }

    private static By secici(String testId) { return By.cssSelector("[data-testid='" + testId + "']"); }
}
