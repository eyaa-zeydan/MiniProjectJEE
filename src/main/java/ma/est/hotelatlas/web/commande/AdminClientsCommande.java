package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.hotelatlas.service.AuthService;

/**
 * Affiche la liste des clients inscrits dans l'espace administrateur.
 */
public class AdminClientsCommande implements Commande {
    private final AuthService authService;

    public AdminClientsCommande(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        req.setAttribute("clients", authService.listerClients());
        return "admin-clients";
    }
}
