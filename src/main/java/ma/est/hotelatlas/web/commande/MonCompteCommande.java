package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.hotelatlas.modele.Utilisateur;
import ma.est.hotelatlas.service.ReservationService;

/**
 * Affiche l'espace client avec la liste de ses réservations.
 */
public class MonCompteCommande implements Commande {
    private final ReservationService reservationService;

    public MonCompteCommande(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        Utilisateur utilisateur = (Utilisateur) req.getSession().getAttribute("utilisateur");
        req.setAttribute("reservations", reservationService.listerPourClient(utilisateur.getId()));
        return "mon-compte";
    }
}
