package ma.est.hotelatlas.dao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import ma.est.hotelatlas.modele.Chambre;

/**
 * Contrat d'accès aux données des chambres.
 */
public interface ChambreDao {
    List<Chambre> listerToutes();

    List<Chambre> listerVedettes(int limite);

    List<Chambre> rechercher(String motCle, Integer typeId, BigDecimal prixMax, Integer capaciteMin, boolean uniquementDisponibles);

    Optional<Chambre> trouverParId(int id);

    Optional<Chambre> trouverParNumero(String numero);

    int creer(Chambre chambre);

    void modifier(Chambre chambre);

    void supprimer(int id);
}
