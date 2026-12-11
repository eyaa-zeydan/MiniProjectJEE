package hotel.dao;

import hotel.model.Chambre;

import java.util.Optional;

public interface ChambreDao extends CrudDao<Chambre> {

    Optional<Chambre> findByNumero(String numero);
}