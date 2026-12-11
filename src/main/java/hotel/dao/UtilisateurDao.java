package hotel.dao;

import hotel.model.Utilisateur;

import java.util.Optional;

public interface UtilisateurDao extends CrudDao<Utilisateur> {
    Optional<Utilisateur> findByEmail(String email);
}