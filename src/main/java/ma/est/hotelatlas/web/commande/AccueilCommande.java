package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Affiche la page d'accueil de l'Hôtel ATLAS.
 */
public class AccueilCommande implements Commande {
    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        return "accueil";
    }
}
