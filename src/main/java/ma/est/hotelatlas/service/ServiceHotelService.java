package ma.est.hotelatlas.service;

import java.math.BigDecimal;
import java.util.List;
import ma.est.hotelatlas.modele.ServiceHotel;

/**
 * Contrat de gestion des services hôteliers.
 */
public interface ServiceHotelService {
    List<ServiceHotel> listerTous();

    ServiceHotel creer(String nom, String description, BigDecimal prix, String imageUrl);

    void supprimer(int id);
}
