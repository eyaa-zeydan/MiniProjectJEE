package ma.est.hotelatlas.web;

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
import ma.est.hotelatlas.modele.Utilisateur;

/**
 * Filtre de sécurité protégeant les routes client (/mon-compte, /reserver, /reservation/*)
 * et administrateur (/admin, /admin/*). Mappé uniquement sur /app/* afin de ne pas bloquer
 * les ressources statiques (CSS, JS, images).
 */
@WebFilter("/app/*")
public class AuthFiltre implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String chemin = req.getPathInfo() == null ? "/" : req.getPathInfo();

        boolean routeAdmin = chemin.equals("/admin") || chemin.startsWith("/admin/");
        boolean routeClient = chemin.equals("/mon-compte")
                || chemin.equals("/reserver")
                || chemin.startsWith("/reservation/");

        if (!routeAdmin && !routeClient) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        Utilisateur utilisateur = session == null ? null : (Utilisateur) session.getAttribute("utilisateur");

        if (utilisateur == null) {
            HttpSession nouvelleSession = req.getSession(true);
            nouvelleSession.setAttribute("erreur", "Veuillez vous connecter pour accéder à cette page.");
            resp.sendRedirect(req.getContextPath() + "/app/connexion");
            return;
        }

        if (routeAdmin && !utilisateur.isAdmin()) {
            session.setAttribute("erreur", "Accès refusé : espace réservé aux administrateurs.");
            resp.sendRedirect(req.getContextPath() + "/app/accueil");
            return;
        }

        chain.doFilter(request, response);
    }
}
