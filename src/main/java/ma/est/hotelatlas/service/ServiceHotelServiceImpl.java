package ma.est.hotelatlas.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ma.est.hotelatlas.dao.ReservationDao;
import ma.est.hotelatlas.dao.ServiceHotelDao;
import ma.est.hotelatlas.modele.ServiceHotel;

/**
 * Implémentation des règles métier pour les services de l'hôtel.
 */
public class ServiceHotelServiceImpl implements ServiceHotelService {
    private static final String IMAGE_DEFAUT =
            "https://images.unsplash.com/photo-1544161515-4ab6ce6db874?auto=format&fit=crop&w=900&q=80";

    private final ServiceHotelDao serviceDao;
    private final ReservationDao reservationDao;

    public ServiceHotelServiceImpl(ServiceHotelDao serviceDao, ReservationDao reservationDao) {
        this.serviceDao = serviceDao;
        this.reservationDao = reservationDao;
    }

    @Override
    public List<ServiceHotel> listerTous() {
        return serviceDao.listerTous();
    }

    @Override
    public ServiceHotel creer(String nom, String description, BigDecimal prix, String imageUrl) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        String nomNet = nom == null ? "" : nom.trim();
        String descNet = description == null ? "" : description.trim();
        String imgNet = imageUrl == null ? "" : imageUrl.trim();

        if (nomNet.length() < 2 || nomNet.length() > 100) {
            erreurs.put("nom", "Le nom du service doit contenir entre 2 et 100 caractères.");
        } else if (serviceDao.trouverParNom(nomNet).isPresent()) {
            erreurs.put("nom", "Un service portant ce nom existe déjà.");
        }
        if (descNet.length() < 10) {
            erreurs.put("description", "La description doit contenir au moins 10 caractères.");
        }
        if (prix == null || prix.compareTo(BigDecimal.ZERO) < 0) {
            erreurs.put("prix", "Le prix doit être positif ou nul.");
        }
        if (imgNet.isEmpty()) {
            imgNet = IMAGE_DEFAUT;
        } else if (!imgNet.startsWith("http://") && !imgNet.startsWith("https://") && !imgNet.startsWith("/")) {
            erreurs.put("imageUrl", "L'URL de l'image doit commencer par http://, https:// ou /.");
        }

        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }

        ServiceHotel s = new ServiceHotel();
        s.setNom(nomNet);
        s.setDescription(descNet);
        s.setPrix(prix);
        s.setImageUrl(imgNet);
        serviceDao.creer(s);
        return s;
    }

    @Override
    public void supprimer(int id) {
        if (serviceDao.trouverParId(id).isEmpty()) {
            throw new ValidationException("Ce service est introuvable.");
        }
        if (reservationDao.serviceEstUtilise(id)) {
            throw new ValidationException(
                    "Impossible de supprimer ce service car il est associé à des réservations existantes.");
        }
        serviceDao.supprimer(id);
    }
}
