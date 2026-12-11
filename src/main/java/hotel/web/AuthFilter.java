package hotel.web;

import hotel.config.AppContext;
import hotel.model.Role;
import hotel.model.Utilisateur;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Protège tout /admin/* : seul un compte ADMIN actif peut entrer.
 *
 * CONTRAT avec la page de connexion : après une connexion réussie, elle fait
 *     session.setAttribute("utilisateur", utilisateur);      // objet hotel.model.Utilisateur
 * puis redirige selon le rôle (ADMIN -> /admin/dashboard, CLIENT -> côté client).
 */
@WebFilter(urlPatterns = "/admin/*")
public class AuthFilter implements Filter {

    /** true = pas de connexion exigée : on entre automatiquement avec le compte admin de test.
     *  Mettre false quand la page de connexion de l'équipe est branchée. */
    public static final boolean MODE_DEV = true;

    /** Adresse de la page de connexion (relative à l'application). */
    public static final String URL_CONNEXION = "/connexion";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession();

        Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");
        if (u == null && MODE_DEV) {
            u = AppContext.get().utilisateurService.premierAdminActif().orElse(null);
            if (u != null) session.setAttribute("utilisateur", u);
        }

        if (u == null) {
            resp.sendRedirect(req.getContextPath() + URL_CONNEXION);
            return;
        }
        if (u.getRole() != Role.ADMIN || !u.isActif()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
    }
}