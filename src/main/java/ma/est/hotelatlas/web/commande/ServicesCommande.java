package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.hotelatlas.service.ServiceHotelService;

/**
 * Affiche la page des services proposés par l'Hôtel ATLAS.
 */
public class ServicesCommande implements Commande {
    private final ServiceHotelService serviceHotelService;

    public ServicesCommande(ServiceHotelService serviceHotelService) {
        this.serviceHotelService = serviceHotelService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        req.setAttribute("services", serviceHotelService.listerTous());
        return "services";
    }
}
