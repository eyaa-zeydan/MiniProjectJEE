package ma.est.hotelatlas.service;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelatlas.modele.Reservation;
import ma.est.hotelatlas.modele.TableauBord;

/**
 * Contrat de gestion des réservations et des indicateurs de tableau de bord.
 */
public interface ReservationService {
    Reservation reserver(int utilisateurId, int chambreId, LocalDate dateArrivee,
                         LocalDate dateDepart, int nbPersonnes, List<Integer> serviceIds,
                         String commentaire);

    List<Reservation> listerPourClient(int utilisateurId);

    List<Reservation> listerToutes(String statutFiltre, String rechercheClient);

    void annulerParClient(int reservationId, int utilisateurId);

    void changerStatutAdmin(int reservationId, String nouveauStatut);

    TableauBord calculerIndicateurs();
}
