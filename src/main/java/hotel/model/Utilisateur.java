package hotel.model;

import java.time.LocalDateTime;

/** Un compte : administrateur de l'hôtel ou client. */
public class Utilisateur {
    private Long id;
    private String nom;
    private String email;
    private String telephone;
    private String motDePasseHash;
    private Role role = Role.CLIENT;
    private boolean actif = true;
    private String photo;                         // nom du fichier image (jamais l'image elle-même)
    private boolean archivageAuto = true;
    private boolean notificationsSysteme = true;
    private LocalDateTime dateCreation = LocalDateTime.now();

    public Utilisateur() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getMotDePasseHash() { return motDePasseHash; }
    public void setMotDePasseHash(String motDePasseHash) { this.motDePasseHash = motDePasseHash; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }

    public boolean isArchivageAuto() { return archivageAuto; }
    public void setArchivageAuto(boolean archivageAuto) { this.archivageAuto = archivageAuto; }

    public boolean isNotificationsSysteme() { return notificationsSysteme; }
    public void setNotificationsSysteme(boolean notificationsSysteme) { this.notificationsSysteme = notificationsSysteme; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    /** Première lettre du nom, pour l'avatar quand il n'y a pas de photo. */
    public String getInitiale() {
        return nom == null || nom.isBlank() ? "?" : nom.trim().substring(0, 1).toUpperCase();
    }
}