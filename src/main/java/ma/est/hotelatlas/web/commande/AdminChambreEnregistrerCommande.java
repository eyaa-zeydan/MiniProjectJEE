package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import ma.est.hotelatlas.modele.Chambre;
import ma.est.hotelatlas.service.ChambreService;
import ma.est.hotelatlas.service.ValidationException;

/**
 * Enregistre la création ou la modification d'une chambre (POST + PRG).
 */
public class AdminChambreEnregistrerCommande implements Commande {
    private final ChambreService chambreService;

    public AdminChambreEnregistrerCommande(ChambreService chambreService) {
        this.chambreService = chambreService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        Integer id = RequeteUtil.lireInt(req.getParameter("id"));
        String numero = req.getParameter("numero");
        Integer typeId = RequeteUtil.lireInt(req.getParameter("typeId"));
        String description = req.getParameter("description");
        BigDecimal prixNuit = RequeteUtil.lireDecimal(req.getParameter("prixNuit"));
        Integer capacite = RequeteUtil.lireInt(req.getParameter("capacite"));
        String imageUrl = req.getParameter("imageUrl");
        boolean disponible = "on".equals(req.getParameter("disponible"))
                || "true".equalsIgnoreCase(req.getParameter("disponible"));

        try {
            Chambre saved = chambreService.enregistrer(
                    id,
                    numero,
                    typeId == null ? 0 : typeId,
                    description,
                    prixNuit,
                    capacite == null ? 0 : capacite,
                    imageUrl,
                    disponible);
            req.getSession().setAttribute("succes",
                    "La chambre " + saved.getNumero() + " a été enregistrée avec succès.");
            return "redirect:/app/admin/chambres";
        } catch (ValidationException e) {
            req.setAttribute("erreurs", e.getErreurs());
            req.setAttribute("types", chambreService.listerTypes());
            Chambre saisie = new Chambre();
            if (id != null) {
                saisie.setId(id);
            }
            saisie.setNumero(numero);
            saisie.setTypeId(typeId == null ? 0 : typeId);
            saisie.setDescription(description);
            saisie.setPrixNuit(prixNuit);
            saisie.setCapacite(capacite == null ? 1 : capacite);
            saisie.setImageUrl(imageUrl);
            saisie.setDisponible(disponible);
            req.setAttribute("chambre", saisie);
            return "admin-chambre-form";
        }
    }
}
