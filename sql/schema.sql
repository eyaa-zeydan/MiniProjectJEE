-- ============================================================================
-- HÔTEL ATLAS — Script de création de la base de données (schema.sql)
-- SGBD : MySQL 8 / MariaDB (UTF-8)
-- Exécuter schema.sql en premier, puis data.sql.
-- ============================================================================

DROP DATABASE IF EXISTS hotel_atlas;
CREATE DATABASE hotel_atlas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hotel_atlas;

-- 1. Catégories / Types de chambres (relation 1-N avec chambre)
CREATE TABLE type_chambre (
    id INT AUTO_INCREMENT PRIMARY KEY,
    libelle VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

-- 2. Chambres de l'hôtel
CREATE TABLE chambre (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numero VARCHAR(10) NOT NULL UNIQUE,
    type_id INT NOT NULL,
    description TEXT NOT NULL,
    prix_nuit DECIMAL(10,2) NOT NULL,
    capacite TINYINT NOT NULL,
    image_url VARCHAR(255) NOT NULL,
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_chambre_type FOREIGN KEY (type_id) REFERENCES type_chambre (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 3. Utilisateurs (clients et administrateurs)
CREATE TABLE utilisateur (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    telephone VARCHAR(20) NOT NULL,
    role ENUM('client', 'admin') NOT NULL DEFAULT 'client',
    date_inscription TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 4. Services complémentaires proposés par l'hôtel
CREATE TABLE service_hotel (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL UNIQUE,
    description TEXT NOT NULL,
    prix DECIMAL(10,2) NOT NULL,
    image_url VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

-- 5. Réservations
CREATE TABLE reservation (
    id INT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id INT NOT NULL,
    chambre_id INT NOT NULL,
    date_arrivee DATE NOT NULL,
    date_depart DATE NOT NULL,
    nb_personnes TINYINT NOT NULL,
    prix_total DECIMAL(10,2) NOT NULL,
    statut ENUM('en_attente', 'confirmee', 'annulee') NOT NULL DEFAULT 'en_attente',
    commentaire VARCHAR(255),
    date_reservation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reservation_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_reservation_chambre FOREIGN KEY (chambre_id) REFERENCES chambre (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_dates_reservation CHECK (date_depart > date_arrivee),
    CONSTRAINT chk_nb_personnes CHECK (nb_personnes > 0)
) ENGINE=InnoDB;

-- 6. Association N-N entre réservations et services choisis (écrite en transaction)
CREATE TABLE reservation_service (
    reservation_id INT NOT NULL,
    service_id INT NOT NULL,
    PRIMARY KEY (reservation_id, service_id),
    CONSTRAINT fk_rs_reservation FOREIGN KEY (reservation_id) REFERENCES reservation (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_rs_service FOREIGN KEY (service_id) REFERENCES service_hotel (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Compte MySQL dédié à l'application (jamais root)
DROP USER IF EXISTS 'hotel_atlas_app'@'localhost';
CREATE USER 'hotel_atlas_app'@'localhost' IDENTIFIED BY 'AtlasHotel2026!';
GRANT SELECT, INSERT, UPDATE, DELETE ON hotel_atlas.* TO 'hotel_atlas_app'@'localhost';
FLUSH PRIVILEGES;
