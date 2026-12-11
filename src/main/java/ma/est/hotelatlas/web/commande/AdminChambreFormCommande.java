package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.hotelatlas.modele.Chambre;
import ma.est.hotelatlas.service.ChambreService;

/**
 * Affiche le formulaire de création ou de modification d'une chambre.
 */
public class AdminChambreFormCommande implements Commande {
    private final ChambreService chambreService;

    public AdminChambreFormCommande(ChambreService chambreService) {
        this.chambreService = chambreService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        req.setAttribute("types", chambreService.listerTypes());
        Integer id = RequeteUtil.lireInt(req.getParameter("id"));
        if (id != null && id > 0) {
            Chambre chambre = chambreService.trouverParId(id).orElse(null);
            if (chambre == null) {
                req.getSession().setAttribute("erreur", "Chambre introuvable.");
                return "redirect:/app/admin/chambres";
            }
            req.setAttribute("chambre", chambre);
        }
        return "admin-chambre-form";
    }
}
