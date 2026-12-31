package com.yazilimtasarim.backend.agent;

import com.fasterxml.jackson.databind.JsonNode;

/** Tek istekten oluşan deneme. Alanları docs/11'dedir. Yalnız SenaryoAyiklama'dan geçenler Senaryo olur. */
public record Senaryo(String ad, Durum durum, Kisi kisi, String yontem, String yol, JsonNode govde, int beklenen,
                      String kural, String neden, String eksik) {}
