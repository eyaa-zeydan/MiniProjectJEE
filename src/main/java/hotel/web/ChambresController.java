package hotel.web;

import hotel.model.Chambre;
import hotel.model.ChambreView;
import hotel.service.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class ChambresController extends BaseController {

    @Override
    public void handle(String action, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (action == null ? "" : action) {
            case "nouveau" -> formulaire(req, resp, new Chambre(), "Nouvelle chambre");
            case "modifier" -> modifier(req, resp);
            case "enregistrer" -> enregistrer(req, resp);
            case "basculer" -> basculer(req, resp);
            case "supprimer" -> supprimer(req, resp);
            default -> liste(req, resp);
        }
    }

    private void liste(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String q = req.getParameter("q") == null ? "" : req.getParameter("q").trim();
        String qMin = q.toLowerCase();
        String etat = req.getParameter("etat") == null ? "" : req.getParameter("etat");

        List<ChambreView> chambres = ctx.chambreService.lister().stream()
                .filter(c -> qMin.isEmpty()
                        || c.getNumero().toLowerCase().contains(qMin)
                        || c.getType().toLowerCase().contains(qMin))
                .filter(c -> etat.isEmpty() || c.getEtat().equals(etat))
                .collect(Collectors.toList());

        req.setAttribute("chambres", chambres);
        req.setAttribute("q", q);
        req.setAttribute("etat", etat);
        render(req, resp, "chambres", "Chambres", "chambres");
    }

    private void modifier(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Chambre c = ctx.chambreService.trouver(parseId(req.getParameter("id"))).orElse(null);
        if (c == null) {
            redirect(req, resp, "chambres", "error", "Chambre introuvable.");
            return;
        }
        formulaire(req, resp, c, "Modifier la chambre " + c.getNumero());
    }

    private void formulaire(HttpServletRequest req, HttpServletResponse resp, Chambre c, String titre)
            throws ServletException, IOException {
        req.setAttribute("chambre", c);
        req.setAttribute("types", Chambre.TYPES);
        render(req, resp, "chambre-form", titre, "chambres");
    }

    private void enregistrer(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isPost(req)) { redirect(req, resp, "chambres", null, null); return; }

        Long id = parseId(req.getParameter("id"));
        Chambre c = id == null ? null : ctx.chambreService.trouver(id).orElse(null);
        boolean nouvelle = (c == null);
        if (nouvelle) {
            c = new Chambre();
            c.setActive(true);
        }
        c.setNumero(req.getParameter("numero"));
        c.setType(req.getParameter("type"));
        try {
            c.setPrix(Double.parseDouble(req.getParameter("prix").trim().replace(',', '.')));
        } catch (RuntimeException e) {
            c.setPrix(0);
        }

        try {
            ctx.chambreService.enregistrer(c);
            redirect(req, resp, "chambres", "success",
                    nouvelle ? "Chambre ajoutée." : "Chambre modifiée.");
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            formulaire(req, resp, c, nouvelle ? "Nouvelle chambre" : "Modifier la chambre");
        }
    }

    private void basculer(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!isPost(req)) { redirect(req, resp, "chambres", null, null); return; }
        try {
            ctx.chambreService.basculer(parseId(req.getParameter("id")));
            redirect(req, resp, "chambres", "success", "Statut de la chambre mis à jour.");
        } catch (BusinessException e) {
            redirect(req, resp, "chambres", "error", e.getMessage());
        }
    }

    private void supprimer(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!isPost(req)) { redirect(req, resp, "chambres", null, null); return; }
        try {
            ctx.chambreService.supprimer(parseId(req.getParameter("id")));
            redirect(req, resp, "chambres", "success", "Chambre supprimée.");
        } catch (BusinessException e) {
            redirect(req, resp, "chambres", "error", e.getMessage());
        }
    }
}