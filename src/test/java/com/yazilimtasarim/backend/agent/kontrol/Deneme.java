package com.yazilimtasarim.backend.agent.kontrol;

import com.yazilimtasarim.backend.agent.Senaryo;

/** Çalıştırılmış senaryo. Onaylı olanları insan incelemiştir, diğerlerini yapay zekâ yazmıştır. */
public record Deneme(Senaryo senaryo, boolean onayli, int donen) {
    boolean beklenenDondu() { return donen == senaryo.beklenen(); }
}
