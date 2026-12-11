package hotel.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReservationView {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Reservation reservation;
    private final String chambreNumero;
    private final String chambreType;
    private final String clientNom;
    private final String clientEmail;
    private final String clientTelephone;
    private final long nuits;
    private final double total;

    public ReservationView(Reservation reservation, String chambreNumero, String chambreType,
                           String clientNom, String clientEmail, String clientTelephone,
                           long nuits, double total) {
        this.reservation = reservation;
        this.chambreNumero = chambreNumero;
        this.chambreType = chambreType;
        this.clientNom = clientNom;
        this.clientEmail = clientEmail;
        this.clientTelephone = clientTelephone;
        this.nuits = nuits;
        this.total = total;
    }

    public Long getId() { return reservation.getId(); }
    public LocalDate getDateDebut() { return reservation.getDateDebut(); }
    public LocalDate getDateFin() { return reservation.getDateFin(); }
    public Statut getStatut() { return reservation.getStatut(); }
    public LocalDateTime getDateDemande() { return reservation.getDateDemande(); }
    public String getMotifRefus() { return reservation.getMotifRefus(); }

    public String getDateDemandeAffichage() {
        return reservation.getDateDemande() == null ? "" : reservation.getDateDemande().format(FMT);
    }

    public String getChambreNumero() { return chambreNumero; }
    public String getChambreType() { return chambreType; }
    public String getClientNom() { return clientNom; }
    public String getClientEmail() { return clientEmail; }
    public String getClientTelephone() { return clientTelephone; }
    public long getNuits() { return nuits; }
    public double getTotal() { return total; }
}