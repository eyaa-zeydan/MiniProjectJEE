package ma.est.hotelatlas.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ma.est.hotelatlas.dao.ChambreDao;
import ma.est.hotelatlas.dao.ReservationDao;
import ma.est.hotelatlas.dao.ServiceHotelDao;
import ma.est.hotelatlas.modele.Chambre;
import ma.est.hotelatlas.modele.Reservation;
import ma.est.hotelatlas.modele.ServiceHotel;
import ma.est.hotelatlas.modele.TableauBord;

/**
 * Implémentation des règles métier liées aux réservations :
 * - Aucun chevauchement de dates sur une même chambre (règle obligatoire)
 * - Respect de la disponibilité et de la capacité maximale de la chambre
 * - Calcul intégral du prix total côté serveur
 */
public class ReservationServiceImpl implements ReservationService {
    private static final Set<String> STATUTS_VALIDES = Set.of("en_attente", "confirmee", "annulee");

    private final ReservationDao reservationDao;
    private final ChambreDao chambreDao;
    private final ServiceHotelDao serviceDao;

    public ReservationServiceImpl(ReservationDao reservationDao, ChambreDao chambreDao, ServiceHotelDao serviceDao) {
        this.reservationDao = reservationDao;
        this.chambreDao = chambreDao;
        this.serviceDao = serviceDao;
    }

    @Override
    public Reservation reserver(int utilisateurId, int chambreId, LocalDate dateArrivee,
                                LocalDate dateDepart, int nbPersonnes, List<Integer> serviceIds,
                                String commentaire) {
        Map<String, String> erreurs = new LinkedHashMap<>();

        Chambre chambre = chambreDao.trouverParId(chambreId).orElse(null);
        if (chambre == null) {
            erreurs.put("chambreId", "Veuillez sélectionner une chambre valide.");
        } else if (!chambre.isDisponible()) {
            erreurs.put("chambreId", "Cette chambre est actuellement hors service ou indisponible à la réservation.");
        }

        LocalDate aujourdHui = LocalDate.now();
        if (dateArrivee == null) {
            erreurs.put("dateArrivee", "La date d'arrivée est obligatoire.");
        } else if (dateArrivee.isBefore(aujourdHui)) {
            erreurs.put("dateArrivee", "La date d'arrivée ne peut pas être antérieure à aujourd'hui.");
        }

        if (dateDepart == null) {
            erreurs.put("dateDepart", "La date de départ est obligatoire.");
        } else if (dateArrivee != null && !dateDepart.isAfter(dateArrivee)) {
            erreurs.put("dateDepart", "La date de départ doit être postérieure à la date d'arrivée.");
        }

        if (nbPersonnes < 1) {
            erreurs.put("nbPersonnes", "Le nombre de personnes doit être au moins 1.");
        } else if (chambre != null && nbPersonnes > chambre.getCapacite()) {
            erreurs.put("nbPersonnes",
                    "Cette chambre accueille au maximum " + chambre.getCapacite() + " personne(s).");
        }

        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }

        // Règle métier obligatoire : pas de chevauchement de dates pour une même chambre
        if (reservationDao.existeChevauchement(chambreId, dateArrivee, dateDepart)) {
            throw new ValidationException(
                    "Cette chambre est déjà réservée sur les dates sélectionnées. Veuillez choisir d'autres dates ou une autre chambre.");
        }

        long nuits = ChronoUnit.DAYS.between(dateArrivee, dateDepart);
        BigDecimal total = chambre.getPrixNuit().multiply(BigDecimal.valueOf(nuits));

        List<ServiceHotel> servicesChoisis = serviceDao.trouverParIds(serviceIds);
        for (ServiceHotel service : servicesChoisis) {
            total = total.add(service.getPrix());
        }

        Reservation reservation = new Reservation();
        reservation.setUtilisateurId(utilisateurId);
        reservation.setChambreId(chambreId);
        reservation.setDateArrivee(dateArrivee);
        reservation.setDateDepart(dateDepart);
        reservation.setNbPersonnes(nbPersonnes);
        reservation.setPrixTotal(total);
        reservation.setStatut("en_attente");
        String commNet = commentaire == null ? "" : commentaire.trim();
        reservation.setCommentaire(commNet.length() > 255 ? commNet.substring(0, 255) : commNet);

        List<Integer> idsValides = servicesChoisis.stream().map(ServiceHotel::getId).toList();
        reservationDao.creer(reservation, idsValides);
        return reservation;
    }

    @Override
    public List<Reservation> listerPourClient(int utilisateurId) {
        return reservationDao.listerParUtilisateur(utilisateurId);
    }

    @Override
    public List<Reservation> listerToutes(String statutFiltre, String rechercheClient) {
        return reservationDao.listerToutes(statutFiltre, rechercheClient);
    }

    @Override
    public void annulerParClient(int reservationId, int utilisateurId) {
        Reservation reservation = reservationDao.trouverParId(reservationId)
                .orElseThrow(() -> new ValidationException("Réservation introuvable."));

        if (reservation.getUtilisateurId() != utilisateurId) {
            throw new ValidationException("Vous n'êtes pas autorisé à annuler cette réservation.");
        }
        if ("annulee".equals(reservation.getStatut())) {
            throw new ValidationException("Cette réservation est déjà annulée.");
        }
        reservationDao.mettreAJourStatut(reservationId, "annulee");
    }

    @Override
    public void changerStatutAdmin(int reservationId, String nouveauStatut) {
        if (nouveauStatut == null || !STATUTS_VALIDES.contains(nouveauStatut)) {
            throw new ValidationException("Statut de réservation invalide.");
        }
        Reservation reservation = reservationDao.trouverParId(reservationId)
                .orElseThrow(() -> new ValidationException("Réservation introuvable."));

        // Empêcher la réactivation si un autre séjour actif occupe désormais les mêmes dates
        if ("annulee".equals(reservation.getStatut()) && !"annulee".equals(nouveauStatut)) {
            if (reservationDao.existeChevauchement(
                    reservation.getChambreId(), reservation.getDateArrivee(), reservation.getDateDepart())) {
                throw new ValidationException(
                        "Impossible de réactiver cette réservation : la chambre est déjà réservée sur cette période.");
            }
        }
        reservationDao.mettreAJourStatut(reservationId, nouveauStatut);
    }

    @Override
    public TableauBord calculerIndicateurs() {
        return reservationDao.calculerIndicateurs();
    }
}
