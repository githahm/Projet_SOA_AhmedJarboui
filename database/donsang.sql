-- =====================================================================
--  DonSang - script de création de la base + jeu de données de test
--  À exécuter UNE FOIS avec un compte administrateur MySQL (root) :
--      mysql -u root -p < database/donsang.sql
--  Le script recrée la base à zéro (DROP DATABASE).
-- =====================================================================

DROP DATABASE IF EXISTS donsang;
CREATE DATABASE donsang CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Compte applicatif utilisé par les services SOAP et REST (voir donsang-core/src/main/resources/db.properties)
CREATE USER IF NOT EXISTS 'donsang'@'localhost' IDENTIFIED BY 'donsang';
GRANT SELECT, INSERT, UPDATE, DELETE ON donsang.* TO 'donsang'@'localhost';
FLUSH PRIVILEGES;

USE donsang;

CREATE TABLE centre_collecte (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom        VARCHAR(100) NOT NULL UNIQUE,
    ville      VARCHAR(50)  NOT NULL,
    adresse    VARCHAR(200),
    telephone  CHAR(8)
);

CREATE TABLE donneur (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    cin             CHAR(8)      NOT NULL UNIQUE,
    nom             VARCHAR(50)  NOT NULL,
    prenom          VARCHAR(50)  NOT NULL,
    date_naissance  DATE         NOT NULL,
    sexe            CHAR(1)      NOT NULL,
    groupe_sanguin  VARCHAR(3)   NOT NULL,
    poids           DOUBLE       NOT NULL,
    telephone       CHAR(8),
    ville           VARCHAR(50)  NOT NULL,
    CONSTRAINT chk_donneur_sexe   CHECK (sexe IN ('M', 'F')),
    CONSTRAINT chk_donneur_groupe CHECK (groupe_sanguin IN ('A+','A-','B+','B-','AB+','AB-','O+','O-')),
    CONSTRAINT chk_donneur_poids  CHECK (poids BETWEEN 30 AND 250),
    CONSTRAINT chk_donneur_cin    CHECK (cin REGEXP '^[0-9]{8}$')
);

CREATE TABLE don (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    donneur_id  BIGINT      NOT NULL,
    centre_id   BIGINT      NOT NULL,
    date_don    DATE        NOT NULL,
    type_don    VARCHAR(15) NOT NULL,
    volume_ml   INT         NOT NULL,
    -- RESTRICT : on ne peut pas supprimer un donneur / centre qui a des dons
    CONSTRAINT fk_don_donneur FOREIGN KEY (donneur_id) REFERENCES donneur (id) ON DELETE RESTRICT,
    CONSTRAINT fk_don_centre  FOREIGN KEY (centre_id)  REFERENCES centre_collecte (id) ON DELETE RESTRICT,
    CONSTRAINT chk_don_type   CHECK (type_don IN ('SANG_TOTAL', 'PLASMA', 'PLAQUETTES')),
    CONSTRAINT chk_don_volume CHECK (volume_ml BETWEEN 200 AND 650)
);

CREATE TABLE demande_urgente (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    hopital         VARCHAR(100) NOT NULL,
    ville           VARCHAR(50)  NOT NULL,
    groupe_sanguin  VARCHAR(3)   NOT NULL,
    nb_poches       INT          NOT NULL,
    niveau          VARCHAR(10)  NOT NULL,
    date_demande    DATE         NOT NULL,
    statut          VARCHAR(10)  NOT NULL DEFAULT 'OUVERTE',
    CONSTRAINT chk_demande_groupe CHECK (groupe_sanguin IN ('A+','A-','B+','B-','AB+','AB-','O+','O-')),
    CONSTRAINT chk_demande_poches CHECK (nb_poches BETWEEN 1 AND 50),
    CONSTRAINT chk_demande_niveau CHECK (niveau IN ('CRITIQUE', 'HAUTE', 'NORMALE')),
    CONSTRAINT chk_demande_statut CHECK (statut IN ('OUVERTE', 'SATISFAITE', 'ANNULEE'))
);

CREATE INDEX idx_don_donneur ON don (donneur_id, date_don);
CREATE INDEX idx_donneur_groupe_ville ON donneur (groupe_sanguin, ville);

-- ------------------------------------------------------------------
--  Jeu de données de test (dates relatives à aujourd'hui pour que
--  l'éligibilité et les stocks restent réalistes quel que soit le jour)
-- ------------------------------------------------------------------
INSERT INTO centre_collecte (nom, ville, adresse, telephone) VALUES
 ('CRTS Sfax - Hôpital Habib Bourguiba', 'Sfax',     'Route El Ain km 0.5, Sfax',        '74241511'),
 ('CNTS Tunis',                          'Tunis',    'Rue Djebel Lakhdar, Bab Saadoun',   '71573884'),
 ('CRTS Sousse - Farhat Hached',         'Sousse',   'Avenue Ibn El Jazzar, Sousse',      '73221411'),
 ('Unité mobile Faculté des Sciences',   'Sfax',     'Route de la Soukra km 4, Sfax',     NULL);

INSERT INTO donneur (cin, nom, prenom, date_naissance, sexe, groupe_sanguin, poids, telephone, ville) VALUES
 ('09876543', 'Trabelsi',  'Amine',   '1995-03-14', 'M', 'O-',  78.5, '98123456', 'Sfax'),
 ('08765432', 'Ben Salah', 'Mariem',  '1999-07-22', 'F', 'A+',  61.0, '55234567', 'Sfax'),
 ('07654321', 'Gharbi',    'Youssef', '1988-11-02', 'M', 'B+',  85.0, '22345678', 'Tunis'),
 ('06543210', 'Jaziri',    'Sarra',   '2001-01-30', 'F', 'O+',  57.0, '94456789', 'Sfax'),
 ('05432109', 'Kammoun',   'Mehdi',   '1979-06-18', 'M', 'AB+', 90.0, '50567890', 'Sfax'),
 ('04321098', 'Chaabane',  'Ines',    '1993-09-09', 'F', 'A-',  48.0, '29678901', 'Sousse'),
 ('03210987', 'Masmoudi',  'Karim',   '1958-04-25', 'M', 'O+',  80.0, '97789012', 'Sfax'),
 ('02109876', 'Ayadi',     'Nour',    '2003-12-05', 'F', 'B-',  55.0, '53890123', 'Tunis'),
 ('01098765', 'Frikha',    'Walid',   '1990-02-11', 'M', 'O-',  72.0, '21901234', 'Sfax'),
 ('00987654', 'Ellouze',   'Rania',   '1997-08-17', 'F', 'AB-', 59.0, '96012345', 'Sousse');

INSERT INTO don (donneur_id, centre_id, date_don, type_don, volume_ml) VALUES
 (1, 1, CURDATE() - INTERVAL 20  DAY, 'SANG_TOTAL', 450),   -- Amine : don récent -> pas encore éligible
 (1, 1, CURDATE() - INTERVAL 120 DAY, 'SANG_TOTAL', 450),
 (2, 4, CURDATE() - INTERVAL 90  DAY, 'SANG_TOTAL', 400),   -- Mariem : éligible
 (3, 2, CURDATE() - INTERVAL 10  DAY, 'PLASMA',     600),
 (3, 2, CURDATE() - INTERVAL 30  DAY, 'SANG_TOTAL', 450),
 (4, 1, CURDATE() - INTERVAL 15  DAY, 'SANG_TOTAL', 400),
 (5, 1, CURDATE() - INTERVAL 2   DAY, 'PLAQUETTES', 300),
 (5, 1, CURDATE() - INTERVAL 200 DAY, 'SANG_TOTAL', 450),
 (8, 2, CURDATE() - INTERVAL 35  DAY, 'SANG_TOTAL', 400),
 (9, 4, CURDATE() - INTERVAL 70  DAY, 'SANG_TOTAL', 450),   -- Walid : O-, éligible
 (10, 3, CURDATE() - INTERVAL 5  DAY, 'SANG_TOTAL', 400);

INSERT INTO demande_urgente (hopital, ville, groupe_sanguin, nb_poches, niveau, date_demande, statut) VALUES
 ('CHU Habib Bourguiba',  'Sfax',   'O-',  4, 'CRITIQUE', CURDATE(),                     'OUVERTE'),
 ('CHU Hédi Chaker',      'Sfax',   'A+',  2, 'HAUTE',    CURDATE() - INTERVAL 1 DAY,    'OUVERTE'),
 ('Hôpital Charles Nicolle', 'Tunis', 'B+', 3, 'NORMALE', CURDATE() - INTERVAL 3 DAY,    'OUVERTE'),
 ('CHU Sahloul',          'Sousse', 'AB-', 1, 'HAUTE',    CURDATE() - INTERVAL 10 DAY,   'SATISFAITE');
