package ma.est.hotelatlas.service;

import java.util.List;
import ma.est.hotelatlas.modele.Utilisateur;

/**
 * Contrat de gestion de l'authentification et des comptes clients.
 */
public interface AuthService {
    Utilisateur connecter(String email, String motDePasse);

    Utilisateur inscrire(String nom, String prenom, String email, String telephone,
                         String motDePasse, String confirmation);

    List<Utilisateur> listerClients();
}
