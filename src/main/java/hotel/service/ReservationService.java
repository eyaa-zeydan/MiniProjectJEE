package hotel.service;

import hotel.dao.ChambreDao;
import hotel.dao.ClientDao;
import hotel.dao.ReservationDao;
import hotel.model.Chambre;
import hotel.model.Client;
import hotel.model.Reservation;
import hotel.model.ReservationView;
import hotel.model.Statut;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Optional;
import java.util.stream.Collectors;

public class ReservationService {

    private final ReservationDao reservationDao;
    private final ChambreDao chambreDao;
    private final ClientDao clientDao;

    public ReservationService(ReservationDao reservationDao, ChambreDao chambreDao, ClientDao clientDao) {
        this.reservationDao = reservationDao;
        this.chambreDao = chambreDao;
        this.clientDao = clientDao;
    }

    // ---------- Lecture ----------

    public List<ReservationView> lister() {
        return reservationDao.findAll().stream()
                .map(this::enrichir)
                .sorted(Comparator.comparing(ReservationView::getDateDebut).reversed())
                .collect(Collectors.toList());
    }

    /** Les demandes d'un statut, les plus récentes d'abord. */
    public List<ReservationView> listerParStatut(Statut statut) {
        return reservationDao.findAll().stream()
                .filter(r -> r.getStatut() == statut)
                .map(this::enrichir)
                .sorted(Comparator.comparing(ReservationView::getDateDemande,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    public long compter(Statut statut) {
        return reservationDao.findAll().stream().filter(r -> r.getStatut() == statut).count();
    }

    public Optional<Reservation> trouver(Long id) {
        return reservationDao.findById(id);
    }

    // ---------- Écriture ----------

    public Reservation enregistrer(Reservation r) {
        if (r.getChambreId() == null) throw new BusinessException("Choisissez une chambre.");
        if (r.getClientId() == null) throw new BusinessException("Choisissez un client.");

        Chambre chambre = chambreDao.findById(r.getChambreId())
                .orElseThrow(() -> new BusinessException("Chambre introuvable."));
        clientDao.findById(r.getClientId())
                .orElseThrow(() -> new BusinessException("Client introuvable."));

        if (r.getDateDebut() == null || r.getDateFin() == null) {
            throw new BusinessException("Les dates d'arrivée et de départ sont obligatoires.");
        }
        if (!r.getDateFin().isAfter(r.getDateDebut())) {
            throw new BusinessException("La date de départ doit être après la date d'arrivée.");
        }
        if (r.getStatut() == null) r.setStatut(Statut.CONFIRMEE);

        if (r.getStatut() == Statut.CONFIRMEE) {
            verifierDisponibilite(r, chambre);
        }
        return reservationDao.save(r);
    }

    /** Admin : accepte une demande EN_ATTENTE (vérifie le chevauchement). */
    public void accepter(Long id) {
        Reservation r = trouverEnAttente(id);
        Chambre chambre = chambreDao.findById(r.getChambreId())
                .orElseThrow(() -> new BusinessException("Chambre introuvable."));
        verifierDisponibilite(r, chambre);
        r.setStatut(Statut.CONFIRMEE);
        r.setMotifRefus(null);
        reservationDao.save(r);
    }

    /** Admin : refuse une demande EN_ATTENTE (motif facultatif). */
    public void refuser(Long id, String motif) {
        Reservation r = trouverEnAttente(id);
        r.setStatut(Statut.REFUSEE);
        r.setMotifRefus(motif == null || motif.isBlank() ? null : motif.trim());
        reservationDao.save(r);
    }

    public void annuler(Long id) {
        Reservation r = reservationDao.findById(id)
                .orElseThrow(() -> new BusinessException("Réservation introuvable."));
        r.setStatut(Statut.ANNULEE);
        reservationDao.save(r);
    }

    public void supprimer(Long id) {
        reservationDao.delete(id);
    }

    // ---------- Dashboard ----------

    public Map<String, Object> statistiques() {
        LocalDate aujourdhui = LocalDate.now();
        List<Reservation> confirmees = reservationDao.findAll().stream()
                .filter(r -> r.getStatut() == Statut.CONFIRMEE)
                .toList();

        long occupees = confirmees.stream()
                .filter(r -> !r.getDateDebut().isAfter(aujourdhui) && r.getDateFin().isAfter(aujourdhui))
                .map(Reservation::getChambreId)
                .distinct()
                .count();

        double revenu = confirmees.stream().mapToDouble(r -> enrichir(r).getTotal()).sum();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("chambres", chambreDao.findAll().size());
        stats.put("clients", clientDao.findAll().size());
        stats.put("reservations", confirmees.size());
        stats.put("occupees", occupees);
        stats.put("revenu", revenu);
        stats.put("enAttente", compter(Statut.EN_ATTENTE));
        return stats;
    }

    public List<ReservationView> prochainesArrivees(int limite) {
        LocalDate aujourdhui = LocalDate.now();
        return reservationDao.findAll().stream()
                .filter(r -> r.getStatut() == Statut.CONFIRMEE && !r.getDateDebut().isBefore(aujourdhui))
                .sorted(Comparator.comparing(Reservation::getDateDebut))
                .limit(limite)
                .map(this::enrichir)
                .collect(Collectors.toList());
    }

    // ---------- Outils privés ----------

    private Reservation trouverEnAttente(Long id) {
        if (id == null) throw new BusinessException("Demande introuvable.");
        Reservation r = reservationDao.findById(id)
                .orElseThrow(() -> new BusinessException("Demande introuvable."));
        if (r.getStatut() != Statut.EN_ATTENTE) {
            throw new BusinessException("Cette demande a déjà été traitée.");
        }
        return r;
    }

    /** Pas de chevauchement avec une réservation CONFIRMEE de la même chambre. */
    private void verifierDisponibilite(Reservation r, Chambre chambre) {
        if (!chambre.isActive()) {
            throw new BusinessException("La chambre " + chambre.getNumero() + " est désactivée.");
        }
        for (Reservation autre : reservationDao.findByChambre(r.getChambreId())) {
            if (autre.getId() != null && autre.getId().equals(r.getId())) continue;
            if (autre.getStatut() != Statut.CONFIRMEE) continue;

            boolean chevauche = r.getDateDebut().isBefore(autre.getDateFin())
                             && autre.getDateDebut().isBefore(r.getDateFin());
            if (chevauche) {
                throw new BusinessException("La chambre " + chambre.getNumero()
                        + " est déjà réservée du " + autre.getDateDebut()
                        + " au " + autre.getDateFin() + ".");
            }
        }
    }

    private ReservationView enrichir(Reservation r) {
        Optional<Chambre> chambre = chambreDao.findById(r.getChambreId());
        Optional<Client> client = clientDao.findById(r.getClientId());
        long nuits = ChronoUnit.DAYS.between(r.getDateDebut(), r.getDateFin());
        double total = (r.getPrixTotal() != null && r.getPrixTotal() > 0)
                ? r.getPrixTotal()
                : chambre.map(c -> c.getPrix() * nuits).orElse(0.0);

        return new ReservationView(r,
                chambre.map(Chambre::getNumero).orElse("?"),
                chambre.map(Chambre::getType).orElse("?"),
                client.map(Client::getNomComplet).orElse("?"),
                client.map(Client::getEmail).orElse(""),
                client.map(Client::getTelephone).orElse(""),
                nuits, total);
    }
}