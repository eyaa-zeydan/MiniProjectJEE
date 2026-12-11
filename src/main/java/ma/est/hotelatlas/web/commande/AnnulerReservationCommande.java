package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.hotelatlas.modele.Utilisateur;
import ma.est.hotelatlas.service.ReservationService;
import ma.est.hotelatlas.service.ValidationException;

/**
 * Traite l'annulation d'une réservation par son client propriétaire (POST + PRG).
 */
public class AnnulerReservationCommande implements Commande {
    private final ReservationService reservationService;

    public AnnulerReservationCommande(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        Utilisateur utilisateur = (Utilisateur) req.getSession().getAttribute("utilisateur");
        Integer reservationId = RequeteUtil.lireInt(req.getParameter("id"));
        if (reservationId == null) {
            req.getSession().setAttribute("erreur", "Réservation invalide.");
            return "redirect:/app/mon-compte";
        }

        try {
            reservationService.annulerParClient(reservationId, utilisateur.getId());
            req.getSession().setAttribute("succes", "La réservation #" + reservationId + " a bien été annulée.");
        } catch (ValidationException e) {
            req.getSession().setAttribute("erreur", e.getMessage());
        }
        return "redirect:/app/mon-compte";
    }
}
