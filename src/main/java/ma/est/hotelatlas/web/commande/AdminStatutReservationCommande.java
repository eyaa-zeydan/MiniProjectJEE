package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.hotelatlas.service.ReservationService;
import ma.est.hotelatlas.service.ValidationException;

/**
 * Met à jour le statut d'une réservation depuis l'espace administrateur (POST + PRG).
 */
public class AdminStatutReservationCommande implements Commande {
    private final ReservationService reservationService;

    public AdminStatutReservationCommande(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        Integer id = RequeteUtil.lireInt(req.getParameter("id"));
        String statut = req.getParameter("statut");
        if (id == null) {
            req.getSession().setAttribute("erreur", "Réservation invalide.");
            return "redirect:/app/admin";
        }
        try {
            reservationService.changerStatutAdmin(id, statut);
            req.getSession().setAttribute("succes", "Le statut de la réservation #" + id + " a été mis à jour.");
        } catch (ValidationException e) {
            req.getSession().setAttribute("erreur", e.getMessage());
        }
        return "redirect:/app/admin";
    }
}
