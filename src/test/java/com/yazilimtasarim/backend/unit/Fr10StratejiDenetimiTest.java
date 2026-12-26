package com.yazilimtasarim.backend.unit;

import com.yazilimtasarim.backend.app.repositories.match.MatchRepository;
import com.yazilimtasarim.backend.app.repositories.registration.RegistrationRepository;
import com.yazilimtasarim.backend.app.repositories.round.RoundRepository;
import com.yazilimtasarim.backend.app.services.pairing.DutchStrategy;
import com.yazilimtasarim.backend.app.services.pairing.PairingStrategy;
import com.yazilimtasarim.backend.app.services.pairing.RoundRobinStrategy;
import com.yazilimtasarim.backend.app.services.round.RoundService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@Tag("unit")
@Tag("FR-10")
@DisplayName("FR-10 Strateji denetimi")
class Fr10StratejiDenetimiTest {
    /** Spring'in yalnız RoundService ile açılan küçük hali. Veritabanı yoktur, stratejileri her test kendisi ekler. */
    private final ApplicationContextRunner uygulama = new ApplicationContextRunner()
            .withBean(RoundRepository.class, () -> mock(RoundRepository.class))
            .withBean(MatchRepository.class, () -> mock(MatchRepository.class))
            .withBean(RegistrationRepository.class, () -> mock(RegistrationRepository.class))
            .withBean(RoundService.class);

    @Test
    @DisplayName("FR-10.8: Her yöntemin bir stratejisi varsa uygulama açılır")
    void tamListeyleAcilir() {
        uygulama.withBean(DutchStrategy.class).withBean(RoundRobinStrategy.class)
                .run(acilan -> assertThat(acilan).hasNotFailed());
    }

    @Test
    @DisplayName("FR-10.8: Stratejisi olmayan yöntem varsa uygulama açılmaz")
    void eksikStratejiyleAcilmaz() {
        uygulama.withBean(DutchStrategy.class).run(acilan -> assertThat(acilan).getFailure()
                .rootCause().hasMessage("Eşleştirme stratejisi yok: DONER"));
    }

    @Test
    @DisplayName("FR-10.8: Bir yöntemin iki stratejisi varsa uygulama açılmaz")
    void ciftStratejiyleAcilmaz() {
        uygulama.withBean(DutchStrategy.class).withBean(RoundRobinStrategy.class)
                .withBean("ikinciHollanda", PairingStrategy.class, DutchStrategy::new)
                .run(acilan -> assertThat(acilan).getFailure()
                        .rootCause().hasMessage("Birden fazla eşleştirme stratejisi var: HOLLANDA"));
    }
}
