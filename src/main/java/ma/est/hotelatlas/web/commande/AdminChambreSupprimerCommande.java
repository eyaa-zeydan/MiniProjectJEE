package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.hotelatlas.service.ChambreService;
import ma.est.hotelatlas.service.ValidationException;

/**
 * Supprime une chambre si aucune réservation active n'y est rattachée (POST + PRG).
 */
public class AdminChambreSupprimerCommande implements Commande {
    private final ChambreService chambreService;

    public AdminChambreSupprimerCommande(ChambreService chambreService) {
        this.chambreService = chambreService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        Integer id = RequeteUtil.lireInt(req.getParameter("id"));
        if (id == null) {
            req.getSession().setAttribute("erreur", "Chambre invalide.");
            return "redirect:/app/admin/chambres";
        }
        try {
            chambreService.supprimer(id);
            req.getSession().setAttribute("succes", "La chambre a été supprimée avec succès.");
        } catch (ValidationException e) {
            req.getSession().setAttribute("erreur", e.getMessage());
        }
        return "redirect:/app/admin/chambres";
    }
}
