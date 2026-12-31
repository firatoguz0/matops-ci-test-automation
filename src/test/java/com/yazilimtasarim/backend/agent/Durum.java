package com.yazilimtasarim.backend.agent;

import java.util.Set;
import java.util.TreeSet;

/** Senaryodan önce kurulan turnuvanın hali (docs/11, "Hazır durumlar") ve o halde kullanılabilen yer tutucular. */
public enum Durum {
    TASLAK,
    ILK_TUR("{mac}", "{surum}"),
    SONUC_GIRILDI("{mac}", "{surum}", "{eskiSurum}"),
    IKINCI_TUR("{mac}", "{surum}", "{eskiMac}", "{eskiMacSurum}"),
    BAY_VAR("{mac}", "{surum}"),
    ITIRAZ_ACIK("{mac}", "{surum}", "{eskiSurum}", "{itiraz}"),
    ITIRAZ_ILETILDI("{mac}", "{surum}", "{eskiSurum}", "{itiraz}"),
    BITTI("{mac}", "{surum}", "{eskiSurum}");

    private static final Set<String> HER_DURUMDA = Set.of("{turnuva}", "{basvuru}", "{basHakem}", "{masaHakemi}",
            "{baskaBasHakem}", "{baskaMasaHakemi}", "{oyuncu}", "{yok}");

    private final Set<String> buDurumda;

    Durum(String... buDurumda) { this.buDurumda = Set.of(buDurumda); }

    public Set<String> yerTutucular() {
        var hepsi = new TreeSet<>(HER_DURUMDA);
        hepsi.addAll(buDurumda);
        return hepsi;
    }
}
