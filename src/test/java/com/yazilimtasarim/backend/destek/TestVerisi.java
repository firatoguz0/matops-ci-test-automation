package com.yazilimtasarim.backend.destek;

import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import com.yazilimtasarim.backend.app.models.tournament.Pairing;
import com.yazilimtasarim.backend.app.models.tournament.Tournament;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.test.util.ReflectionTestUtils;

/** Testlerin ortak verisi. E-posta ve şifre her çağrıda yeniden üretilir. */
public final class TestVerisi {
    private TestVerisi() {}

    public static String yeniEposta() { return "test-" + UUID.randomUUID() + "@example.test"; }

    public static String yeniSifre() { return UUID.randomUUID().toString(); }

    /** API'ye gönderilecek kayıt bilgileri. Oyuncu olmayanlar için elo null verilir. */
    public static Map<String, Object> kayit(String ad, Role rol, Integer elo) {
        var alanlar = new HashMap<String, Object>(Map.of(
                "ad", ad, "email", yeniEposta(), "sifre", yeniSifre(), "rol", rol.name()));
        if (elo != null) alanlar.put("elo", elo);
        return alanlar;
    }

    /** Veritabanı olmadan kullanıcı. ID'yi normalde veritabanı verir, unit testte biz veririz. */
    public static User kullanici(long id, Role rol) {
        var kullanici = new User("Deniz", yeniEposta(), "sifre-ozeti", rol, rol == Role.OYUNCU ? 1500 : null);
        ReflectionTestUtils.setField(kullanici, "id", id);
        return kullanici;
    }

    public static Tournament hollanda(int turSayisi) {
        return new Tournament.Builder(1L).details("Kış Kupası", "15+10").format(Pairing.HOLLANDA, turSayisi).build();
    }

    public static Tournament doner() {
        return new Tournament.Builder(1L).details("Lig", "15+10").format(Pairing.DONER, null).build();
    }
}
