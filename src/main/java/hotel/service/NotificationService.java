package hotel.service;

import hotel.model.ReservationView;
import hotel.model.Statut;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/** Notifications de l'admin : les nouvelles demandes de réservation envoyées par les clients. */
public class NotificationService {

    private final ReservationService reservationService;

    // Moment où l'admin a ouvert la cloche (en mémoire pour l'instant).
    private final AtomicReference<LocalDateTime> derniereLecture =
            new AtomicReference<>(LocalDateTime.of(2000, 1, 1, 0, 0));

    public NotificationService(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /** Les demandes en attente les plus récentes (pour la liste de la cloche). */
    public List<ReservationView> recentes(int limite) {
        return reservationService.listerParStatut(Statut.EN_ATTENTE).stream()
                .limit(limite)
                .collect(Collectors.toList());
    }

    /** Nombre de demandes arrivées depuis la dernière lecture. */
    public long nonLues() {
        LocalDateTime vue = derniereLecture.get();
        return reservationService.listerParStatut(Statut.EN_ATTENTE).stream()
                .filter(d -> d.getDateDemande() != null && d.getDateDemande().isAfter(vue))
                .count();
    }

    public void marquerLues() {
        derniereLecture.set(LocalDateTime.now());
    }
}