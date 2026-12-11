package ma.est.hotelatlas.dao;

import java.util.List;
import java.util.Optional;
import ma.est.hotelatlas.modele.Utilisateur;

/**
 * Contrat d'accès aux données des utilisateurs.
 */
public interface UtilisateurDao {
    Optional<Utilisateur> trouverParEmail(String email);

    Optional<Utilisateur> trouverParId(int id);

    List<Utilisateur> listerClients();

    int creer(Utilisateur utilisateur);
}
