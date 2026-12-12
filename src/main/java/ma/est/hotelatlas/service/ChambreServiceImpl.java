package ma.est.hotelatlas.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ma.est.hotelatlas.dao.ChambreDao;
import ma.est.hotelatlas.dao.ReservationDao;
import ma.est.hotelatlas.dao.TypeChambreDao;
import ma.est.hotelatlas.modele.Chambre;
import ma.est.hotelatlas.modele.TypeChambre;

/**
 * Implémentation des règles métier pour la gestion des chambres.
 */
public class ChambreServiceImpl implements ChambreService {
    private static final String IMAGE_DEFAUT =
            "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=900&q=80";

    private final ChambreDao chambreDao;
    private final TypeChambreDao typeChambreDao;
    private final ReservationDao reservationDao;

    public ChambreServiceImpl(ChambreDao chambreDao, TypeChambreDao typeChambreDao, ReservationDao reservationDao) {
        this.chambreDao = chambreDao;
        this.typeChambreDao = typeChambreDao;
        this.reservationDao = reservationDao;
    }

    @Override
    public List<TypeChambre> listerTypes() {
        return typeChambreDao.listerTous();
    }

    @Override
    public List<Chambre> listerToutes() {
        return chambreDao.listerToutes();
    }

    @Override
    public List<Chambre> listerVedettes(int limite) {
        return chambreDao.listerVedettes(limite);
    }

    @Override
    public List<Chambre> rechercher(String motCle, Integer typeId, BigDecimal prixMax,
                                    Integer capaciteMin, boolean uniquementDisponibles) {
        return chambreDao.rechercher(motCle, typeId, prixMax, capaciteMin, uniquementDisponibles);
    }

    @Override
    public Optional<Chambre> trouverParId(int id) {
        return chambreDao.trouverParId(id);
    }

    @Override
    public Chambre enregistrer(Integer id, String numero, int typeId, String description,
                               BigDecimal prixNuit, int capacite, String imageUrl, boolean disponible) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        String numNet = numero == null ? "" : numero.trim();
        String descNet = description == null ? "" : description.trim();
        String imgNet = imageUrl == null ? "" : imageUrl.trim();

        if (numNet.isEmpty() || numNet.length() > 10) {
            erreurs.put("numero", "Le numéro de chambre est obligatoire (10 caractères maximum).");
        } else {
            Optional<Chambre> existante = chambreDao.trouverParNumero(numNet);
            if (existante.isPresent() && (id == null || existante.get().getId() != id)) {
                erreurs.put("numero", "Ce numéro de chambre est déjà attribué.");
            }
        }
        if (typeChambreDao.trouverParId(typeId).isEmpty()) {
            erreurs.put("typeId", "Veuillez sélectionner une catégorie valide.");
        }
        if (descNet.length() < 10) {
            erreurs.put("description", "La description doit contenir au moins 10 caractères.");
        }
        if (prixNuit == null || prixNuit.compareTo(BigDecimal.ZERO) <= 0) {
            erreurs.put("prixNuit", "Le tarif par nuit doit être strictement positif.");
        }
        if (capacite < 1 || capacite > 10) {
            erreurs.put("capacite", "La capacité doit être comprise entre 1 et 10 personnes.");
        }
        if (imgNet.isEmpty()) {
            imgNet = IMAGE_DEFAUT;
        } else if (!imgNet.startsWith("http://") && !imgNet.startsWith("https://") && !imgNet.startsWith("/")) {
            erreurs.put("imageUrl", "L'URL de l'image doit commencer par http://, https:// ou /.");
        }

        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }

        Chambre chambre = new Chambre();
        chambre.setNumero(numNet);
        chambre.setTypeId(typeId);
        chambre.setDescription(descNet);
        chambre.setPrixNuit(prixNuit);
        chambre.setCapacite(capacite);
        chambre.setImageUrl(imgNet);
        chambre.setDisponible(disponible);

        if (id == null || id <= 0) {
            chambreDao.creer(chambre);
        } else {
            if (chambreDao.trouverParId(id).isEmpty()) {
                throw new ValidationException("La chambre demandée est introuvable.");
            }
            chambre.setId(id);
            chambreDao.modifier(chambre);
        }
        return chambre;
    }

    @Override
    public void supprimer(int id) {
        if (chambreDao.trouverParId(id).isEmpty()) {
            throw new ValidationException("La chambre demandée est introuvable.");
        }
        if (reservationDao.chambreAReservationActive(id)) {
            throw new ValidationException(
                    "Impossible de supprimer cette chambre car elle possède des réservations en attente ou confirmées.");
        }
        chambreDao.supprimer(id);
    }
}
