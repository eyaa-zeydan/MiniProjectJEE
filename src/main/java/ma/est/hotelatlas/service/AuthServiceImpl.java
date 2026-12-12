package ma.est.hotelatlas.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import ma.est.hotelatlas.dao.UtilisateurDao;
import ma.est.hotelatlas.modele.Utilisateur;
import ma.est.hotelatlas.util.MotDePasse;

/**
 * Implémentation des règles d'authentification et d'inscription.
 */
public class AuthServiceImpl implements AuthService {
    private static final Pattern EMAIL_REGEX =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern TEL_REGEX =
            Pattern.compile("^[0-9+\\s.-]{8,20}$");

    private final UtilisateurDao utilisateurDao;

    public AuthServiceImpl(UtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    @Override
    public Utilisateur connecter(String email, String motDePasse) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        String emailNorm = normaliserEmail(email);
        if (emailNorm.isEmpty()) {
            erreurs.put("email", "L'adresse e-mail est obligatoire.");
        }
        if (motDePasse == null || motDePasse.isEmpty()) {
            erreurs.put("motDePasse", "Le mot de passe est obligatoire.");
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }

        Utilisateur utilisateur = utilisateurDao.trouverParEmail(emailNorm)
                .orElseThrow(() -> new ValidationException("Identifiants incorrects."));
        if (!MotDePasse.verifier(motDePasse, utilisateur.getMotDePasse())) {
            throw new ValidationException("Identifiants incorrects.");
        }
        return utilisateur;
    }

    @Override
    public Utilisateur inscrire(String nom, String prenom, String email, String telephone,
                                String motDePasse, String confirmation) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        String nomNet = nettoyer(nom);
        String prenomNet = nettoyer(prenom);
        String emailNorm = normaliserEmail(email);
        String telNet = nettoyer(telephone);

        if (nomNet.length() < 2 || nomNet.length() > 100) {
            erreurs.put("nom", "Le nom doit contenir entre 2 et 100 caractères.");
        }
        if (prenomNet.length() < 2 || prenomNet.length() > 100) {
            erreurs.put("prenom", "Le prénom doit contenir entre 2 et 100 caractères.");
        }
        if (!EMAIL_REGEX.matcher(emailNorm).matches()) {
            erreurs.put("email", "Veuillez saisir une adresse e-mail valide.");
        } else if (utilisateurDao.trouverParEmail(emailNorm).isPresent()) {
            erreurs.put("email", "Un compte existe déjà avec cette adresse e-mail.");
        }
        if (!TEL_REGEX.matcher(telNet).matches()) {
            erreurs.put("telephone", "Veuillez saisir un numéro de téléphone valide (8 à 20 chiffres).");
        }
        if (motDePasse == null || motDePasse.length() < 6) {
            erreurs.put("motDePasse", "Le mot de passe doit contenir au moins 6 caractères.");
        } else if (!motDePasse.equals(confirmation)) {
            erreurs.put("confirmation", "La confirmation ne correspond pas au mot de passe.");
        }

        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }

        Utilisateur u = new Utilisateur();
        u.setNom(nomNet);
        u.setPrenom(prenomNet);
        u.setEmail(emailNorm);
        u.setTelephone(telNet);
        u.setMotDePasse(MotDePasse.hacher(motDePasse));
        u.setRole("client");
        utilisateurDao.creer(u);
        return u;
    }

    @Override
    public List<Utilisateur> listerClients() {
        return utilisateurDao.listerClients();
    }

    private String nettoyer(String val) {
        return val == null ? "" : val.trim();
    }

    private String normaliserEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
