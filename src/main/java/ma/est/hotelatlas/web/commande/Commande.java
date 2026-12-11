package ma.est.hotelatlas.web.commande;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Contrat d'une commande exécutée par {@link ma.est.hotelatlas.web.FrontServlet}.
 */
public interface Commande {
    String executer(HttpServletRequest req, HttpServletResponse resp) throws Exception;
}
