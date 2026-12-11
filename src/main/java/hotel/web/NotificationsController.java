package hotel.web;

import hotel.model.Statut;
import hotel.service.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class NotificationsController extends BaseController {

    @Override
    public void handle(String action, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (action == null ? "" : action) {
            case "accepter" -> accepter(req, resp);
            case "refuser" -> refuser(req, resp);
            case "vue" -> vue(req, resp);
            case "compteur" -> compteur(resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** Confirmer une demande depuis la cloche, puis retour à la page courante. */
    private void accepter(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (isPost(req)) {
            try {
                ctx.reservationService.accepter(parseId(req.getParameter("id")));
                flash(req, "success", "Demande confirmée.");
            } catch (BusinessException e) {
                flash(req, "error", e.getMessage());
            }
        }
        retourner(req, resp);
    }

    /** Refuser une demande depuis la cloche (sans motif). */
    private void refuser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (isPost(req)) {
            try {
                ctx.reservationService.refuser(parseId(req.getParameter("id")), null);
                flash(req, "success", "Demande refusée.");
            } catch (BusinessException e) {
                flash(req, "error", e.getMessage());
            }
        }
        retourner(req, resp);
    }

    /** Appelé par app.js quand l'admin ouvre la cloche : la pastille rouge disparaît. */
    private void vue(HttpServletRequest req, HttpServletResponse resp) {
        if (isPost(req)) {
            ctx.notificationService.marquerLues();
        }
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    /** Appelé par app.js toutes les 15 secondes. */
    private void compteur(HttpServletResponse resp) throws IOException {
        long nonLues = ctx.notificationService.nonLues();
        long enAttente = ctx.reservationService.compter(Statut.EN_ATTENTE);
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.getWriter().write("{\"nonLues\":" + nonLues + ",\"enAttente\":" + enAttente + "}");
    }

    private void flash(HttpServletRequest req, String type, String message) {
        req.getSession().setAttribute("flash_type", type);
        req.getSession().setAttribute("flash_msg", message);
    }

    private void retourner(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String retour = req.getHeader("Referer");
        String origine = req.getScheme() + "://" + req.getServerName();
        if (retour == null || !retour.startsWith(origine)) {
            retour = req.getContextPath() + "/admin/dashboard";
        }
        resp.sendRedirect(retour);
    }
}