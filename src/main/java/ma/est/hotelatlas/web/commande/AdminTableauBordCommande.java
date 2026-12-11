package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.hotelatlas.service.ReservationService;

/**
 * Affiche le tableau de bord administrateur avec indicateurs calculés en base
 * et liste filtrable des réservations.
 */
public class AdminTableauBordCommande implements Commande {
    private final ReservationService reservationService;

    public AdminTableauBordCommande(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        String statut = req.getParameter("statut");
        String q = req.getParameter("q");

        req.setAttribute("tableauBord", reservationService.calculerIndicateurs());
        req.setAttribute("reservations", reservationService.listerToutes(statut, q));
        req.setAttribute("statutFiltre", statut);
        req.setAttribute("q", q);
        return "admin-tableau-bord";
    }
}
