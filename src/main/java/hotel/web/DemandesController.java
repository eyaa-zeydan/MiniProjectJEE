package hotel.web;

import hotel.model.ReservationView;
import hotel.model.Statut;
import hotel.service.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DemandesController extends BaseController {

    private static final Map<String, Statut> ONGLETS = new LinkedHashMap<>();
    static {
        ONGLETS.put("attente", Statut.EN_ATTENTE);
        ONGLETS.put("confirmees", Statut.CONFIRMEE);
        ONGLETS.put("refusees", Statut.REFUSEE);
        ONGLETS.put("annulees", Statut.ANNULEE);
    }

    @Override
    public void handle(String action, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (action == null ? "" : action) {
            case "accepter" -> accepter(req, resp);
            case "refuser" -> refuser(req, resp);
            default -> liste(req, resp);
        }
    }

    private void liste(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String tab = onglet(req);
        String q = req.getParameter("q") == null ? "" : req.getParameter("q").trim();
        String qMin = q.toLowerCase();

        List<ReservationView> demandes = ctx.reservationService.listerParStatut(ONGLETS.get(tab)).stream()
                .filter(d -> qMin.isEmpty()
                        || contient(d.getClientNom(), qMin)
                        || contient(d.getClientEmail(), qMin)
                        || contient(d.getChambreNumero(), qMin))
                .collect(Collectors.toList());

        Map<String, Long> compteurs = new LinkedHashMap<>();
        ONGLETS.forEach((cle, statut) -> compteurs.put(cle, ctx.reservationService.compter(statut)));

        req.setAttribute("demandes", demandes);
        req.setAttribute("tab", tab);
        req.setAttribute("q", q);
        req.setAttribute("compteurs", compteurs);
        render(req, resp, "demandes", "Mes demandes", "demandes");
    }

    private void accepter(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!isPost(req)) { redirect(req, resp, "demandes", null, null); return; }
        String retour = "demandes?tab=" + onglet(req);
        try {
            ctx.reservationService.accepter(parseId(req.getParameter("id")));
            redirect(req, resp, retour, "success", "Demande confirmée.");
        } catch (BusinessException e) {
            redirect(req, resp, retour, "error", e.getMessage());
        }
    }

    private void refuser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!isPost(req)) { redirect(req, resp, "demandes", null, null); return; }
        String retour = "demandes?tab=" + onglet(req);
        try {
            ctx.reservationService.refuser(parseId(req.getParameter("id")), req.getParameter("motif"));
            redirect(req, resp, retour, "success", "Demande refusée.");
        } catch (BusinessException e) {
            redirect(req, resp, retour, "error", e.getMessage());
        }
    }

    private String onglet(HttpServletRequest req) {
        String t = req.getParameter("tab");
        return t != null && ONGLETS.containsKey(t) ? t : "attente";
    }

    private boolean contient(String texte, String qMin) {
        return texte != null && texte.toLowerCase().contains(qMin);
    }
}