package ma.est.hotelatlas.web;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.HashMap;
import java.util.Map;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import ma.est.hotelatlas.dao.UtilisateurDao;
import ma.est.hotelatlas.dao.UtilisateurDaoJdbc;
import ma.est.hotelatlas.service.AuthService;
import ma.est.hotelatlas.service.AuthServiceImpl;
import ma.est.hotelatlas.web.commande.AccueilCommande;
import ma.est.hotelatlas.web.commande.Commande;
import ma.est.hotelatlas.web.commande.ConnexionCommande;
import ma.est.hotelatlas.web.commande.DeconnexionCommande;
import ma.est.hotelatlas.web.commande.InscriptionCommande;

/**
 * Point unique d'assemblage des dépendances (DAO, Services, Commandes) au démarrage de l'application.
 */
@WebListener
public class Demarrage implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evt) {
        ServletContext contexte = evt.getServletContext();
        DataSource source = chercherSource();

        // Couche DAO
        UtilisateurDao utilisateurDao = new UtilisateurDaoJdbc(source);

        // Couche Service
        AuthService authService = new AuthServiceImpl(utilisateurDao);

        // Couche Web (Commandes : Accueil, Connexion, Inscription, Déconnexion)
        Map<String, Commande> commandes = new HashMap<>();
        AccueilCommande accueilCmd = new AccueilCommande();
        commandes.put("GET /", accueilCmd);
        commandes.put("GET /accueil", accueilCmd);

        ConnexionCommande connexionCmd = new ConnexionCommande(authService);
        commandes.put("GET /connexion", connexionCmd);
        commandes.put("POST /connexion", connexionCmd);

        InscriptionCommande inscriptionCmd = new InscriptionCommande(authService);
        commandes.put("GET /inscription", inscriptionCmd);
        commandes.put("POST /inscription", inscriptionCmd);
        commandes.put("POST /deconnexion", new DeconnexionCommande());

        contexte.setAttribute("commandes", commandes);
    }

    private DataSource chercherSource() {
        try {
            return (DataSource) new InitialContext().lookup("java:comp/env/jdbc/hotel_atlas");
        } catch (NamingException e) {
            throw new IllegalStateException("Source de données jdbc/hotel_atlas introuvable", e);
        }
    }
}
