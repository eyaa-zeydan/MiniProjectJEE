package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import ma.est.hotelatlas.service.ServiceHotelService;
import ma.est.hotelatlas.service.ValidationException;

/**
 * Gère l'affichage, l'ajout et la suppression des services hôteliers côté administrateur.
 */
public class AdminServicesCommande implements Commande {
    private final ServiceHotelService serviceHotelService;

    public AdminServicesCommande(ServiceHotelService serviceHotelService) {
        this.serviceHotelService = serviceHotelService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        String chemin = req.getPathInfo() == null ? "/" : req.getPathInfo();

        if ("POST".equalsIgnoreCase(req.getMethod()) && "/admin/services/ajouter".equals(chemin)) {
            String nom = req.getParameter("nom");
            String description = req.getParameter("description");
            BigDecimal prix = RequeteUtil.lireDecimal(req.getParameter("prix"));
            String imageUrl = req.getParameter("imageUrl");
            try {
                serviceHotelService.creer(nom, description, prix, imageUrl);
                req.getSession().setAttribute("succes", "Le service a été ajouté avec succès.");
                return "redirect:/app/admin/services";
            } catch (ValidationException e) {
                req.setAttribute("erreurs", e.getErreurs());
                req.setAttribute("nomSaisi", nom);
                req.setAttribute("descriptionSaisie", description);
                req.setAttribute("prixSaisi", req.getParameter("prix"));
                req.setAttribute("imageUrlSaisie", imageUrl);
            }
        } else if ("POST".equalsIgnoreCase(req.getMethod()) && "/admin/services/supprimer".equals(chemin)) {
            Integer id = RequeteUtil.lireInt(req.getParameter("id"));
            if (id != null) {
                try {
                    serviceHotelService.supprimer(id);
                    req.getSession().setAttribute("succes", "Le service a été supprimé avec succès.");
                } catch (ValidationException e) {
                    req.getSession().setAttribute("erreur", e.getMessage());
                }
            }
            return "redirect:/app/admin/services";
        }

        req.setAttribute("services", serviceHotelService.listerTous());
        return "admin-services";
    }
}
