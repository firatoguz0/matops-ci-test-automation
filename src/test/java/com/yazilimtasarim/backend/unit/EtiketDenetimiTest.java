package com.yazilimtasarim.backend.unit;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.annotation.Testable;
import org.junit.platform.commons.support.AnnotationSupport;
import org.junit.platform.commons.support.HierarchyTraversalMode;
import static org.assertj.core.api.Assertions.assertThat;

/** Pipeline testleri etikete ve sınıf adına göre seçer. Bunlara uymayan test hiç çalışmaz, burada yakalanır. */
@Tag("unit")
@Tag("CI-02")
@DisplayName("CI-02 Etiket denetimi")
class EtiketDenetimiTest {
    private static final Set<String> SEVIYELER = Set.of("unit", "integration", "e2e", "agent");

    @Test
    @DisplayName("CI-02.2: Her testin unit, integration, e2e veya agent etiketlerinden tam biri vardır")
    void herTestinSeviyesiVardir() throws Exception {
        var hatalilar = new TreeSet<String>();
        for (Class<?> sinif : testSiniflari()) {
            for (Method test : testler(sinif)) {
                if (seviyeler(sinif, test).size() != 1) hatalilar.add(sinif.getName() + "." + test.getName());
            }
        }
        assertThat(hatalilar).as("Seviye etiketi eksik veya birden fazla olan testler").isEmpty();
    }

    @Test
    @DisplayName("CI-02.2: Test sınıflarının adı Test ile biter, yoksa Maven onları çalıştırmaz")
    void sinifAdlariTestIleBiter() throws Exception {
        var siniflar = testSiniflari();
        assertThat(siniflar).as("Taranan test sınıfları").isNotEmpty();
        assertThat(siniflar).extracting(sinif -> disSinif(sinif).getSimpleName())
                .filteredOn(ad -> !ad.endsWith("Test")).as("Adı Test ile bitmeyen test sınıfları").isEmpty();
    }

    /** Derlenmiş test klasöründe, içinde en az bir test olan sınıflar. */
    private List<Class<?>> testSiniflari() throws Exception {
        Path kok = Path.of(getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
        var siniflar = new ArrayList<Class<?>>();
        try (var dosyalar = Files.walk(kok)) {
            for (Path dosya : dosyalar.filter(d -> d.toString().endsWith(".class")).toList()) {
                String ad = kok.relativize(dosya).toString().replaceAll("[/\\\\]", ".").replaceAll("\\.class$", "");
                Class<?> sinif = Class.forName(ad, false, getClass().getClassLoader());
                if (!Modifier.isAbstract(sinif.getModifiers()) && !testler(sinif).isEmpty()) siniflar.add(sinif);
            }
        }
        return siniflar;
    }

    /** Test, ParameterizedTest ve RepeatedTest gibi çalıştırılabilen bütün metotlar. */
    private List<Method> testler(Class<?> sinif) {
        return AnnotationSupport.findAnnotatedMethods(sinif, Testable.class, HierarchyTraversalMode.TOP_DOWN);
    }

    private Set<String> seviyeler(Class<?> sinif, Method test) {
        var etiketler = new ArrayList<>(AnnotationSupport.findRepeatableAnnotations(test, Tag.class));
        for (Class<?> s = sinif; s != null; s = s.getEnclosingClass()) {
            etiketler.addAll(AnnotationSupport.findRepeatableAnnotations(s, Tag.class));
        }
        var seviyeler = new TreeSet<String>();
        for (Tag etiket : etiketler) if (SEVIYELER.contains(etiket.value())) seviyeler.add(etiket.value());
        return seviyeler;
    }

    private Class<?> disSinif(Class<?> sinif) {
        return sinif.getEnclosingClass() == null ? sinif : disSinif(sinif.getEnclosingClass());
    }
}
