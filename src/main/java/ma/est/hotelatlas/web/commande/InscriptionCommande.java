package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.hotelatlas.service.AuthService;
import ma.est.hotelatlas.service.ValidationException;

/**
 * Gère l'inscription d'un nouveau client avec validation serveur et redirection PRG.
 */
public class InscriptionCommande implements Commande {
    private final AuthService authService;

    public InscriptionCommande(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        if ("GET".equalsIgnoreCase(req.getMethod())) {
            return "inscription";
        }

        String nom = req.getParameter("nom");
        String prenom = req.getParameter("prenom");
        String email = req.getParameter("email");
        String telephone = req.getParameter("telephone");
        String motDePasse = req.getParameter("motDePasse");
        String confirmation = req.getParameter("confirmation");

        try {
            authService.inscrire(nom, prenom, email, telephone, motDePasse, confirmation);
            req.getSession(true).setAttribute("succes",
                    "Votre compte a été créé avec succès. Vous pouvez maintenant vous connecter.");
            return "redirect:/app/connexion";
        } catch (ValidationException e) {
            req.setAttribute("erreurs", e.getErreurs());
            req.setAttribute("nomSaisi", nom);
            req.setAttribute("prenomSaisi", prenom);
            req.setAttribute("emailSaisi", email);
            req.setAttribute("telephoneSaisi", telephone);
            return "inscription";
        }
    }
}
