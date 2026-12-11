package ma.est.hotelatlas.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import ma.est.hotelatlas.modele.Reservation;
import ma.est.hotelatlas.modele.TableauBord;

/**
 * Contrat d'accès aux données des réservations et indicateurs de gestion.
 */
public interface ReservationDao {
    int creer(Reservation reservation, List<Integer> serviceIds);

    Optional<Reservation> trouverParId(int id);

    List<Reservation> listerParUtilisateur(int utilisateurId);

    List<Reservation> listerToutes(String statutFiltre, String rechercheClient);

    boolean existeChevauchement(int chambreId, LocalDate dateArrivee, LocalDate dateDepart);

    boolean chambreAReservationActive(int chambreId);

    boolean serviceEstUtilise(int serviceId);

    void mettreAJourStatut(int reservationId, String nouveauStatut);

    TableauBord calculerIndicateurs();
}
