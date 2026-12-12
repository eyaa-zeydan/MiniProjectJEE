package ma.est.hotelatlas.dao;

import java.util.List;
import java.util.Optional;
import ma.est.hotelatlas.modele.ServiceHotel;

/**
 * Contrat d'accès aux données des services de l'hôtel.
 */
public interface ServiceHotelDao {
    List<ServiceHotel> listerTous();

    List<ServiceHotel> trouverParIds(List<Integer> ids);

    Optional<ServiceHotel> trouverParId(int id);

    Optional<ServiceHotel> trouverParNom(String nom);

    int creer(ServiceHotel service);

    void modifier(ServiceHotel service);

    void supprimer(int id);
}
