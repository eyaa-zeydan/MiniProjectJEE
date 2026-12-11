package hotel.web;

import hotel.model.Role;
import hotel.model.Utilisateur;
import hotel.service.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ParametresController extends BaseController {

    @Override
    public void handle(String action, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (action == null ? "" : action) {
            case "profil" -> profil(req, resp);
            case "motdepasse" -> motDePasse(req, resp);
            case "compte" -> creerCompte(req, resp);
            case "basculer" -> basculer(req, resp);
            default -> afficher(req, resp);
        }
    }

    private void afficher(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("comptes", ctx.utilisateurService.lister());
        req.setAttribute("roles", Role.values());
        render(req, resp, "parametres", "Paramètres du compte", "parametres");
    }

    /** Enregistre nom, e-mail, téléphone, préférences et (si choisie) la photo. Formulaire multipart. */
    private void profil(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isPost(req)) { redirect(req, resp, "parametres", null, null); return; }
        Utilisateur courant = utilisateurCourant(req);
        try {
            String photo = Upload.enregistrerImage(req.getPart("photo"), ctx.dossierPhotos);
            Utilisateur maj = ctx.utilisateurService.modifierProfil(
                    courant.getId(),
                    req.getParameter("nom"),
                    req.getParameter("email"),
                    req.getParameter("telephone"),
                    req.getParameter("archivageAuto") != null,
                    req.getParameter("notificationsSysteme") != null);
            if (photo != null) {
                maj = ctx.utilisateurService.changerPhoto(courant.getId(), photo);
            }
            req.getSession().setAttribute("utilisateur", maj);
            redirect(req, resp, "parametres", "success", "Modifications enregistrées.");
        } catch (BusinessException | IllegalArgumentException e) {
            redirect(req, resp, "parametres", "error", e.getMessage());
        } catch (IllegalStateException e) {                     // image plus grosse que 2 Mo
            redirect(req, resp, "parametres", "error", "Image trop lourde : 2 Mo maximum.");
        }
    }

    private void motDePasse(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!isPost(req)) { redirect(req, resp, "parametres", null, null); return; }
        try {
            ctx.utilisateurService.changerMotDePasse(
                    utilisateurCourant(req).getId(),
                    req.getParameter("ancien"),
                    req.getParameter("nouveau"),
                    req.getParameter("confirmation"));
            redirect(req, resp, "parametres", "success", "Mot de passe modifié.");
        } catch (BusinessException e) {
            redirect(req, resp, "parametres", "error", e.getMessage());
        }
    }

    private void creerCompte(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!isPost(req)) { redirect(req, resp, "parametres", null, null); return; }
        try {
            Role role;
            try {
                role = Role.valueOf(req.getParameter("role"));
            } catch (RuntimeException e) {
                throw new BusinessException("Choisissez un rôle.");
            }
            ctx.utilisateurService.creer(
                    req.getParameter("nom"),
                    req.getParameter("email"),
                    req.getParameter("telephone"),
                    req.getParameter("motdepasse"),
                    role);
            redirect(req, resp, "parametres", "success", "Compte créé.");
        } catch (BusinessException e) {
            redirect(req, resp, "parametres", "error", e.getMessage());
        }
    }

    private void basculer(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!isPost(req)) { redirect(req, resp, "parametres", null, null); return; }
        try {
            ctx.utilisateurService.basculerActif(parseId(req.getParameter("id")),
                    utilisateurCourant(req).getId());
            redirect(req, resp, "parametres", "success", "Statut du compte mis à jour.");
        } catch (BusinessException e) {
            redirect(req, resp, "parametres", "error", e.getMessage());
        }
    }
}