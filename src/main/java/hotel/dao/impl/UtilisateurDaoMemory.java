package hotel.dao.impl;

import hotel.dao.UtilisateurDao;
import hotel.model.Utilisateur;

import java.util.Optional;

public class UtilisateurDaoMemory extends MemoryDao<Utilisateur> implements UtilisateurDao {

    @Override
    protected Long getId(Utilisateur u) { return u.getId(); }

    @Override
    protected void setId(Utilisateur u, Long id) { u.setId(id); }

    @Override
    public Optional<Utilisateur> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return store.values().stream()
                .filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
    }
}