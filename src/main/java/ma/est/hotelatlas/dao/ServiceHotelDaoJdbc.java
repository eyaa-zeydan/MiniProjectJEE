package ma.est.hotelatlas.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;
import javax.sql.DataSource;
import ma.est.hotelatlas.modele.ServiceHotel;

/**
 * Implémentation JDBC de {@link ServiceHotelDao}.
 */
public class ServiceHotelDaoJdbc implements ServiceHotelDao {
    private static final String SELECT_BASE =
            "SELECT id, nom, description, prix, image_url FROM service_hotel ";

    private final DataSource source;

    public ServiceHotelDaoJdbc(DataSource source) {
        this.source = source;
    }

    @Override
    public List<ServiceHotel> listerTous() {
        String sql = SELECT_BASE + "ORDER BY id";
        List<ServiceHotel> services = new ArrayList<>();
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                services.add(mapper(rs));
            }
            return services;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la lecture des services.", e);
        }
    }

    @Override
    public List<ServiceHotel> trouverParIds(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        StringJoiner placeholders = new StringJoiner(", ", "(", ")");
        for (int i = 0; i < ids.size(); i++) {
            placeholders.add("?");
        }
        String sql = SELECT_BASE + "WHERE id IN " + placeholders + " ORDER BY id";
        List<ServiceHotel> services = new ArrayList<>();
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < ids.size(); i++) {
                ps.setInt(i + 1, ids.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    services.add(mapper(rs));
                }
            }
            return services;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la lecture des services sélectionnés.", e);
        }
    }

    @Override
    public Optional<ServiceHotel> trouverParId(int id) {
        String sql = SELECT_BASE + "WHERE id = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche du service " + id, e);
        }
    }

    @Override
    public Optional<ServiceHotel> trouverParNom(String nom) {
        String sql = SELECT_BASE + "WHERE nom = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche du service par nom.", e);
        }
    }

    @Override
    public int creer(ServiceHotel service) {
        String sql = "INSERT INTO service_hotel (nom, description, prix, image_url) VALUES (?, ?, ?, ?)";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, service.getNom());
            ps.setString(2, service.getDescription());
            ps.setBigDecimal(3, service.getPrix());
            ps.setString(4, service.getImageUrl());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    int id = cles.getInt(1);
                    service.setId(id);
                    return id;
                }
            }
            throw new DaoException("Impossible de récupérer l'identifiant du service créé.");
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la création du service.", e);
        }
    }

    @Override
    public void modifier(ServiceHotel service) {
        String sql = "UPDATE service_hotel SET nom = ?, description = ?, prix = ?, image_url = ? WHERE id = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, service.getNom());
            ps.setString(2, service.getDescription());
            ps.setBigDecimal(3, service.getPrix());
            ps.setString(4, service.getImageUrl());
            ps.setInt(5, service.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification du service " + service.getId(), e);
        }
    }

    @Override
    public void supprimer(int id) {
        String sql = "DELETE FROM service_hotel WHERE id = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression du service " + id, e);
        }
    }

    private ServiceHotel mapper(ResultSet rs) throws SQLException {
        ServiceHotel s = new ServiceHotel();
        s.setId(rs.getInt("id"));
        s.setNom(rs.getString("nom"));
        s.setDescription(rs.getString("description"));
        s.setPrix(rs.getBigDecimal("prix"));
        s.setImageUrl(rs.getString("image_url"));
        return s;
    }
}
