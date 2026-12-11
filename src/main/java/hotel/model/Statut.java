package hotel.model;

public enum Statut {
    EN_ATTENTE("En attente"),
    CONFIRMEE("Confirmée"),
    REFUSEE("Refusée"),
    ANNULEE("Annulée");

    private final String libelle;

    Statut(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }
}