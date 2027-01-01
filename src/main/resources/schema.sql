CREATE TABLE IF NOT EXISTS matops_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    user_role VARCHAR(24) NOT NULL,
    elo INT,
    CHECK (user_role IN ('ORGANIZATOR','BAS_HAKEM','MASA_HAKEMI','OYUNCU')),
    CHECK ((user_role = 'OYUNCU' AND elo IS NOT NULL AND elo >= 0)
        OR (user_role <> 'OYUNCU' AND elo IS NULL))
);

CREATE TABLE IF NOT EXISTS access_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    digest VARCHAR(64) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES matops_users(id)
);

CREATE TABLE IF NOT EXISTS tournaments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organizer_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    tempo VARCHAR(60) NOT NULL,
    round_count INT,
    pairing VARCHAR(24) NOT NULL,
    min_elo INT,
    max_elo INT,
    status VARCHAR(16) NOT NULL,
    chief_id BIGINT,
    FOREIGN KEY (organizer_id) REFERENCES matops_users(id),
    FOREIGN KEY (chief_id) REFERENCES matops_users(id),
    CHECK (status IN ('TASLAK','DEVAM','BITTI')),
    CHECK ((pairing = 'HOLLANDA' AND round_count IS NOT NULL AND round_count > 0)
        OR (pairing = 'DONER' AND (round_count IS NULL OR round_count > 0))),
    CHECK (min_elo >= 0 AND max_elo >= 0 AND min_elo <= max_elo)
);

-- Tarih ayrı tablodadır. tournaments'a sütun eklenseydi, dolu veritabanlarını elle değiştirmek gerekirdi.
CREATE TABLE IF NOT EXISTS tournament_dates (
    tournament_id BIGINT PRIMARY KEY,
    starts_on DATE NOT NULL,
    FOREIGN KEY (tournament_id) REFERENCES tournaments(id)
);

CREATE TABLE IF NOT EXISTS tournament_arbiters (
    tournament_id BIGINT NOT NULL,
    arbiter_id BIGINT NOT NULL,
    PRIMARY KEY (tournament_id, arbiter_id),
    FOREIGN KEY (tournament_id) REFERENCES tournaments(id),
    FOREIGN KEY (arbiter_id) REFERENCES matops_users(id)
);

CREATE TABLE IF NOT EXISTS registrations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tournament_id BIGINT NOT NULL,
    player_id BIGINT NOT NULL,
    approved BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (tournament_id, player_id),
    FOREIGN KEY (tournament_id) REFERENCES tournaments(id),
    FOREIGN KEY (player_id) REFERENCES matops_users(id)
);

CREATE TABLE IF NOT EXISTS tournament_seeds (
    tournament_id BIGINT NOT NULL,
    player_id BIGINT NOT NULL,
    seed_no INT NOT NULL,
    player_name VARCHAR(120) NOT NULL,
    elo INT NOT NULL,
    PRIMARY KEY (tournament_id, player_id),
    UNIQUE (tournament_id, seed_no),
    FOREIGN KEY (tournament_id, player_id) REFERENCES registrations(tournament_id, player_id)
);

CREATE TABLE IF NOT EXISTS tournament_withdrawals (
    tournament_id BIGINT NOT NULL,
    player_id BIGINT NOT NULL,
    withdrawn_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (tournament_id, player_id),
    FOREIGN KEY (tournament_id, player_id) REFERENCES tournament_seeds(tournament_id, player_id)
);

CREATE TABLE IF NOT EXISTS tournament_rounds (
    tournament_id BIGINT NOT NULL,
    round_no INT NOT NULL,
    started_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (tournament_id, round_no),
    FOREIGN KEY (tournament_id) REFERENCES tournaments(id)
);

CREATE TABLE IF NOT EXISTS chess_matches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tournament_id BIGINT NOT NULL,
    round_no INT NOT NULL,
    board_no INT NOT NULL,
    white_id BIGINT NOT NULL,
    black_id BIGINT,
    outcome VARCHAR(16) NOT NULL,
    revision INT NOT NULL DEFAULT 0,
    UNIQUE (tournament_id, round_no, board_no),
    FOREIGN KEY (tournament_id, round_no) REFERENCES tournament_rounds(tournament_id, round_no),
    FOREIGN KEY (tournament_id, white_id) REFERENCES tournament_seeds(tournament_id, player_id),
    FOREIGN KEY (tournament_id, black_id) REFERENCES tournament_seeds(tournament_id, player_id),
    CHECK ((black_id IS NULL AND outcome='BAY') OR
        (black_id IS NOT NULL AND white_id <> black_id AND outcome IN ('OYNANMADI','BEYAZ','SIYAH','BERABERE')))
);

CREATE TABLE IF NOT EXISTS score_history (
    match_id BIGINT NOT NULL,
    revision INT NOT NULL,
    actor_id BIGINT NOT NULL,
    action_type VARCHAR(16) NOT NULL,
    previous_result VARCHAR(16) NOT NULL,
    new_result VARCHAR(16) NOT NULL,
    recorded_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (match_id, revision),
    FOREIGN KEY (match_id) REFERENCES chess_matches(id),
    FOREIGN KEY (actor_id) REFERENCES matops_users(id)
);

CREATE TABLE IF NOT EXISTS appeals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    match_id BIGINT NOT NULL,
    submitted_by BIGINT NOT NULL,
    description VARCHAR(1000) NOT NULL,
    status VARCHAR(16) NOT NULL,
    decision VARCHAR(1000),
    decided_by BIGINT,
    FOREIGN KEY (match_id) REFERENCES chess_matches(id),
    FOREIGN KEY (submitted_by) REFERENCES matops_users(id),
    FOREIGN KEY (decided_by) REFERENCES matops_users(id),
    CHECK (status IN ('ACIK','BAS_HAKEMDE','COZULDU'))
);
