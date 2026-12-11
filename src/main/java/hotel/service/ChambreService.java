package hotel.service;

import hotel.dao.ChambreDao;
import hotel.dao.ReservationDao;
import hotel.model.Chambre;
import hotel.model.ChambreView;
import hotel.model.Reservation;
import hotel.model.Statut;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class ChambreService {

    private final ChambreDao chambreDao;
    private final ReservationDao reservationDao;

    public ChambreService(ChambreDao chambreDao, ReservationDao reservationDao) {
        this.chambreDao = chambreDao;
        this.reservationDao = reservationDao;
    }

    public List<ChambreView> lister() {
        Set<Long> occupees = chambresOccupeesAujourdhui();
        return chambreDao.findAll().stream()
                .sorted(Comparator.comparing(Chambre::getNumero))
                .map(c -> new ChambreView(c, etat(c, occupees)))
                .collect(Collectors.toList());
    }

    public Optional<Chambre> trouver(Long id) {
        return id == null ? Optional.empty() : chambreDao.findById(id);
    }

    public Chambre enregistrer(Chambre c) {
        if (c.getNumero() == null || c.getNumero().isBlank()) {
            throw new BusinessException("Le numéro de la chambre est obligatoire.");
        }
        c.setNumero(c.getNumero().trim());
        if (c.getType() == null || !Chambre.TYPES.contains(c.getType())) {
            throw new BusinessException("Choisissez un type de chambre valide.");
        }
        if (c.getPrix() <= 0) {
            throw new BusinessException("Le prix par nuit doit être supérieur à 0.");
        }
        boolean doublon = chambreDao.findByNumero(c.getNumero())
                .filter(autre -> !autre.getId().equals(c.getId()))
                .isPresent();
        if (doublon) {
            throw new BusinessException("Une chambre avec le numéro " + c.getNumero() + " existe déjà.");
        }
        return chambreDao.save(c);
    }

    /** Active ou désactive. On ne désactive pas une chambre qui a des réservations confirmées en cours ou à venir. */
    public void basculer(Long id) {
        Chambre c = trouver(id).orElseThrow(() -> new BusinessException("Chambre introuvable."));
        if (c.isActive()) {
            LocalDate aujourdhui = LocalDate.now();
            boolean reservee = reservationDao.findByChambre(c.getId()).stream()
                    .anyMatch(r -> r.getStatut() == Statut.CONFIRMEE && r.getDateFin().isAfter(aujourdhui));
            if (reservee) {
                throw new BusinessException("Impossible de désactiver la chambre " + c.getNumero()
                        + " : des réservations confirmées sont en cours ou à venir.");
            }
        }
        c.setActive(!c.isActive());
        chambreDao.save(c);
    }

    public void supprimer(Long id) {
        Chambre c = trouver(id).orElseThrow(() -> new BusinessException("Chambre introuvable."));
        if (reservationDao.existsByChambre(c.getId())) {
            throw new BusinessException("Impossible de supprimer la chambre " + c.getNumero()
                    + " : elle a des réservations. Désactivez-la plutôt.");
        }
        chambreDao.delete(c.getId());
    }

    private Set<Long> chambresOccupeesAujourdhui() {
        LocalDate aujourdhui = LocalDate.now();
        return reservationDao.findAll().stream()
                .filter(r -> r.getStatut() == Statut.CONFIRMEE
                        && !r.getDateDebut().isAfter(aujourdhui)
                        && r.getDateFin().isAfter(aujourdhui))
                .map(Reservation::getChambreId)
                .collect(Collectors.toSet());
    }

    private String etat(Chambre c, Set<Long> occupees) {
        if (!c.isActive()) return "DESACTIVEE";
        return occupees.contains(c.getId()) ? "OCCUPEE" : "DISPONIBLE";
    }
}