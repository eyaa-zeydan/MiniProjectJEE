-- ============================================================================
-- HÔTEL ATLAS — Jeu de données de démonstration (data.sql)
-- Au moins 10 lignes par table principale, données réalistes en français.
-- ============================================================================

USE hotel_atlas;

-- 1. Types de chambres
INSERT INTO type_chambre (libelle, description) VALUES
('Simple', 'Chambre raffinée idéale pour un voyageur individuel ou un séjour d''affaires.'),
('Double', 'Chambre spacieuse avec lit King Size ou lits jumeaux dans une atmosphère apaisante.'),
('Suite', 'Suite d''exception offrant un salon privé, vue dégagée et prestations haut de gamme.'),


-- 2. Chambres (10 chambres avec photographies Unsplash)
INSERT INTO chambre (numero, type_id, description, prix_nuit, capacite, image_url, disponible) VALUES
('101', 1, 'Chambre Simple Sables Doux avec lit Queen Size, bureau en bois de cèdre, salle de douche en marbre beige et vue sur les jardins.', 650.00, 1, 'https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=900&q=80', TRUE),
('102', 1, 'Chambre Simple Lumière d''Atlas dotée d''une literie premium, coin lecture chaleureux, Wi-Fi fibre et plateau d''accueil marocain.', 690.00, 1, 'https://images.unsplash.com/photo-1611892440504-42a792e24d32?auto=format&fit=crop&w=900&q=80', TRUE),
('201', 2, 'Chambre Double Oasis Crème avec lit King Size, balcon privatif donnant sur la piscine et baignoire îlot.', 920.00, 2, 'https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=900&q=80', TRUE),
('202', 2, 'Chambre Double Harmonie Dorée avec deux lits jumeaux confortables, décoration artisanale berbère et climatisation silencieuse.', 890.00, 2, 'https://images.unsplash.com/photo-1566665797739-1674de7a421a?auto=format&fit=crop&w=900&q=80', TRUE),
('203', 2, 'Chambre Double Prestige Terrasse offrant un espace salon lumineux, dressing et vue panoramique sur la ville.', 980.00, 2, 'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=900&q=80', TRUE),
('204', 2, 'Chambre Double Patio Secret au calme absolu, ornée de tadelakt beige et équipée d''une machine espresso.', 940.00, 2, 'https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=900&q=80', TRUE),
('301', 3, 'Suite Junior Cèdre & Or de 52 m² comprenant un salon séparé, terrasse ensoleillée et accès privilégié au Spa.', 1550.00, 3, 'https://images.unsplash.com/photo-1578683010236-d716f9a3f461?auto=format&fit=crop&w=900&q=80', TRUE),
('302', 3, 'Suite Ambassadeur Atlas de 65 m² avec baignoire jacuzzi, cheminée décorative et service de majordome.', 1850.00, 3, 'https://images.unsplash.com/photo-1591088398332-8a7791972843?auto=format&fit=crop&w=900&q=80', TRUE),
('401', 4, 'Suite Familiale Les Oliviers réunissant deux chambres communicantes, un grand salon et deux salles de bain complètes.', 1950.00, 4, 'https://images.unsplash.com/photo-1596394516093-501ba68a0ba6?auto=format&fit=crop&w=900&q=80', TRUE),
('501', 4, 'Suite Familiale Royale Panoramique de 90 m² située au dernier étage avec vaste terrasse privée et salon de réception.', 2450.00, 5, 'https://images.unsplash.com/photo-1540518614846-7eded433c457?auto=format&fit=crop&w=900&q=80', TRUE);

-- 3. Utilisateurs (10 comptes ; mots de passe hachés PBKDF2WithHmacSHA256)
-- Comptes de démonstration :
--   Admin  : admin@hotelatlas.com / admin123
--   Client : client@test.com      / client123
INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, telephone, role) VALUES
('Benjelloun', 'Karim', 'admin@hotelatlas.com', '65000$zAxny/meUa2rRetzVmsqhw==$B9NZVrfxLn+hFuM/3rbV/FEXlmoWUevMmfs/5LtG30s=', '0661001122', 'admin'),
('Alami', 'Salma', 'client@test.com', '65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=', '0662334455', 'client'),
('El Idrissi', 'Youssef', 'youssef.idrissi@exemple.ma', '65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=', '0663123456', 'client'),
('Berrada', 'Nadia', 'nadia.berrada@exemple.ma', '65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=', '0664234567', 'client'),
('Tazi', 'Omar', 'omar.tazi@exemple.ma', '65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=', '0665345678', 'client'),
('Chraibi', 'Kenza', 'kenza.chraibi@exemple.ma', '65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=', '0666456789', 'client'),
('Fassi', 'Mehdi', 'mehdi.fassi@exemple.ma', '65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=', '0667567890', 'client'),
('Lahlou', 'Imane', 'imane.lahlou@exemple.ma', '65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=', '0668678901', 'client'),
('Naciri', 'Hamza', 'hamza.naciri@exemple.ma', '65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=', '0669789012', 'client'),
('Bennani', 'Zineb', 'zineb.bennani@exemple.ma', '65000$XPa+odlZt7KFX2KMZ4Eyng==$+QtfHd5XngoyX/xjlJjxsAvuG2Sv2E24e1Bf1Ku/s4E=', '0670890123', 'client');

-- 4. Services de l'hôtel (6 services)
INSERT INTO service_hotel (nom, description, prix, image_url) VALUES
('Spa & Hammam Royal', 'Rituel traditionnel au savon noir, gommage à l''eucalyptus et massage relaxant aux huiles d''argan bio.', 450.00, 'https://images.unsplash.com/photo-1544161515-4ab6ce6db874?auto=format&fit=crop&w=900&q=80'),
('Restaurant Gastronomique L''Olivier', 'Dîner dégustation en trois services mêlant cuisine marocaine raffinée et inspirations méditerranéennes.', 380.00, 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=900&q=80'),
('Piscine Chauffée & Solarium', 'Accès privé aux lits baldaquins au bord de notre piscine chauffée à 28°C avec service de rafraîchissements.', 200.00, 'https://images.unsplash.com/photo-1571896349842-33c89424de2d?auto=format&fit=crop&w=900&q=80'),
('Petit-Déjeuner Marocain Royal', 'Assortiment artisanal de msemen, baghrir, jus frais pressés, miel de montagne et viennoiseries chaudes.', 160.00, 'https://images.unsplash.com/photo-1533089860892-a7c6f0a88666?auto=format&fit=crop&w=900&q=80'),
('Navette Aéroport Privée', 'Transfert aller-retour en berline climatisée avec chauffeur dédié et accueil personnalisé à l''arrivée.', 300.00, 'https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?auto=format&fit=crop&w=900&q=80'),
('Conciergerie & Pressing Express', 'Préparation de votre garde-robe en 3 heures et organisation sur mesure de vos excursions locales.', 150.00, 'https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=900&q=80');

-- 5. Réservations (10 lignes réalistes sans chevauchement actif sur une même chambre)
INSERT INTO reservation (utilisateur_id, chambre_id, date_arrivee, date_depart, nb_personnes, prix_total, statut, commentaire) VALUES
(2, 3, '2026-12-15', '2026-12-18', 2, 3210.00, 'confirmee', 'Arrivée prévue vers 15h, chambre côté jardin souhaitée.'),
(2, 7, '2027-01-10', '2027-01-13', 2, 4810.00, 'en_attente', 'Séjour anniversaire avec accès Spa.'),
(3, 1, '2026-12-14', '2026-12-16', 1, 1460.00, 'confirmee', 'Voyage professionnel, facture demandée.'),
(4, 4, '2026-12-20', '2026-12-23', 2, 2870.00, 'confirmee', 'Lits jumeaux souhaités.'),
(5, 5, '2026-12-18', '2026-12-21', 2, 2940.00, 'annulee', 'Changement de programme.'),
(6, 5, '2026-12-19', '2026-12-22', 2, 3240.00, 'confirmee', 'Transfert aéroport requis.'),
(7, 8, '2026-12-28', '2027-01-01', 2, 7850.00, 'confirmee', 'Réveillon du Nouvel An.'),
(8, 9, '2026-12-22', '2026-12-26', 4, 7960.00, 'en_attente', 'Famille avec deux enfants.'),
(9, 2, '2026-12-27', '2026-12-29', 1, 1380.00, 'confirmee', 'Arrivée tardive après 21h.'),
(10, 10, '2027-01-02', '2027-01-05', 4, 7800.00, 'en_attente', 'Suite panoramique avec dîner gastronomique.');

-- 6. Services associés aux réservations
INSERT INTO reservation_service (reservation_id, service_id) VALUES
(1, 1),
(2, 4),
(3, 4),
(4, 3),
(6, 5),
(7, 1),
(8, 4),
(10, 1);
