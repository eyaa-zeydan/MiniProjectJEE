package ma.est.hotelatlas.modele;

import java.math.BigDecimal;

/**
 * Regroupe les indicateurs statistiques calculés en base pour le tableau de bord administrateur.
 */
public class TableauBord {
    private int totalChambres;
    private int chambresDisponibles;
    private int totalClients;
    private int totalReservations;
    private int reservationsEnAttente;
    private int reservationsConfirmees;
    private BigDecimal chiffreAffaires = BigDecimal.ZERO;

    public int getTotalChambres() {
        return totalChambres;
    }

    public void setTotalChambres(int totalChambres) {
        this.totalChambres = totalChambres;
    }

    public int getChambresDisponibles() {
        return chambresDisponibles;
    }

    public void setChambresDisponibles(int chambresDisponibles) {
        this.chambresDisponibles = chambresDisponibles;
    }

    public int getTotalClients() {
        return totalClients;
    }

    public void setTotalClients(int totalClients) {
        this.totalClients = totalClients;
    }

    public int getTotalReservations() {
        return totalReservations;
    }

    public void setTotalReservations(int totalReservations) {
        this.totalReservations = totalReservations;
    }

    public int getReservationsEnAttente() {
        return reservationsEnAttente;
    }

    public void setReservationsEnAttente(int reservationsEnAttente) {
        this.reservationsEnAttente = reservationsEnAttente;
    }

    public int getReservationsConfirmees() {
        return reservationsConfirmees;
    }

    public void setReservationsConfirmees(int reservationsConfirmees) {
        this.reservationsConfirmees = reservationsConfirmees;
    }

    public BigDecimal getChiffreAffaires() {
        return chiffreAffaires;
    }

    public void setChiffreAffaires(BigDecimal chiffreAffaires) {
        this.chiffreAffaires = chiffreAffaires == null ? BigDecimal.ZERO : chiffreAffaires;
    }
}
