package hotel.dao.impl;

import hotel.dao.ClientDao;
import hotel.model.Client;

import java.util.Optional;

public class ClientDaoMemory extends MemoryDao<Client> implements ClientDao {

    @Override
    protected Long getId(Client c) {
        return c.getId();
    }

    @Override
    protected void setId(Client c, Long id) {
        c.setId(id);
    }

    @Override
    public Optional<Client> findByEmail(String email) {
        return store.values().stream()
                .filter(c -> c.getEmail() != null && c.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }
}