-- V1__init_schema.sql
-- Esquema inicial: usuarios, catalogo de regiones/tipos, pokemon y stats

CREATE TABLE app_user (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'TRAINER',
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE region (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE type (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE pokemon (
    id              BIGSERIAL PRIMARY KEY,
    national_number INTEGER      NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    description     VARCHAR(1000),
    image_url       VARCHAR(500),
    generation      INTEGER      NOT NULL,
    has_mega        BOOLEAN      NOT NULL DEFAULT FALSE,
    region_id       BIGINT REFERENCES region(id),
    created_at      TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_pokemon_number ON pokemon(national_number);

CREATE TABLE pokemon_type (
    pokemon_id BIGINT NOT NULL REFERENCES pokemon(id) ON DELETE CASCADE,
    type_id    BIGINT NOT NULL REFERENCES type(id) ON DELETE CASCADE,
    PRIMARY KEY (pokemon_id, type_id)
);

CREATE TABLE pokemon_stats (
    id               BIGSERIAL PRIMARY KEY,
    pokemon_id       BIGINT NOT NULL UNIQUE REFERENCES pokemon(id) ON DELETE CASCADE,
    hp               INTEGER NOT NULL,
    attack           INTEGER NOT NULL,
    defense          INTEGER NOT NULL,
    special_attack   INTEGER NOT NULL,
    special_defense  INTEGER NOT NULL,
    speed            INTEGER NOT NULL
);

CREATE TABLE team (
    id      BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    name    VARCHAR(100) NOT NULL
);

CREATE TABLE team_pokemon (
    team_id    BIGINT NOT NULL REFERENCES team(id) ON DELETE CASCADE,
    pokemon_id BIGINT NOT NULL REFERENCES pokemon(id) ON DELETE CASCADE,
    PRIMARY KEY (team_id, pokemon_id)
);

CREATE TABLE favorite (
    user_id    BIGINT NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    pokemon_id BIGINT NOT NULL REFERENCES pokemon(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, pokemon_id)
);
