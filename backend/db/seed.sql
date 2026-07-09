-- ============================================================================
-- Seed skripta za bazu njt_prijemni (NJT seminarski — prijava za probni prijemni)
--
-- Pokretanje:  popuni-bazu.bat   (ili rucno:  mysql -u root -proot < seed.sql)
-- Skripta je idempotentna — moze se pokretati vise puta (ON DUPLICATE KEY UPDATE).
-- DDL odgovara JPA entitetima; Hibernate (ddl-auto=update) tabele samo dopunjuje.
-- Napomena: ako aplikacija prva kreira tabele, kolone su nullable (JPA default) —
-- NOT NULL iz ovog DDL-a vazi samo kad skripta prva kreira tabele.
-- Namenjena dev/demo bazi: upsert ide po fiksnim ID-jevima (1..N), ne pokretati
-- preko baze sa "zivim" podacima.
--
-- Demo nalozi (lozinke su BCrypt hesovi; plain-text vazi SAMO za dev/demo):
--   ADMINISTRATOR : username strahinja   lozinka admin123    (Strahinja Sokolovic)
--   KANDIDAT      : username danilo      lozinka danilo123   (Danilo Todorovic)
-- ============================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS njt_prijemni
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE njt_prijemni;

-- ---------------------------------------------------------------------------
-- Tabele (iste kolone/tipovi koje generise Hibernate iz domain klasa)
-- ---------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS korisnik (
    idkorisnik BIGINT       NOT NULL AUTO_INCREMENT,
    ime        VARCHAR(255) NOT NULL,
    prezime    VARCHAR(255) NOT NULL,
    email      VARCHAR(255) NOT NULL,
    username   VARCHAR(255) NOT NULL,
    password   VARCHAR(255) NOT NULL,
    uloga      VARCHAR(255) NOT NULL,
    PRIMARY KEY (idkorisnik),
    UNIQUE KEY uk_korisnik_email (email),
    UNIQUE KEY uk_korisnik_username (username)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS tipispita (
    idtipispita BIGINT       NOT NULL AUTO_INCREMENT,
    naziv       VARCHAR(255) NOT NULL,
    PRIMARY KEY (idtipispita),
    UNIQUE KEY uk_tipispita_naziv (naziv)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS cenovnik (
    idcenovnik  BIGINT        NOT NULL AUTO_INCREMENT,
    tipispitaid BIGINT        NULL,
    vrstaispita VARCHAR(255)  NOT NULL,
    cena        DECIMAL(38, 2) NOT NULL,
    PRIMARY KEY (idcenovnik),
    KEY idx_cenovnik_tipispita (tipispitaid),
    UNIQUE KEY uk_cenovnik_vrstaispita (vrstaispita)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS termin (
    idtermin     BIGINT       NOT NULL AUTO_INCREMENT,
    datum        DATE         NOT NULL,
    vremepocetka TIME         NOT NULL,
    tipispitaid  BIGINT       NULL,
    vrstaispita  VARCHAR(255) NOT NULL,
    adresa       VARCHAR(255) NOT NULL,
    PRIMARY KEY (idtermin),
    KEY idx_termin_tipispita (tipispitaid)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

ALTER TABLE cenovnik ADD COLUMN IF NOT EXISTS tipispitaid BIGINT NULL;
ALTER TABLE termin ADD COLUMN IF NOT EXISTS tipispitaid BIGINT NULL;

CREATE TABLE IF NOT EXISTS prijava (
    idprijava    BIGINT         NOT NULL AUTO_INCREMENT,
    kandidatid   BIGINT         NOT NULL,
    datumprijave DATETIME(6)    NOT NULL,
    ukupnacena   DECIMAL(38, 2) NOT NULL,
    status       VARCHAR(255)   NOT NULL,
    datumuplate  DATETIME(6)    NULL,
    PRIMARY KEY (idprijava),
    KEY idx_prijava_kandidat (kandidatid),
    CONSTRAINT fk_prijava_kandidat FOREIGN KEY (kandidatid) REFERENCES korisnik (idkorisnik)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS stavkaprijave (
    idstavka  BIGINT         NOT NULL AUTO_INCREMENT,
    prijavaid BIGINT         NOT NULL,
    terminid  BIGINT         NOT NULL,
    cena      DECIMAL(38, 2) NOT NULL,
    PRIMARY KEY (idstavka),
    KEY idx_stavka_prijava (prijavaid),
    KEY idx_stavka_termin (terminid),
    CONSTRAINT fk_stavka_prijava FOREIGN KEY (prijavaid) REFERENCES prijava (idprijava),
    CONSTRAINT fk_stavka_termin FOREIGN KEY (terminid) REFERENCES termin (idtermin)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------------
-- Korisnici
--   strahinja / admin123   (ADMINISTRATOR)
--   danilo    / danilo123  (KANDIDAT)
-- ---------------------------------------------------------------------------

INSERT INTO korisnik (idkorisnik, ime, prezime, email, username, password, uloga)
VALUES (1, 'Strahinja', 'Sokolović', 'strahinjasokolovic1@gmail.com', 'strahinja',
        '$2b$10$bHZRU7tIiGkjVCm5sqRu/OfoPUFUOqHD62bQWEEEO9zLq0omEjxTK', 'ADMINISTRATOR'),
       (2, 'Danilo', 'Todorović', 'dacant28@gmail.com', 'danilo',
        '$2b$10$7Br9/Bj8Q/YU840baPMa5.geI.qiD5L/.W4mf0O.o1z7VA9tZ1tXm', 'KANDIDAT')
ON DUPLICATE KEY UPDATE ime      = VALUES(ime),
                        prezime  = VALUES(prezime),
                        email    = VALUES(email),
                        username = VALUES(username),
                        password = VALUES(password),
                        uloga    = VALUES(uloga);

-- ---------------------------------------------------------------------------
-- Cenovnik — po jedna cena za svaku vrstu ispita
-- ---------------------------------------------------------------------------

INSERT INTO tipispita (idtipispita, naziv)
VALUES (1, 'Matematika'),
       (2, 'Opšta informisanost')
ON DUPLICATE KEY UPDATE naziv = VALUES(naziv);

INSERT INTO cenovnik (idcenovnik, tipispitaid, vrstaispita, cena)
VALUES (1, 1, 'Matematika', 3000.00),
       (2, 2, 'Opšta informisanost', 2500.00)
ON DUPLICATE KEY UPDATE tipispitaid = VALUES(tipispitaid),
                        vrstaispita = VALUES(vrstaispita),
                        cena        = VALUES(cena);

-- ---------------------------------------------------------------------------
-- Termini — buduci datumi, obe vrste ispita
-- ---------------------------------------------------------------------------

INSERT INTO termin (idtermin, datum, vremepocetka, vrstaispita, adresa)
VALUES (1, '2026-11-21', '10:00:00', 'MATEMATIKA', 'Jove Ilića 154, Beograd — sala B103'),
       (2, '2026-11-21', '14:00:00', 'OPSTA_INFORMISANOST', 'Jove Ilića 154, Beograd — sala B103'),
       (3, '2026-12-19', '10:00:00', 'MATEMATIKA', 'Jove Ilića 154, Beograd — sala C201'),
       (4, '2026-12-19', '14:00:00', 'OPSTA_INFORMISANOST', 'Jove Ilića 154, Beograd — sala C201'),
       (5, '2027-03-13', '10:00:00', 'MATEMATIKA', 'Jove Ilića 154, Beograd — amfiteatar A1'),
       (6, '2027-03-13', '14:00:00', 'OPSTA_INFORMISANOST', 'Jove Ilića 154, Beograd — amfiteatar A1')
ON DUPLICATE KEY UPDATE datum        = VALUES(datum),
                        vremepocetka = VALUES(vremepocetka),
                        vrstaispita  = VALUES(vrstaispita),
                        adresa       = VALUES(adresa);

UPDATE termin
SET tipispitaid = 1,
    vrstaispita = 'Matematika'
WHERE idtermin IN (1, 3, 5);

UPDATE termin
SET tipispitaid = 2,
    vrstaispita = 'Opšta informisanost'
WHERE idtermin IN (2, 4, 6);

-- ---------------------------------------------------------------------------
-- Prijave kandidata Danila — pokrivaju sva tri statusa:
--   1: PRIJAVLJEN  (uplata evidentirana; 2 termina, ukupno 5500)
--   2: NA_CEKANJU  (ceka uplatu; 1 termin, 3000)
--   3: OTKAZANA    (otkazana pre uplate; 1 termin, 2500)
-- ---------------------------------------------------------------------------

INSERT INTO prijava (idprijava, kandidatid, datumprijave, ukupnacena, status, datumuplate)
VALUES (1, 2, '2026-06-20 09:15:00', 5500.00, 'PRIJAVLJEN', '2026-06-22 11:30:00'),
       (2, 2, '2026-07-01 18:40:00', 3000.00, 'NA_CEKANJU', NULL),
       (3, 2, '2026-06-25 13:05:00', 2500.00, 'OTKAZANA', NULL)
ON DUPLICATE KEY UPDATE kandidatid   = VALUES(kandidatid),
                        datumprijave = VALUES(datumprijave),
                        ukupnacena   = VALUES(ukupnacena),
                        status       = VALUES(status),
                        datumuplate  = VALUES(datumuplate);

-- Stavke — cena je snapshot iz cenovnika u trenutku prijave
INSERT INTO stavkaprijave (idstavka, prijavaid, terminid, cena)
VALUES (1, 1, 1, 3000.00),
       (2, 1, 2, 2500.00),
       (3, 2, 3, 3000.00),
       (4, 3, 6, 2500.00)
ON DUPLICATE KEY UPDATE prijavaid = VALUES(prijavaid),
                        terminid  = VALUES(terminid),
                        cena      = VALUES(cena);

-- Kontrolni ispis
SELECT 'korisnik' AS tabela, COUNT(*) AS broj FROM korisnik
UNION ALL SELECT 'tipispita', COUNT(*) FROM tipispita
UNION ALL SELECT 'cenovnik', COUNT(*) FROM cenovnik
UNION ALL SELECT 'termin', COUNT(*) FROM termin
UNION ALL SELECT 'prijava', COUNT(*) FROM prijava
UNION ALL SELECT 'stavkaprijave', COUNT(*) FROM stavkaprijave;
