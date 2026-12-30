package com.yazilimtasarim.backend.app.models.tournament;

import com.yazilimtasarim.backend.app.exceptions.ApiException;
import com.yazilimtasarim.backend.app.models.auth.Role;
import com.yazilimtasarim.backend.app.models.auth.User;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@Entity
@Table(name = "tournaments")
@SecondaryTable(name = "tournament_dates", pkJoinColumns = @PrimaryKeyJoinColumn(name = "tournament_id"))
public class Tournament {
    private static final DateTimeFormatter TURKISH_DATE =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr"));
    private static final int MAX_YEARS_AHEAD = 5;

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long organizerId;
    private String name;
    private String tempo;
    private Integer roundCount;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR)
    private Pairing pairing;
    private Integer minElo;
    private Integer maxElo;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR)
    private TournamentStatus status = TournamentStatus.TASLAK;
    private Long chiefId;
    /** Tarih eklenmeden önce açılmış turnuvalarda boştur. */
    @Column(name = "starts_on", table = "tournament_dates")
    private LocalDate startsOn;
    @ElementCollection
    @CollectionTable(name = "tournament_arbiters", joinColumns = @JoinColumn(name = "tournament_id"))
    @Column(name = "arbiter_id")
    private Set<Long> arbiterIds = new HashSet<>();

    protected Tournament() {}

    private Tournament(Long organizerId) {
        this.organizerId = organizerId;
    }

    public static class Builder {
        private final Long owner;
        private String name, tempo;
        private Pairing pairing;
        private Integer rounds, min, max;
        private LocalDate startsOn, today;

        public Builder(Long owner) { this.owner = owner; }
        public Builder details(String name, String tempo) {
            this.name = name;
            this.tempo = tempo;
            return this;
        }
        public Builder format(Pairing pairing, Integer rounds) {
            this.pairing = pairing;
            this.rounds = rounds;
            return this;
        }
        public Builder elo(Integer min, Integer max) {
            this.min = min;
            this.max = max;
            return this;
        }
        public Builder startsOn(LocalDate startsOn, LocalDate today) {
            this.startsOn = startsOn;
            this.today = today;
            return this;
        }
        public Tournament build() {
            if (owner == null || name == null || tempo == null || pairing == null) {
                throw ApiException.invalid("Turnuva bilgileri eksik.");
            }
            Tournament result = new Tournament(owner);
            result.configure(name, tempo, pairing, rounds, min, max);
            if (startsOn != null) result.schedule(startsOn, today);
            return result;
        }
    }

    public void requireOwner(User user) {
        user.require(Role.ORGANIZATOR);
        if (!organizerId.equals(user.getId())) throw ApiException.forbidden();
    }

    public void requireDraft() {
        status.requireDraft();
    }

    public void requireChief(User user) {
        user.require(Role.BAS_HAKEM);
        if (!user.getId().equals(chiefId)) throw ApiException.forbidden();
    }

    public void requireArbiter(User user) {
        user.require(Role.MASA_HAKEMI);
        if (!arbiterIds.contains(user.getId())) throw ApiException.forbidden();
    }

    public void requireOfficial(User user) {
        if (user.getRole() == Role.BAS_HAKEM) requireChief(user);
        else requireArbiter(user);
    }

    public void startRound(int number, int players) {
        // Denetimler bitmeden durum değişmez, reddedilen turnuva TASLAK kalır.
        var next = status.startRound();
        // Tur başlayınca hakem atanamaz. Masa hakemi olmayan turnuvaya hiç sonuç girilemezdi.
        if (arbiterIds.isEmpty()) throw ApiException.conflict("Önce en az bir masa hakemi atayın.");
        if (players < 2) throw ApiException.conflict("En az iki onaylı oyuncu gerekli.");
        roundCount = pairing.roundCount(roundCount, players);
        if (number > roundCount) throw ApiException.conflict("Planlanan tur sayısına ulaşıldı.");
        status = next;
    }

    public void configure(String name, String tempo, Pairing pairing, Integer rounds, Integer min, Integer max) {
        requireDraft();
        if (min != null && max != null && min > max) {
            throw ApiException.invalid("minElo, maxElo değerini aşamaz.");
        }
        pairing.requireRounds(rounds);
        this.name = name.strip();
        this.tempo = tempo.strip();
        this.pairing = pairing;
        roundCount = rounds;
        minElo = min;
        maxElo = max;
    }

    /** Turnuva günü Türkiye'ye göredir. Sunucu başka bir saat diliminde çalışabilir. */
    public static LocalDate today() { return LocalDate.now(ZoneId.of("Europe/Istanbul")); }

    /** Günü geçmiş bir taslağın diğer ayarları düzenlenebilsin diye, değişmeyen tarih denetlenmez. */
    public void schedule(LocalDate date, LocalDate today) {
        requireDraft();
        if (date != null && !date.equals(startsOn)) {
            if (date.isBefore(today)) throw ApiException.invalid("Başlangıç tarihi geçmişte olamaz.");
            if (date.isAfter(today.plusYears(MAX_YEARS_AHEAD))) {
                throw ApiException.invalid("Başlangıç tarihi en çok " + MAX_YEARS_AHEAD + " yıl sonrası olabilir.");
            }
        }
        startsOn = date;
    }

    public void requireStartDay(LocalDate today) {
        if (startsOn != null && today.isBefore(startsOn)) {
            throw ApiException.conflict("Turnuva " + startsOn.format(TURKISH_DATE) + " tarihinden önce başlatılamaz.");
        }
    }

    public void finish() {
        status = status.finish();
    }

    public boolean accepts(int elo) {
        return (minElo == null || elo >= minElo) && (maxElo == null || elo <= maxElo);
    }

    public void assign(User referee) {
        requireDraft();
        switch (referee.getRole()) {
            case BAS_HAKEM -> {
                if (chiefId != null) throw ApiException.conflict("Baş hakem zaten atanmış.");
                chiefId = referee.getId();
            }
            case MASA_HAKEMI -> {
                if (!arbiterIds.add(referee.getId())) throw ApiException.conflict("Masa hakemi zaten atanmış.");
            }
            default -> throw ApiException.invalid("Seçilen kullanıcı hakem değil.");
        }
    }

    public void unassign(long refereeId) {
        requireDraft();
        if (isChief(refereeId)) chiefId = null;
        else if (!arbiterIds.remove(refereeId)) throw ApiException.missing("Atanmış hakem");
    }

    /** Hakemin yerine aynı roldeki başka birini koyar. Görev hiç boş kalmaz, bu yüzden turnuva sürerken de yapılabilir. */
    public void replace(long refereeId, User next) {
        status.requireRefereeChange();
        boolean chief = isChief(refereeId);
        if (!chief && !arbiterIds.contains(refereeId)) throw ApiException.missing("Atanmış hakem");
        if (next.getRole() != (chief ? Role.BAS_HAKEM : Role.MASA_HAKEMI)) {
            throw ApiException.invalid("Yeni hakem aynı rolde olmalı.");
        }
        if (isChief(next.getId()) || arbiterIds.contains(next.getId())) {
            throw ApiException.conflict("Seçilen hakem zaten atanmış.");
        }
        if (chief) {
            chiefId = next.getId();
        } else {
            arbiterIds.remove(refereeId);
            arbiterIds.add(next.getId());
        }
    }

    private boolean isChief(long userId) { return chiefId != null && chiefId == userId; }

    public Long getId() { return id; }
    public Long getOrganizerId() { return organizerId; }
    public String getName() { return name; }
    public String getTempo() { return tempo; }
    public Integer getRoundCount() { return roundCount; }
    public Pairing getPairing() { return pairing; }
    public Integer getMinElo() { return minElo; }
    public Integer getMaxElo() { return maxElo; }
    public TournamentStatus getStatus() { return status; }
    public LocalDate getStartsOn() { return startsOn; }
    public Long getChiefId() { return chiefId; }
    public Set<Long> getArbiterIds() { return Set.copyOf(arbiterIds); }
}
