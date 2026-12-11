package hotel.dao;

import hotel.model.Reservation;

import java.util.List;

public interface ReservationDao extends CrudDao<Reservation> {

    List<Reservation> findByChambre(Long chambreId);

    boolean existsByChambre(Long chambreId);

    boolean existsByClient(Long clientId);
}