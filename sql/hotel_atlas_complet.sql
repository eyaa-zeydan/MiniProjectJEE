-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: hotel_atlas
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `hotel_atlas`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `hotel_atlas` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;

USE `hotel_atlas`;

--
-- Table structure for table `chambre`
--

DROP TABLE IF EXISTS `chambre`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `chambre` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `numero` varchar(10) NOT NULL,
  `type_id` int(11) NOT NULL,
  `description` text NOT NULL,
  `prix_nuit` decimal(10,2) NOT NULL,
  `capacite` tinyint(4) NOT NULL,
  `image_url` varchar(255) NOT NULL,
  `disponible` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `numero` (`numero`),
  KEY `fk_chambre_type` (`type_id`),
  CONSTRAINT `fk_chambre_type` FOREIGN KEY (`type_id`) REFERENCES `type_chambre` (`id`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chambre`
--

LOCK TABLES `chambre` WRITE;
/*!40000 ALTER TABLE `chambre` DISABLE KEYS */;
INSERT INTO `chambre` VALUES (1,'101',1,'Chambre Simple Sables Doux avec lit Queen Size, bureau en bois de cèdre, salle de douche en marbre beige et vue sur les jardins.',650.00,1,'https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=900&q=80',1),(2,'102',1,'Chambre Simple Lumière d\'Atlas dotée d\'une literie premium, coin lecture chaleureux, Wi-Fi fibre et plateau d\'accueil marocain.',690.00,1,'https://images.unsplash.com/photo-1611892440504-42a792e24d32?auto=format&fit=crop&w=900&q=80',1),(3,'201',2,'Chambre Double Oasis Crème avec lit King Size, balcon privatif donnant sur la piscine et baignoire îlot.',920.00,2,'https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=900&q=80',1),(4,'202',2,'Chambre Double Harmonie Dorée avec deux lits jumeaux confortables, décoration artisanale berbère et climatisation silencieuse.',890.00,2,'https://images.unsplash.com/photo-1566665797739-1674de7a421a?auto=format&fit=crop&w=900&q=80',1),(5,'203',2,'Chambre Double Prestige Terrasse offrant un espace salon lumineux, dressing et vue panoramique sur la ville.',980.00,2,'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=900&q=80',1),(6,'204',2,'Chambre Double Patio Secret au calme absolu, ornée de tadelakt beige et équipée d\'une machine espresso.',940.00,2,'https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=900&q=80',1),(7,'301',3,'Suite Junior Cèdre & Or de 52 m² comprenant un salon séparé, terrasse ensoleillée et accès privilégié au Spa.',1550.00,3,'https://images.unsplash.com/photo-1578683010236-d716f9a3f461?auto=format&fit=crop&w=900&q=80',1),(8,'302',3,'Suite Ambassadeur Atlas de 65 m² avec baignoire jacuzzi, cheminée décorative et service de majordome.',1850.00,3,'https://images.unsplash.com/photo-1591088398332-8a7791972843?auto=format&fit=crop&w=900&q=80',1),(9,'401',4,'Suite Familiale Les Oliviers réunissant deux chambres communicantes, un grand salon et deux salles de bain complètes.',1950.00,4,'https://images.unsplash.com/photo-1596394516093-501ba68a0ba6?auto=format&fit=crop&w=900&q=80',1),(10,'501',4,'Suite Familiale Royale Panoramique de 90 m² située au dernier étage avec vaste terrasse privée et salon de réception.',2450.00,5,'https://images.unsplash.com/photo-1540518614846-7eded433c457?auto=format&fit=crop&w=900&q=80',1);
/*!40000 ALTER TABLE `chambre` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reservation`
--

DROP TABLE IF EXISTS `reservation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `reservation` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `utilisateur_id` int(11) NOT NULL,
  `chambre_id` int(11) NOT NULL,
  `date_arrivee` date NOT NULL,
  `date_depart` date NOT NULL,
  `nb_personnes` tinyint(4) NOT NULL,
  `prix_total` decimal(10,2) NOT NULL,
  `statut` enum('en_attente','confirmee','annulee') NOT NULL DEFAULT 'en_attente',
  `commentaire` varchar(255) DEFAULT NULL,
  `date_reservation` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `fk_reservation_utilisateur` (`utilisateur_id`),
  KEY `fk_reservation_chambre` (`chambre_id`),
  CONSTRAINT `fk_reservation_chambre` FOREIGN KEY (`chambre_id`) REFERENCES `chambre` (`id`) ON UPDATE CASCADE,
  CONSTRAINT `fk_reservation_utilisateur` FOREIGN KEY (`utilisateur_id`) REFERENCES `utilisateur` (`id`) ON UPDATE CASCADE,
  CONSTRAINT `chk_dates_reservation` CHECK (`date_depart` > `date_arrivee`),
  CONSTRAINT `chk_nb_personnes` CHECK (`nb_personnes` > 0)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reservation`
--

LOCK TABLES `reservation` WRITE;
/*!40000 ALTER TABLE `reservation` DISABLE KEYS */;
INSERT INTO `reservation` VALUES (1,2,3,'2026-12-15','2026-12-18',2,3210.00,'confirmee','Arrivée prévue vers 15h, chambre côté jardin souhaitée.','2026-12-11 00:09:02'),(2,2,7,'2027-01-10','2027-01-13',2,4810.00,'en_attente','Séjour anniversaire avec accès Spa.','2026-12-11 00:09:02'),(3,3,1,'2026-12-14','2026-12-16',1,1460.00,'confirmee','Voyage professionnel, facture demandée.','2026-12-11 00:09:02'),(4,4,4,'2026-12-20','2026-12-23',2,2870.00,'confirmee','Lits jumeaux souhaités.','2026-12-11 00:09:02'),(5,5,5,'2026-12-18','2026-12-21',2,2940.00,'annulee','Changement de programme.','2026-12-11 00:09:02'),(6,6,5,'2026-12-19','2026-12-22',2,3240.00,'confirmee','Transfert aéroport requis.','2026-12-11 00:09:02'),(7,7,8,'2026-12-28','2027-01-01',2,7850.00,'confirmee','Réveillon du Nouvel An.','2026-12-11 00:09:02'),(8,8,9,'2026-12-22','2026-12-26',4,7960.00,'en_attente','Famille avec deux enfants.','2026-12-11 00:09:02'),(9,9,2,'2026-12-27','2026-12-29',1,1380.00,'confirmee','Arrivée tardive après 21h.','2026-12-11 00:09:02'),(10,10,10,'2027-01-02','2027-01-05',4,7800.00,'en_attente','Suite panoramique avec dîner gastronomique.','2026-12-11 00:09:02');
/*!40000 ALTER TABLE `reservation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reservation_service`
--

DROP TABLE IF EXISTS `reservation_service`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `reservation_service` (
  `reservation_id` int(11) NOT NULL,
  `service_id` int(11) NOT NULL,
  PRIMARY KEY (`reservation_id`,`service_id`),
  KEY `fk_rs_service` (`service_id`),
  CONSTRAINT `fk_rs_reservation` FOREIGN KEY (`reservation_id`) REFERENCES `reservation` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_rs_service` FOREIGN KEY (`service_id`) REFERENCES `service_hotel` (`id`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reservation_service`
--

LOCK TABLES `reservation_service` WRITE;
/*!40000 ALTER TABLE `reservation_service` DISABLE KEYS */;
INSERT INTO `reservation_service` VALUES (1,1),(2,4),(3,4),(4,3),(6,5),(7,1),(8,4),(10,1);
/*!40000 ALTER TABLE `reservation_service` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `service_hotel`
--

DROP TABLE IF EXISTS `service_hotel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `service_hotel` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nom` varchar(100) NOT NULL,
  `description` text NOT NULL,
  `prix` decimal(10,2) NOT NULL,
  `image_url` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `nom` (`nom`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `service_hotel`
--

LOCK TABLES `service_hotel` WRITE;
/*!40000 ALTER TABLE `service_hotel` DISABLE KEYS */;
INSERT INTO `service_hotel` VALUES (1,'Spa & Hammam Royal','Rituel traditionnel au savon noir, gommage à l\'eucalyptus et massage relaxant aux huiles d\'argan bio.',450.00,'https://images.unsplash.com/photo-1544161515-4ab6ce6db874?auto=format&fit=crop&w=900&q=80'),(2,'Restaurant Gastronomique L\'Olivier','Dîner dégustation en trois services mêlant cuisine marocaine raffinée et inspirations méditerranéennes.',380.00,'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=900&q=80'),(3,'Piscine Chauffée & Solarium','Accès privé aux lits baldaquins au bord de notre piscine chauffée à 28°C avec service de rafraîchissements.',200.00,'https://images.unsplash.com/photo-1571896349842-33c89424de2d?auto=format&fit=crop&w=900&q=80'),(4,'Petit-Déjeuner Marocain Royal','Assortiment artisanal de msemen, baghrir, jus frais pressés, miel de montagne et viennoiseries chaudes.',160.00,'https://images.unsplash.com/photo-1533089860892-a7c6f0a88666?auto=format&fit=crop&w=900&q=80'),(5,'Navette Aéroport Privée','Transfert aller-retour en berline climatisée avec chauffeur dédié et accueil personnalisé à l\'arrivée.',300.00,'https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?auto=format&fit=crop&w=900&q=80'),(6,'Conciergerie & Pressing Express','Préparation de votre garde-robe en 3 heures et organisation sur mesure de vos excursions locales.',150.00,'https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=900&q=80');
/*!40000 ALTER TABLE `service_hotel` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `type_chambre`
--

DROP TABLE IF EXISTS `type_chambre`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `type_chambre` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `libelle` varchar(50) NOT NULL,
  `description` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `libelle` (`libelle`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `type_chambre`
--

LOCK TABLES `type_chambre` WRITE;
/*!40000 ALTER TABLE `type_chambre` DISABLE KEYS */;
INSERT INTO `type_chambre` VALUES (1,'Simple','Chambre raffinée idéale pour un voyageur individuel ou un séjour d\'affaires.'),(2,'Double','Chambre spacieuse avec lit King Size ou lits jumeaux dans une atmosphère apaisante.'),(3,'Suite','Suite d\'exception offrant un salon privé, vue dégagée et prestations haut de gamme.'),(4,'Familiale','Grand espace communicant conçu pour le confort des familles et des groupes.');
/*!40000 ALTER TABLE `type_chambre` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `utilisateur`
--

DROP TABLE IF EXISTS `utilisateur`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `utilisateur` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nom` varchar(100) NOT NULL,
  `prenom` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `mot_de_passe` varchar(255) NOT NULL,
  `telephone` varchar(20) NOT NULL,
  `role` enum('client','admin') NOT NULL DEFAULT 'client',
  `date_inscription` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `utilisateur`
--

LOCK TABLES `utilisateur` WRITE;
/*!40000 ALTER TABLE `utilisateur` DISABLE KEYS */;
INSERT INTO `utilisateur` VALUES (1,'Benjelloun','Karim','admin@hotelatlas.com','65000$zAxny/meUa2rRetzVmsqhw==$B9NZVrfxLn+hFuM/3rbV/FEXlmoWUevMmfs/5LtG30s=','0661001122','admin','2026-12-11 00:09:02'),(2,'Alami','Salma','client@test.com','65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=','0662334455','client','2026-12-11 00:09:02'),(3,'El Idrissi','Youssef','youssef.idrissi@exemple.ma','65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=','0663123456','client','2026-12-11 00:09:02'),(4,'Berrada','Nadia','nadia.berrada@exemple.ma','65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=','0664234567','client','2026-12-11 00:09:02'),(5,'Tazi','Omar','omar.tazi@exemple.ma','65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=','0665345678','client','2026-12-11 00:09:02'),(6,'Chraibi','Kenza','kenza.chraibi@exemple.ma','65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=','0666456789','client','2026-12-11 00:09:02'),(7,'Fassi','Mehdi','mehdi.fassi@exemple.ma','65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=','0667567890','client','2026-12-11 00:09:02'),(8,'Lahlou','Imane','imane.lahlou@exemple.ma','65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=','0668678901','client','2026-12-11 00:09:02'),(9,'Naciri','Hamza','hamza.naciri@exemple.ma','65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=','0669789012','client','2026-12-11 00:09:02'),(10,'Bennani','Zineb','zineb.bennani@exemple.ma','65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=','0670890123','client','2026-12-11 00:09:02'),(12,'ZAYDAN','EYA','ayuusha62@gmail.com','65000$zoWZegheaOL63AbkrdiWEA==$qrnRWxgQRRHNqJa/TUdHgYsrYpmDUqTEBoIlavVFNLo=','0787663093','client','2026-12-11 13:59:15');
/*!40000 ALTER TABLE `utilisateur` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-11 14:41:52
