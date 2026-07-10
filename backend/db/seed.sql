-- ============================================================================
-- Seed skripta za bazu njt_prijemni (NJT seminarski — prijava za probni prijemni)
--
-- Pokretanje:  popuni-bazu.bat   (ili rucno:  mysql -u root --default-character-set=utf8mb4 < seed.sql)
--              VAZNO: obavezno --default-character-set=utf8mb4 pri rucnom pokretanju, inace
--              se na Windows konzoli (cp850) slova c/c/s/dj/z upisu kao literalni '?' (0x3F).
--
-- VAZNO (nova verzija modela): tabele 'cenovnik' i 'stavkaprijave' su promenile
-- strukturu, a dodate su 'stavkacenovnika' i 'uplata'. Zato ova skripta te tabele
-- DROP-uje i pravi iznova (Hibernate ddl-auto=update NE menja postojeci primarni
-- kljuc/kolone). Namenjena je dev/demo bazi — NE pokretati nad bazom sa zivim
-- podacima. Ako je aplikacija ranije napravila stare tabele, obavezno pokrenuti
-- ovu skriptu (ili prethodno obrisati bazu) da nema zaostalih kolona.
--
-- Model:
--   * StavkaPrijave = slab objekat Prijave (kompozitni PK: prijavaid + idstavka)
--   * StavkaCenovnika = asocijativna klasa Cenovnik–TipIspita (PK: cenovnikid + tipispitaid)
--   * Cenovnik ima period vazenja (datumod, datumdo); cene su u stavkama cenovnika
--   * Uplata = dokaz o uplati vezan za prijavu (naziv banke + putanja fajla na disku)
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
-- Tabele koje su promenjene / nove — DROP pa CREATE (redosled: deca prvo)
-- ---------------------------------------------------------------------------
DROP TABLE IF EXISTS uplata;
DROP TABLE IF EXISTS stavkaprijave;
DROP TABLE IF EXISTS stavkacenovnika;
DROP TABLE IF EXISTS cenovnik;

-- ---------------------------------------------------------------------------
-- Nepromenjene tabele (kreiraju se ako ne postoje)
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

ALTER TABLE termin ADD COLUMN IF NOT EXISTS tipispitaid BIGINT NULL;

CREATE TABLE IF NOT EXISTS prijava (
    idprijava    BIGINT         NOT NULL AUTO_INCREMENT,
    kandidatid   BIGINT         NOT NULL,
    datumprijave DATETIME(6)    NULL,
    ukupnacena   DECIMAL(38, 2) NULL,
    status       VARCHAR(255)   NOT NULL,
    datumuplate  DATETIME(6)    NULL,
    PRIMARY KEY (idprijava),
    KEY idx_prijava_kandidat (kandidatid),
    CONSTRAINT fk_prijava_kandidat FOREIGN KEY (kandidatid) REFERENCES korisnik (idkorisnik)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------------
-- Cenovnik (jaki objekat) — period vazenja; cene su u stavkacenovnika
-- ---------------------------------------------------------------------------
CREATE TABLE cenovnik (
    idcenovnik BIGINT NOT NULL AUTO_INCREMENT,
    datumod    DATE   NULL,
    datumdo    DATE   NULL,
    PRIMARY KEY (idcenovnik)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

-- Asocijativna klasa Cenovnik–TipIspita (kompozitni PK) sa cenom
CREATE TABLE stavkacenovnika (
    cenovnikid  BIGINT         NOT NULL,
    tipispitaid BIGINT         NOT NULL,
    cena        DECIMAL(38, 2) NOT NULL,
    PRIMARY KEY (cenovnikid, tipispitaid),
    KEY idx_stavkacenovnika_tip (tipispitaid),
    CONSTRAINT fk_stavkacenovnika_cenovnik FOREIGN KEY (cenovnikid) REFERENCES cenovnik (idcenovnik),
    CONSTRAINT fk_stavkacenovnika_tip FOREIGN KEY (tipispitaid) REFERENCES tipispita (idtipispita)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

-- Slab objekat StavkaPrijave (kompozitni PK: prijava + redni broj stavke)
CREATE TABLE stavkaprijave (
    prijavaid BIGINT         NOT NULL,
    idstavka  BIGINT         NOT NULL,
    terminid  BIGINT         NOT NULL,
    cena      DECIMAL(38, 2) NOT NULL,
    PRIMARY KEY (prijavaid, idstavka),
    KEY idx_stavka_termin (terminid),
    CONSTRAINT fk_stavka_prijava FOREIGN KEY (prijavaid) REFERENCES prijava (idprijava),
    CONSTRAINT fk_stavka_termin FOREIGN KEY (terminid) REFERENCES termin (idtermin)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

-- Uplata (dokaz o uplati) — jedna po prijavi (unique prijavaid)
CREATE TABLE uplata (
    iduplata     BIGINT       NOT NULL AUTO_INCREMENT,
    prijavaid    BIGINT       NOT NULL,
    nazivbanke   VARCHAR(255) NULL,
    putanjafajla VARCHAR(255) NULL,
    nazivfajla   VARCHAR(255) NULL,
    tipfajla     VARCHAR(255) NULL,
    datumuplate  DATETIME(6)  NULL,
    status       VARCHAR(255) NULL,
    PRIMARY KEY (iduplata),
    UNIQUE KEY uk_uplata_prijava (prijavaid),
    CONSTRAINT fk_uplata_prijava FOREIGN KEY (prijavaid) REFERENCES prijava (idprijava)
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
-- Tipovi ispita (sifarnik)
-- ---------------------------------------------------------------------------
INSERT INTO tipispita (idtipispita, naziv)
VALUES (1, 'Matematika'),
       (2, 'Opšta informisanost')
ON DUPLICATE KEY UPDATE naziv = VALUES(naziv);

-- ---------------------------------------------------------------------------
-- Cenovnik — jedan vazeci cenovnik (2026-01-01 .. 2027-12-31) sa cenama po tipu
-- ---------------------------------------------------------------------------
INSERT INTO cenovnik (idcenovnik, datumod, datumdo)
VALUES (1, '2026-01-01', '2027-12-31');

INSERT INTO stavkacenovnika (cenovnikid, tipispitaid, cena)
VALUES (1, 1, 3000.00),
       (1, 2, 2500.00);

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
-- Prijave kandidata Danila — pokrivaju vise statusa:
--   1: PRIJAVLJEN  (uplata odobrena; 2 termina, ukupno 5500)
--   2: NA_CEKANJU  (ceka uplatu; 1 termin, 3000)
--   3: OTKAZANA    (otkazana pre uplate; 1 termin, 2500)
--   4: NA_PROVERI  (kandidat prilozio dokaz, ceka admin proveru; 1 termin, 3000)
-- ---------------------------------------------------------------------------
INSERT INTO prijava (idprijava, kandidatid, datumprijave, ukupnacena, status, datumuplate)
VALUES (1, 2, '2026-06-20 09:15:00', 5500.00, 'PRIJAVLJEN', '2026-06-22 11:30:00'),
       (2, 2, '2026-07-01 18:40:00', 3000.00, 'NA_CEKANJU', NULL),
       (3, 2, '2026-06-25 13:05:00', 2500.00, 'OTKAZANA', NULL),
       (4, 2, '2026-07-05 10:00:00', 3000.00, 'NA_PROVERI', NULL)
ON DUPLICATE KEY UPDATE kandidatid   = VALUES(kandidatid),
                        datumprijave = VALUES(datumprijave),
                        ukupnacena   = VALUES(ukupnacena),
                        status       = VALUES(status),
                        datumuplate  = VALUES(datumuplate);

-- Stavke prijave — kompozitni PK (prijavaid, idstavka=redni broj); cena je snapshot
INSERT INTO stavkaprijave (prijavaid, idstavka, terminid, cena)
VALUES (1, 1, 1, 3000.00),
       (1, 2, 2, 2500.00),
       (2, 1, 3, 3000.00),
       (3, 1, 6, 2500.00),
       (4, 1, 5, 3000.00);

-- Uplata (dokaz) za prijavu 4 koja ceka proveru administratora.
-- Napomena: putanja fajla je ilustrativna (fajl nije na disku u demo bazi);
-- administratorsko odobravanje/odbijanje radi nad statusom, ne nad fajlom.
INSERT INTO uplata (iduplata, prijavaid, nazivbanke, putanjafajla, nazivfajla, tipfajla, datumuplate, status)
VALUES (1, 4, 'Poštanska štedionica', 'uplata-4-demo.pdf', 'dokaz-uplate.pdf',
        'application/pdf', '2026-07-06 09:00:00', 'NA_CEKANJU');

-- Kontrolni ispis
SELECT 'korisnik' AS tabela, COUNT(*) AS broj FROM korisnik
UNION ALL SELECT 'tipispita', COUNT(*) FROM tipispita
UNION ALL SELECT 'cenovnik', COUNT(*) FROM cenovnik
UNION ALL SELECT 'stavkacenovnika', COUNT(*) FROM stavkacenovnika
UNION ALL SELECT 'termin', COUNT(*) FROM termin
UNION ALL SELECT 'prijava', COUNT(*) FROM prijava
UNION ALL SELECT 'stavkaprijave', COUNT(*) FROM stavkaprijave
UNION ALL SELECT 'uplata', COUNT(*) FROM uplata;
