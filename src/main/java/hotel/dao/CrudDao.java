package hotel.dao;

import java.util.List;
import java.util.Optional;

public interface CrudDao<T> {

    List<T> findAll();

    Optional<T> findById(Long id);

    /** Insère si l'id est null, sinon met à jour. Retourne l'objet avec son id. */
    T save(T entity);

    void delete(Long id);
}