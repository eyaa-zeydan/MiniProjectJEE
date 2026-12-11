package hotel.dao.impl;

import hotel.dao.ReservationDao;
import hotel.model.Reservation;

import java.util.List;

public class ReservationDaoMemory extends MemoryDao<Reservation> implements ReservationDao {

    @Override
    protected Long getId(Reservation r) {
        return r.getId();
    }

    @Override
    protected void setId(Reservation r, Long id) {
        r.setId(id);
    }

    @Override
    public List<Reservation> findByChambre(Long chambreId) {
        return store.values().stream()
                .filter(r -> r.getChambreId().equals(chambreId))
                .toList();
    }

    @Override
    public boolean existsByChambre(Long chambreId) {
        return store.values().stream().anyMatch(r -> r.getChambreId().equals(chambreId));
    }

    @Override
    public boolean existsByClient(Long clientId) {
        return store.values().stream().anyMatch(r -> r.getClientId().equals(clientId));
    }
}