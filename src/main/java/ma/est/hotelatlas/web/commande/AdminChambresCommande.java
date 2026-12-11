package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.hotelatlas.service.ChambreService;

/**
 * Liste les chambres dans l'espace administrateur avec recherche et filtre par catégorie.
 */
public class AdminChambresCommande implements Commande {
    private final ChambreService chambreService;

    public AdminChambresCommande(ChambreService chambreService) {
        this.chambreService = chambreService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        String q = req.getParameter("q");
        Integer typeId = RequeteUtil.lireInt(req.getParameter("typeId"));
        req.setAttribute("types", chambreService.listerTypes());
        req.setAttribute("chambres", chambreService.rechercher(q, typeId, null, null, false));
        req.setAttribute("q", q);
        req.setAttribute("typeId", typeId);
        return "admin-chambres";
    }
}
