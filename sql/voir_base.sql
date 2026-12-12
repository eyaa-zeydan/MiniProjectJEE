USE hotel_atlas;

-- Afficher toutes les tables de la base hotel_atlas
SHOW TABLES;

-- Afficher les utilisateurs enregistrés (clients et administrateur)
SELECT id, nom, prenom, email, telephone, role, date_inscription
FROM utilisateur
ORDER BY id DESC;
