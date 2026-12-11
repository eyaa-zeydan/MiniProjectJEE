package ma.est.hotelatlas.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import ma.est.hotelatlas.modele.Chambre;
import ma.est.hotelatlas.modele.TypeChambre;

/**
 * Contrat de gestion des chambres et de leurs catégories.
 */
public interface ChambreService {
    List<TypeChambre> listerTypes();

    List<Chambre> listerToutes();

    List<Chambre> listerVedettes(int limite);

    List<Chambre> rechercher(String motCle, Integer typeId, BigDecimal prixMax,
                             Integer capaciteMin, boolean uniquementDisponibles);

    Optional<Chambre> trouverParId(int id);

    Chambre enregistrer(Integer id, String numero, int typeId, String description,
                        BigDecimal prixNuit, int capacite, String imageUrl, boolean disponible);

    void supprimer(int id);
}
