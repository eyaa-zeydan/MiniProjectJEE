package ma.est.hotelatlas.dao;

import java.util.List;
import java.util.Optional;
import ma.est.hotelatlas.modele.TypeChambre;

/**
 * Contrat d'accès aux catégories de chambres.
 */
public interface TypeChambreDao {
    List<TypeChambre> listerTous();

    Optional<TypeChambre> trouverParId(int id);
}
