package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Affiche la page de contact et coordonnées de l'Hôtel ATLAS.
 */
public class ContactCommande implements Commande {
    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        return "contact";
    }
}
