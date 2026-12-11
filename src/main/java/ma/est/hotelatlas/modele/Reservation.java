package ma.est.hotelatlas.modele;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Représente une réservation effectuée par un client pour une chambre.
 */
public class Reservation {
    private int id;
    private int utilisateurId;
    private String clientNomComplet;
    private String clientEmail;
    private int chambreId;
    private String chambreNumero;
    private String chambreType;
    private String chambreImageUrl;
    private LocalDate dateArrivee;
    private LocalDate dateDepart;
    private int nbPersonnes;
    private BigDecimal prixTotal;
    private String statut;
    private String commentaire;
    private LocalDateTime dateReservation;
    private List<ServiceHotel> services = new ArrayList<>();

    public Reservation() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(int utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public String getClientNomComplet() {
        return clientNomComplet;
    }

    public void setClientNomComplet(String clientNomComplet) {
        this.clientNomComplet = clientNomComplet;
    }

    public String getClientEmail() {
        return clientEmail;
    }

    public void setClientEmail(String clientEmail) {
        this.clientEmail = clientEmail;
    }

    public int getChambreId() {
        return chambreId;
    }

    public void setChambreId(int chambreId) {
        this.chambreId = chambreId;
    }

    public String getChambreNumero() {
        return chambreNumero;
    }

    public void setChambreNumero(String chambreNumero) {
        this.chambreNumero = chambreNumero;
    }

    public String getChambreType() {
        return chambreType;
    }

    public void setChambreType(String chambreType) {
        this.chambreType = chambreType;
    }

    public String getChambreImageUrl() {
        return chambreImageUrl;
    }

    public void setChambreImageUrl(String chambreImageUrl) {
        this.chambreImageUrl = chambreImageUrl;
    }

    public LocalDate getDateArrivee() {
        return dateArrivee;
    }

    public void setDateArrivee(LocalDate dateArrivee) {
        this.dateArrivee = dateArrivee;
    }

    public LocalDate getDateDepart() {
        return dateDepart;
    }

    public void setDateDepart(LocalDate dateDepart) {
        this.dateDepart = dateDepart;
    }

    public long getNombreNuits() {
        if (dateArrivee == null || dateDepart == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dateArrivee, dateDepart);
    }

    public int getNbPersonnes() {
        return nbPersonnes;
    }

    public void setNbPersonnes(int nbPersonnes) {
        this.nbPersonnes = nbPersonnes;
    }

    public BigDecimal getPrixTotal() {
        return prixTotal;
    }

    public void setPrixTotal(BigDecimal prixTotal) {
        this.prixTotal = prixTotal;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getStatutLibelle() {
        if ("confirmee".equals(statut)) {
            return "Confirmée";
        }
        if ("annulee".equals(statut)) {
            return "Annulée";
        }
        return "En attente";
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public LocalDateTime getDateReservation() {
        return dateReservation;
    }

    public void setDateReservation(LocalDateTime dateReservation) {
        this.dateReservation = dateReservation;
    }

    public List<ServiceHotel> getServices() {
        return services;
    }

    public void setServices(List<ServiceHotel> services) {
        this.services = services == null ? new ArrayList<>() : services;
    }
}
