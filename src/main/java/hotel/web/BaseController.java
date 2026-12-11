package hotel.web;

import hotel.config.AppContext;
import hotel.model.Statut;
import hotel.model.Utilisateur;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public abstract class BaseController {

    protected final AppContext ctx = AppContext.get();

    public abstract void handle(String action, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException;

    protected void render(HttpServletRequest req, HttpServletResponse resp,
                          String view, String title, String active)
            throws ServletException, IOException {
        req.setAttribute("pageTitle", title);
        req.setAttribute("active", active);
        req.setAttribute("utilisateurCourant", utilisateurCourant(req));
        req.setAttribute("demandesEnAttente", ctx.reservationService.compter(Statut.EN_ATTENTE));
        req.setAttribute("notifCount", ctx.notificationService.nonLues());
        req.setAttribute("notifications", ctx.notificationService.recentes(5));
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    /** L'utilisateur connecté : la page de connexion le met en session sous le nom "utilisateur". */
    protected Utilisateur utilisateurCourant(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (Utilisateur) session.getAttribute("utilisateur");
    }

    /** path est relatif à /admin/ ; type = "success" ou "error" ; message null = pas de flash. */
    protected void redirect(HttpServletRequest req, HttpServletResponse resp,
                            String path, String type, String message) throws IOException {
        if (message != null) {
            req.getSession().setAttribute("flash_type", type);
            req.getSession().setAttribute("flash_msg", message);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/" + path);
    }

    protected boolean isPost(HttpServletRequest req) {
        return "POST".equalsIgnoreCase(req.getMethod());
    }

    protected Long parseId(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return Long.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}