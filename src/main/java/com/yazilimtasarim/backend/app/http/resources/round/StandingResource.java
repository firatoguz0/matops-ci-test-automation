package com.yazilimtasarim.backend.app.http.resources.round;

public record StandingResource(long oyuncuId, String ad, int elo, int baslangicSirasi, double puan) {}
