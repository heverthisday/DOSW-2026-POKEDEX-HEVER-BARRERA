-- V2__seed_regions_types.sql
-- Catálogo base necesario para poder crear Pokemon con region y tipos reales.

INSERT INTO region (name) VALUES
    ('Kanto'), ('Johto'), ('Hoenn'), ('Sinnoh'),
    ('Unova'), ('Kalos'), ('Alola'), ('Galar'), ('Paldea');

INSERT INTO type (name) VALUES
    ('Normal'), ('Fire'), ('Water'), ('Electric'), ('Grass'),
    ('Ice'), ('Fighting'), ('Poison'), ('Ground'), ('Flying'),
    ('Psychic'), ('Bug'), ('Rock'), ('Ghost'), ('Dragon'),
    ('Dark'), ('Steel'), ('Fairy');
