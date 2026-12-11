package hotel.dao.impl;

import hotel.config.Db;
import hotel.dao.ClientDao;
import hotel.model.Client;
import hotel.util.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ClientDaoJdbc implements ClientDao {

    @Override
    public List<Client> findAll() {
        String sql = "SELECT id, nom, prenom, email, telephone FROM utilisateur WHERE role = 'client' ORDER BY id";
        List<Client> list = new ArrayList<>();
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la lecture des clients.", e);
        }
    }

    @Override
    public Optional<Client> findById(Long id) {
        if (id == null) return Optional.empty();
        String sql = "SELECT id, nom, prenom, email, telephone FROM utilisateur WHERE id = ?";
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la recherche du client " + id + ".", e);
        }
    }

    @Override
    public Optional<Client> findByEmail(String email) {
        if (email == null) return Optional.empty();
        String sql = "SELECT id, nom, prenom, email, telephone FROM utilisateur WHERE LOWER(email) = LOWER(?)";
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la recherche du client par email.", e);
        }
    }

    @Override
    public Client save(Client entity) {
        try (Connection cn = Db.getConnection()) {
            if (entity.getId() == null) {
                String sql = """
                        INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, telephone, role)
                        VALUES (?, ?, ?, ?, ?, 'client')
                        """;
                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nonNull(entity.getNom()));
                    ps.setString(2, nonNull(entity.getPrenom()));
                    ps.setString(3, nonNull(entity.getEmail()));
                    ps.setString(4, PasswordHasher.hash(UUID.randomUUID().toString()));
                    ps.setString(5, nonNull(entity.getTelephone()));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            entity.setId(keys.getLong(1));
                        }
                    }
                }
            } else {
                String sql = "UPDATE utilisateur SET nom = ?, prenom = ?, email = ?, telephone = ? WHERE id = ?";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, nonNull(entity.getNom()));
                    ps.setString(2, nonNull(entity.getPrenom()));
                    ps.setString(3, nonNull(entity.getEmail()));
                    ps.setString(4, nonNull(entity.getTelephone()));
                    ps.setLong(5, entity.getId());
                    ps.executeUpdate();
                }
            }
            return entity;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de l'enregistrement du client.", e);
        }
    }

    @Override
    public void delete(Long id) {
        if (id == null) return;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM utilisateur WHERE id = ? AND role = 'client'")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la suppression du client " + id + ".", e);
        }
    }

    private Client map(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setId(rs.getLong("id"));
        c.setNom(rs.getString("nom"));
        c.setPrenom(rs.getString("prenom"));
        c.setEmail(rs.getString("email"));
        c.setTelephone(rs.getString("telephone"));
        return c;
    }

    private String nonNull(String s) {
        return s == null ? "" : s;
    }
}
