package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.est.hotelatlas.modele.Utilisateur;
import ma.est.hotelatlas.service.AuthService;
import ma.est.hotelatlas.service.ValidationException;

/**
 * Gère l'affichage du formulaire de connexion et l'authentification des utilisateurs.
 */
public class ConnexionCommande implements Commande {
    private final AuthService authService;

    public ConnexionCommande(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        if ("GET".equalsIgnoreCase(req.getMethod())) {
            return "connexion";
        }

        String email = req.getParameter("email");
        String motDePasse = req.getParameter("motDePasse");
        try {
            Utilisateur utilisateur = authService.connecter(email, motDePasse);
            HttpSession ancienne = req.getSession(false);
            if (ancienne != null) {
                ancienne.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("utilisateur", utilisateur);
            session.setAttribute("succes", "Bienvenue " + utilisateur.getPrenom() + ", vous êtes connecté.");
            return "redirect:/app/accueil";
        } catch (ValidationException e) {
            req.setAttribute("erreurs", e.getErreurs());
            req.setAttribute("emailSaisi", email);
            return "connexion";
        }
    }
}
