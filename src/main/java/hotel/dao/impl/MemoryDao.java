package hotel.dao.impl;

import hotel.dao.CrudDao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Base des DAO "en mémoire" : remplace temporairement MySQL.
 * Les données sont perdues à chaque redémarrage de Tomcat.
 */
public abstract class MemoryDao<T> implements CrudDao<T> {

    protected final Map<Long, T> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    protected abstract Long getId(T entity);

    protected abstract void setId(T entity, Long id);

    @Override
    public List<T> findAll() {
        List<T> list = new ArrayList<>(store.values());
        list.sort(Comparator.comparing(this::getId));
        return list;
    }

    @Override
    public Optional<T> findById(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(store.get(id));
    }

    @Override
    public T save(T entity) {
        if (getId(entity) == null) {
            setId(entity, sequence.incrementAndGet());
        }
        store.put(getId(entity), entity);
        return entity;
    }

    @Override
    public void delete(Long id) {
        if (id != null) {
            store.remove(id);
        }
    }
}