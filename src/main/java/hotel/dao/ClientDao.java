package hotel.dao;

import hotel.model.Client;

import java.util.Optional;

public interface ClientDao extends CrudDao<Client> {

    Optional<Client> findByEmail(String email);
}