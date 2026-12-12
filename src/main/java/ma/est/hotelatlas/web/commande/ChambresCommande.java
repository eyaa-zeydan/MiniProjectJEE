package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import ma.est.hotelatlas.service.ChambreService;

/**
 * Affiche le catalogue des chambres avec recherche par mot-clé et filtres multi-critères.
 */
public class ChambresCommande implements Commande {
    private final ChambreService chambreService;

    public ChambresCommande(ChambreService chambreService) {
        this.chambreService = chambreService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        String motCle = req.getParameter("q");
        Integer typeId = RequeteUtil.lireInt(req.getParameter("typeId"));
        BigDecimal prixMax = RequeteUtil.lireDecimal(req.getParameter("prixMax"));
        Integer capaciteMin = RequeteUtil.lireInt(req.getParameter("capaciteMin"));

        req.setAttribute("types", chambreService.listerTypes());
        req.setAttribute("chambres",
                chambreService.rechercher(motCle, typeId, prixMax, capaciteMin, false));
        req.setAttribute("q", motCle);
        req.setAttribute("typeId", typeId);
        req.setAttribute("prixMax", prixMax);
        req.setAttribute("capaciteMin", capaciteMin);
        return "chambres";
    }
}
