package hotel.dao.impl;

import hotel.config.Db;
import hotel.dao.ChambreDao;
import hotel.model.Chambre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChambreDaoJdbc implements ChambreDao {

    private static final String BASE_SELECT = """
            SELECT c.id, c.numero, tc.libelle AS type_libelle, c.prix_nuit, c.disponible
            FROM chambre c
            JOIN type_chambre tc ON tc.id = c.type_id
            """;

    @Override
    public List<Chambre> findAll() {
        List<Chambre> list = new ArrayList<>();
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(BASE_SELECT + " ORDER BY c.numero");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la lecture des chambres.", e);
        }
    }

    @Override
    public Optional<Chambre> findById(Long id) {
        if (id == null) return Optional.empty();
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(BASE_SELECT + " WHERE c.id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la recherche de la chambre " + id + ".", e);
        }
    }

    @Override
    public Optional<Chambre> findByNumero(String numero) {
        if (numero == null) return Optional.empty();
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(BASE_SELECT + " WHERE LOWER(c.numero) = LOWER(?)")) {
            ps.setString(1, numero.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la recherche de la chambre " + numero + ".", e);
        }
    }

    @Override
    public Chambre save(Chambre entity) {
        try (Connection cn = Db.getConnection()) {
            int typeId = resolveTypeId(cn, entity.getType());
            if (entity.getId() == null) {
                String sql = """
                        INSERT INTO chambre (numero, type_id, description, prix_nuit, capacite, image_url, disponible)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, entity.getNumero());
                    ps.setInt(2, typeId);
                    ps.setString(3, "Chambre " + entity.getType() + " " + entity.getNumero());
                    ps.setDouble(4, entity.getPrix());
                    ps.setInt(5, capaciteParType(entity.getType()));
                    ps.setString(6, "");
                    ps.setBoolean(7, entity.isActive());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            entity.setId(keys.getLong(1));
                        }
                    }
                }
            } else {
                String sql = "UPDATE chambre SET numero = ?, type_id = ?, prix_nuit = ?, disponible = ? WHERE id = ?";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, entity.getNumero());
                    ps.setInt(2, typeId);
                    ps.setDouble(3, entity.getPrix());
                    ps.setBoolean(4, entity.isActive());
                    ps.setLong(5, entity.getId());
                    ps.executeUpdate();
                }
            }
            return entity;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de l'enregistrement de la chambre.", e);
        }
    }

    @Override
    public void delete(Long id) {
        if (id == null) return;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM chambre WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la suppression de la chambre " + id + ".", e);
        }
    }

    private int resolveTypeId(Connection cn, String typeLibelle) throws SQLException {
        String libelle = typeLibelle == null ? "" : typeLibelle.trim();
        try (PreparedStatement ps = cn.prepareStatement("SELECT id FROM type_chambre WHERE LOWER(libelle) = LOWER(?)")) {
            ps.setString(1, libelle);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO type_chambre (libelle, description) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, libelle);
            ps.setString(2, "");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new IllegalStateException("Impossible de résoudre type_chambre pour : " + typeLibelle);
    }

    private int capaciteParType(String type) {
        if (type == null) return 1;
        return switch (type.trim().toLowerCase()) {
            case "double" -> 2;
            case "suite" -> 3;
            case "familiale" -> 4;
            default -> 1;
        };
    }

    private Chambre map(ResultSet rs) throws SQLException {
        Chambre c = new Chambre();
        c.setId(rs.getLong("id"));
        c.setNumero(rs.getString("numero"));
        c.setType(rs.getString("type_libelle"));
        c.setPrix(rs.getDouble("prix_nuit"));
        c.setActive(rs.getBoolean("disponible"));
        return c;
    }
}
