package ma.est.hotelatlas.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import ma.est.hotelatlas.web.commande.Commande;

/**
 * Contrôleur frontal de l'application Hôtel ATLAS, mappé sur /app/*.
 * Gère le routage vers les commandes, les redirections PRG et la journalisation des erreurs.
 */
@WebServlet(urlPatterns = "/app/*", loadOnStartup = 1)
public class FrontServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger JOURNAL = Logger.getLogger(FrontServlet.class.getName());

    private Map<String, Commande> commandes;

    @Override
    @SuppressWarnings("unchecked")
    public void init() {
        commandes = (Map<String, Commande>) getServletContext().getAttribute("commandes");
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String chemin = req.getPathInfo() == null ? "/" : req.getPathInfo();
        Commande commande = commandes.get(req.getMethod() + " " + chemin);
        if (commande == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        transfererMessagesFlash(req);
        try {
            String resultat = commande.executer(req, resp);
            if (resultat.startsWith("redirect:")) {
                resp.sendRedirect(req.getContextPath() + resultat.substring("redirect:".length()));
            } else {
                req.getRequestDispatcher("/WEB-INF/vues/" + resultat + ".jsp").forward(req, resp);
            }
        } catch (Exception e) {
            JOURNAL.log(Level.SEVERE, "Erreur lors du traitement de " + req.getMethod() + " " + chemin, e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void transfererMessagesFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        Object succes = session.getAttribute("succes");
        if (succes != null) {
            req.setAttribute("succes", succes);
            session.removeAttribute("succes");
        }
        Object erreur = session.getAttribute("erreur");
        if (erreur != null) {
            req.setAttribute("erreur", erreur);
            session.removeAttribute("erreur");
        }
    }
}
