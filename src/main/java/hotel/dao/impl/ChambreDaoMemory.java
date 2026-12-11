package hotel.dao.impl;

import hotel.dao.ChambreDao;
import hotel.model.Chambre;

import java.util.Optional;

public class ChambreDaoMemory extends MemoryDao<Chambre> implements ChambreDao {

    @Override
    protected Long getId(Chambre c) {
        return c.getId();
    }

    @Override
    protected void setId(Chambre c, Long id) {
        c.setId(id);
    }

    @Override
    public Optional<Chambre> findByNumero(String numero) {
        return store.values().stream()
                .filter(c -> c.getNumero().equalsIgnoreCase(numero))
                .findFirst();
    }
}