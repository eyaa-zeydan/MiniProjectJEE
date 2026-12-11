package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import ma.est.hotelatlas.modele.Reservation;
import ma.est.hotelatlas.modele.Utilisateur;
import ma.est.hotelatlas.service.ChambreService;
import ma.est.hotelatlas.service.ReservationService;
import ma.est.hotelatlas.service.ServiceHotelService;
import ma.est.hotelatlas.service.ValidationException;

/**
 * Affiche et traite le formulaire de réservation avec vérification des règles métier côté serveur.
 */
public class ReservationCommande implements Commande {
    private final ReservationService reservationService;
    private final ChambreService chambreService;
    private final ServiceHotelService serviceHotelService;

    public ReservationCommande(ReservationService reservationService,
                               ChambreService chambreService,
                               ServiceHotelService serviceHotelService) {
        this.reservationService = reservationService;
        this.chambreService = chambreService;
        this.serviceHotelService = serviceHotelService;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        chargerReferentiels(req);

        if ("GET".equalsIgnoreCase(req.getMethod())) {
            req.setAttribute("chambreIdSaisi", RequeteUtil.lireInt(req.getParameter("chambreId")));
            req.setAttribute("dateArriveeSaisie", LocalDate.now().plusDays(1).toString());
            req.setAttribute("dateDepartSaisie", LocalDate.now().plusDays(3).toString());
            req.setAttribute("nbPersonnesSaisi", 2);
            return "reservation";
        }

        Utilisateur utilisateur = (Utilisateur) req.getSession().getAttribute("utilisateur");
        Integer chambreId = RequeteUtil.lireInt(req.getParameter("chambreId"));
        LocalDate dateArrivee = RequeteUtil.lireDate(req.getParameter("dateArrivee"));
        LocalDate dateDepart = RequeteUtil.lireDate(req.getParameter("dateDepart"));
        Integer nbPersonnes = RequeteUtil.lireInt(req.getParameter("nbPersonnes"));
        String commentaire = req.getParameter("commentaire");
        List<Integer> serviceIds = lireServiceIds(req.getParameterValues("serviceIds"));

        try {
            Reservation creee = reservationService.reserver(
                    utilisateur.getId(),
                    chambreId == null ? 0 : chambreId,
                    dateArrivee,
                    dateDepart,
                    nbPersonnes == null ? 0 : nbPersonnes,
                    serviceIds,
                    commentaire);
            req.getSession().setAttribute("succes",
                    "Votre réservation #" + creee.getId() + " a été enregistrée (total : "
                            + creee.getPrixTotal() + " MAD).");
            return "redirect:/app/mon-compte";
        } catch (ValidationException e) {
            req.setAttribute("erreurs", e.getErreurs());
            req.setAttribute("chambreIdSaisi", chambreId);
            req.setAttribute("dateArriveeSaisie", req.getParameter("dateArrivee"));
            req.setAttribute("dateDepartSaisie", req.getParameter("dateDepart"));
            req.setAttribute("nbPersonnesSaisi", req.getParameter("nbPersonnes"));
            req.setAttribute("commentaireSaisi", commentaire);
            req.setAttribute("servicesCoches", new HashSet<>(serviceIds));
            return "reservation";
        }
    }

    private void chargerReferentiels(HttpServletRequest req) {
        req.setAttribute("chambres", chambreService.rechercher(null, null, null, null, true));
        req.setAttribute("services", serviceHotelService.listerTous());
        req.setAttribute("dateMin", LocalDate.now().toString());
    }

    private List<Integer> lireServiceIds(String[] valeurs) {
        if (valeurs == null) {
            return List.of();
        }
        Set<Integer> uniques = new HashSet<>();
        List<Integer> ids = new ArrayList<>();
        for (String val : valeurs) {
            Integer id = RequeteUtil.lireInt(val);
            if (id != null && id > 0 && uniques.add(id)) {
                ids.add(id);
            }
        }
        return ids;
    }
}
