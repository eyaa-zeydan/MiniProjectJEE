package hotel.service;

import hotel.dao.UtilisateurDao;
import hotel.model.Role;
import hotel.model.Utilisateur;
import hotel.util.PasswordHasher;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class UtilisateurService {

    private static final int MOT_DE_PASSE_MIN = 8;
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern TELEPHONE = Pattern.compile("^[+0-9 .()-]{6,20}$");

    private final UtilisateurDao dao;

    public UtilisateurService(UtilisateurDao dao) {
        this.dao = dao;
    }

    // ---------- Connexion (utilisée par la page de connexion) ----------

    /** Vérifie email + mot de passe. Même message d'erreur dans les deux cas : on ne dit pas lequel est faux. */
    public Utilisateur authentifier(String email, String motDePasse) {
        Utilisateur u = dao.findByEmail(email == null ? "" : email.trim()).orElse(null);
        if (u == null || !PasswordHasher.verifier(motDePasse, u.getMotDePasseHash())) {
            throw new BusinessException("Email ou mot de passe incorrect.");
        }
        if (!u.isActif()) {
            throw new BusinessException("Ce compte est désactivé.");
        }
        return u;
    }

    // ---------- Lecture ----------

    public Optional<Utilisateur> trouver(Long id) {
        return id == null ? Optional.empty() : dao.findById(id);
    }

    public List<Utilisateur> lister() {
        return dao.findAll().stream()
                .sorted(Comparator.comparing(Utilisateur::getNom, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    public Optional<Utilisateur> premierAdminActif() {
        return dao.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN && u.isActif())
                .findFirst();
    }

    // ---------- Écriture ----------

    public Utilisateur creer(String nom, String email, String telephone, String motDePasse, Role role) {
        nom = nomValide(nom);
        email = emailValide(email);
        telephone = telephoneValide(telephone);
        if (role == null) throw new BusinessException("Choisissez un rôle.");
        verifierMotDePasse(motDePasse);
        verifierEmailLibre(email, null);

        Utilisateur u = new Utilisateur();
        u.setNom(nom);
        u.setEmail(email);
        u.setTelephone(telephone);
        u.setRole(role);
        u.setMotDePasseHash(PasswordHasher.hash(motDePasse));
        return dao.save(u);
    }

    public Utilisateur modifierProfil(Long id, String nom, String email, String telephone,
                                      boolean archivageAuto, boolean notificationsSysteme) {
        Utilisateur u = existant(id);
        u.setNom(nomValide(nom));
        String emailNormalise = emailValide(email);
        verifierEmailLibre(emailNormalise, u.getId());
        u.setEmail(emailNormalise);
        u.setTelephone(telephoneValide(telephone));
        u.setArchivageAuto(archivageAuto);
        u.setNotificationsSysteme(notificationsSysteme);
        return dao.save(u);
    }

    public Utilisateur changerPhoto(Long id, String nomFichier) {
        Utilisateur u = existant(id);
        u.setPhoto(nomFichier);
        return dao.save(u);
    }

    public void changerMotDePasse(Long id, String ancien, String nouveau, String confirmation) {
        Utilisateur u = existant(id);
        if (!PasswordHasher.verifier(ancien, u.getMotDePasseHash())) {
            throw new BusinessException("Le mot de passe actuel est incorrect.");
        }
        verifierMotDePasse(nouveau);
        if (!nouveau.equals(confirmation)) {
            throw new BusinessException("La confirmation ne correspond pas au nouveau mot de passe.");
        }
        u.setMotDePasseHash(PasswordHasher.hash(nouveau));
        dao.save(u);
    }

    /** Active ou désactive un compte. On ne peut pas se désactiver soi-même ni le dernier admin actif. */
    public void basculerActif(Long id, Long idCourant) {
        Utilisateur u = existant(id);
        if (u.getId().equals(idCourant)) {
            throw new BusinessException("Vous ne pouvez pas désactiver votre propre compte.");
        }
        if (u.isActif() && u.getRole() == Role.ADMIN) {
            long autresAdmins = dao.findAll().stream()
                    .filter(x -> x.getRole() == Role.ADMIN && x.isActif() && !x.getId().equals(u.getId()))
                    .count();
            if (autresAdmins == 0) {
                throw new BusinessException("Impossible : c'est le dernier administrateur actif.");
            }
        }
        u.setActif(!u.isActif());
        dao.save(u);
    }

    // ---------- Validation ----------

    private Utilisateur existant(Long id) {
        return trouver(id).orElseThrow(() -> new BusinessException("Compte introuvable."));
    }

    private String nomValide(String nom) {
        if (nom == null || nom.isBlank()) throw new BusinessException("Le nom est obligatoire.");
        return nom.trim();
    }

    private String emailValide(String email) {
        if (email == null || !EMAIL.matcher(email.trim()).matches()) {
            throw new BusinessException("L'adresse e-mail n'est pas valide.");
        }
        return email.trim();
    }

    private String telephoneValide(String telephone) {
        if (telephone == null || !TELEPHONE.matcher(telephone.trim()).matches()) {
            throw new BusinessException("Le numéro de téléphone n'est pas valide.");
        }
        return telephone.trim();
    }

    private void verifierMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < MOT_DE_PASSE_MIN) {
            throw new BusinessException("Le mot de passe doit contenir au moins " + MOT_DE_PASSE_MIN + " caractères.");
        }
    }

    private void verifierEmailLibre(String email, Long idCourant) {
        boolean pris = dao.findByEmail(email)
                .filter(autre -> !autre.getId().equals(idCourant))
                .isPresent();
        if (pris) throw new BusinessException("Cette adresse e-mail est déjà utilisée.");
    }
}