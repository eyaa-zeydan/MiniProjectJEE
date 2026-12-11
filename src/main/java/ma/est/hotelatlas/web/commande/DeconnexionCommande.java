package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Déconnecte l'utilisateur courant en POST et redirige vers l'accueil.
 */
public class DeconnexionCommande implements Commande {
    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        req.getSession(true).setAttribute("succes", "Vous avez été déconnecté avec succès.");
        return "redirect:/app/accueil";
    }
}
