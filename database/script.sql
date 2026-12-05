-- =====================================================================
-- Réservation de circuits d'écotourisme (Thème 20) - Script SQL MySQL
-- Crée la base, les tables, puis insère des données de démonstration.
--
-- ATTENTION : ce script SUPPRIME puis recrée la base « ecotourisme ».
-- Utilisation : phpMyAdmin > onglet SQL (ou onglet Importer), ou en ligne de commande :
--     mysql -u root < database/script.sql
-- Ensuite, lancer l'application normalement (mêmes noms de tables que ceux d'Hibernate).
--
-- Comptes de test (mots de passe chiffrés en BCrypt) :
--   admin / admin123      agent / agent123
--   guide1, guide2 / guide123      client1, client2 / client123
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS ecotourisme;
CREATE DATABASE ecotourisme CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecotourisme;

-- ---------------------------------------------------------------------
-- Tables (conventions : tables et colonnes en snake_case)
-- ---------------------------------------------------------------------
CREATE TABLE guide (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nom VARCHAR(255) NOT NULL,
  prenom VARCHAR(255) NOT NULL,
  telephone VARCHAR(255),
  PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE utilisateur (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(255) NOT NULL,
  password VARCHAR(255) NOT NULL,
  nom VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,             -- ADMIN, AGENT, GUIDE, CLIENT
  guide_id BIGINT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_utilisateur_username (username),
  UNIQUE KEY uk_utilisateur_guide (guide_id),
  CONSTRAINT fk_utilisateur_guide FOREIGN KEY (guide_id) REFERENCES guide (id)
) ENGINE=InnoDB;

CREATE TABLE circuit (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nom VARCHAR(255) NOT NULL,
  description VARCHAR(1000),
  duree_jours INT NOT NULL,
  parc VARCHAR(20) NOT NULL,             -- LOANGO, LOPE, IVINDO
  capacite_max INT NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE tarif (
  id BIGINT NOT NULL AUTO_INCREMENT,
  circuit_id BIGINT NOT NULL,
  categorie VARCHAR(20) NOT NULL,        -- RESIDENT, NON_RESIDENT
  prix DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_tarif_circuit_categorie (circuit_id, categorie),
  CONSTRAINT fk_tarif_circuit FOREIGN KEY (circuit_id) REFERENCES circuit (id)
) ENGINE=InnoDB;

CREATE TABLE depart (
  id BIGINT NOT NULL AUTO_INCREMENT,
  circuit_id BIGINT NOT NULL,
  date_debut DATE NOT NULL,
  date_fin DATE NOT NULL,
  capacite INT NOT NULL,
  guide_id BIGINT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_depart_circuit FOREIGN KEY (circuit_id) REFERENCES circuit (id),
  CONSTRAINT fk_depart_guide FOREIGN KEY (guide_id) REFERENCES guide (id)
) ENGINE=InnoDB;

CREATE TABLE reservation (
  id BIGINT NOT NULL AUTO_INCREMENT,
  client_id BIGINT NOT NULL,
  depart_id BIGINT NOT NULL,
  date_reservation DATETIME(6),
  montant_total DECIMAL(12,2),
  acompte DECIMAL(12,2),
  acompte_paye BIT NOT NULL,
  statut VARCHAR(20) NOT NULL,           -- EN_ATTENTE, CONFIRMEE, ANNULEE
  PRIMARY KEY (id),
  CONSTRAINT fk_reservation_client FOREIGN KEY (client_id) REFERENCES utilisateur (id),
  CONSTRAINT fk_reservation_depart FOREIGN KEY (depart_id) REFERENCES depart (id)
) ENGINE=InnoDB;

CREATE TABLE participant (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nom VARCHAR(255) NOT NULL,
  prenom VARCHAR(255) NOT NULL,
  resident BIT NOT NULL,
  prix_applique DECIMAL(12,2),
  reservation_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_participant_reservation FOREIGN KEY (reservation_id) REFERENCES reservation (id)
) ENGINE=InnoDB;

CREATE TABLE avis (
  id BIGINT NOT NULL AUTO_INCREMENT,
  reservation_id BIGINT NOT NULL,
  note INT NOT NULL,
  commentaire VARCHAR(1000),
  date_avis DATE,
  PRIMARY KEY (id),
  UNIQUE KEY uk_avis_reservation (reservation_id),
  CONSTRAINT fk_avis_reservation FOREIGN KEY (reservation_id) REFERENCES reservation (id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Données de démonstration
-- ---------------------------------------------------------------------
INSERT INTO guide (id, nom, prenom, telephone) VALUES
  (1, 'Ndong',   'Pierre',   '+241 060 00 00 01'),
  (2, 'Mboumba', 'Sandrine', '+241 060 00 00 02');

INSERT INTO utilisateur (id, username, password, nom, role, guide_id) VALUES
  (1, 'admin',   '$2b$10$QkjVdMJ9XIvQvjYvLdrVa.qn0MwZrWtrz2ZeCrCvg1KgQssk8y9By',  'Administrateur',    'ADMIN',  NULL),
  (2, 'agent',   '$2b$10$7vU6SZi6ApMJkprimbyYTufRp0kHbIgSQDb0lMC5ZWXbcIlFIKL/.',  'Agent de l''agence', 'AGENT',  NULL),
  (3, 'guide1',  '$2b$10$gnNbEIiu64sNKQM6wSR0EObH/m.jRi.yQe0f5cNxKz2pYxwxazdSC',  'Pierre Ndong',      'GUIDE',  1),
  (4, 'guide2',  '$2b$10$gnNbEIiu64sNKQM6wSR0EObH/m.jRi.yQe0f5cNxKz2pYxwxazdSC',  'Sandrine Mboumba',  'GUIDE',  2),
  (5, 'client1', '$2b$10$trni23.80GuVGhXftL.Re.qqJfHTtrFU6aSMFs/ZXqY8DZ7zgKRai', 'Marie Obame',       'CLIENT', NULL),
  (6, 'client2', '$2b$10$trni23.80GuVGhXftL.Re.qqJfHTtrFU6aSMFs/ZXqY8DZ7zgKRai', 'Jean Ondo',         'CLIENT', NULL);

INSERT INTO circuit (id, nom, description, duree_jours, parc, capacite_max) VALUES
  (1, 'Loango : lagune et plage',
      'Safari en pirogue sur la lagune, observation des hippopotames de mer et des éléphants sur la plage.',
      3, 'LOANGO', 12),
  (2, 'Lopé : savane et forêt',
      'Randonnées en savane, observation des mandrills et visite des sites archéologiques.',
      4, 'LOPE', 10),
  (3, 'Ivindo : chutes et forêt primaire',
      'Expédition vers les chutes de Kongou et immersion en forêt primaire.',
      5, 'IVINDO', 8);

INSERT INTO tarif (circuit_id, categorie, prix) VALUES
  (1, 'RESIDENT',  35000.00), (1, 'NON_RESIDENT',  90000.00),
  (2, 'RESIDENT',  45000.00), (2, 'NON_RESIDENT', 120000.00),
  (3, 'RESIDENT',  50000.00), (3, 'NON_RESIDENT', 150000.00);

-- Dates relatives à aujourd'hui : date_fin = date_debut + durée du circuit - 1 jour
INSERT INTO depart (id, circuit_id, date_debut, date_fin, capacite, guide_id) VALUES
  (1, 1, CURDATE() + INTERVAL 21 DAY, CURDATE() + INTERVAL 23 DAY, 12, 1),
  (2, 1, CURDATE() + INTERVAL 60 DAY, CURDATE() + INTERVAL 62 DAY, 12, NULL),
  (3, 2, CURDATE() + INTERVAL 35 DAY, CURDATE() + INTERVAL 38 DAY, 10, 2),
  (4, 2, CURDATE() + INTERVAL 90 DAY, CURDATE() + INTERVAL 93 DAY, 10, NULL),
  (5, 3, CURDATE() + INTERVAL 45 DAY, CURDATE() + INTERVAL 49 DAY,  8, 1),
  (6, 2, CURDATE() - INTERVAL 15 DAY, CURDATE() - INTERVAL 12 DAY, 10, 2);   -- départ déjà terminé

-- Réservation sur le départ terminé : permet de tester l'avis (F7, règle R3) avec client1
INSERT INTO reservation (id, client_id, depart_id, date_reservation, montant_total, acompte, acompte_paye, statut) VALUES
  (1, 5, 6, NOW() - INTERVAL 40 DAY, 165000.00, 49500.00, 1, 'CONFIRMEE');

INSERT INTO participant (nom, prenom, resident, prix_applique, reservation_id) VALUES
  ('Obame', 'Marie', 1,  45000.00, 1),
  ('Obame', 'Paul',  0, 120000.00, 1);
