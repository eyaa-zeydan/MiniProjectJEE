package ma.est.hotelatlas.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import ma.est.hotelatlas.modele.Chambre;

/**
 * Implémentation JDBC de {@link ChambreDao}.
 */
public class ChambreDaoJdbc implements ChambreDao {
    private static final String SELECT_BASE =
            "SELECT c.id, c.numero, c.type_id, t.libelle AS type_libelle, c.description, "
            + "c.prix_nuit, c.capacite, c.image_url, c.disponible "
            + "FROM chambre c JOIN type_chambre t ON t.id = c.type_id ";

    private final DataSource source;

    public ChambreDaoJdbc(DataSource source) {
        this.source = source;
    }

    @Override
    public List<Chambre> listerToutes() {
        String sql = SELECT_BASE + "ORDER BY c.numero";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return lireListe(rs);
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la lecture des chambres.", e);
        }
    }

    @Override
    public List<Chambre> listerVedettes(int limite) {
        String sql = SELECT_BASE + "WHERE c.disponible = TRUE ORDER BY c.prix_nuit ASC LIMIT ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                return lireListe(rs);
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la lecture des chambres vedettes.", e);
        }
    }

    @Override
    public List<Chambre> rechercher(String motCle, Integer typeId, BigDecimal prixMax,
                                    Integer capaciteMin, boolean uniquementDisponibles) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (uniquementDisponibles) {
            sql.append("AND c.disponible = TRUE ");
        }
        if (motCle != null && !motCle.isBlank()) {
            sql.append("AND (c.numero LIKE ? OR c.description LIKE ? OR t.libelle LIKE ?) ");
            String motif = "%" + motCle.trim() + "%";
            params.add(motif);
            params.add(motif);
            params.add(motif);
        }
        if (typeId != null && typeId > 0) {
            sql.append("AND c.type_id = ? ");
            params.add(typeId);
        }
        if (prixMax != null) {
            sql.append("AND c.prix_nuit <= ? ");
            params.add(prixMax);
        }
        if (capaciteMin != null && capaciteMin > 0) {
            sql.append("AND c.capacite >= ? ");
            params.add(capaciteMin);
        }
        sql.append("ORDER BY c.prix_nuit ASC, c.numero ASC");

        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return lireListe(rs);
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de chambres.", e);
        }
    }

    @Override
    public Optional<Chambre> trouverParId(int id) {
        String sql = SELECT_BASE + "WHERE c.id = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de la chambre " + id, e);
        }
    }

    @Override
    public Optional<Chambre> trouverParNumero(String numero) {
        String sql = SELECT_BASE + "WHERE c.numero = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de la chambre numéro " + numero, e);
        }
    }

    @Override
    public int creer(Chambre chambre) {
        String sql = "INSERT INTO chambre (numero, type_id, description, prix_nuit, capacite, image_url, disponible) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, chambre.getNumero());
            ps.setInt(2, chambre.getTypeId());
            ps.setString(3, chambre.getDescription());
            ps.setBigDecimal(4, chambre.getPrixNuit());
            ps.setInt(5, chambre.getCapacite());
            ps.setString(6, chambre.getImageUrl());
            ps.setBoolean(7, chambre.isDisponible());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    int id = cles.getInt(1);
                    chambre.setId(id);
                    return id;
                }
            }
            throw new DaoException("Impossible de récupérer l'identifiant de la chambre créée.");
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la création de la chambre.", e);
        }
    }

    @Override
    public void modifier(Chambre chambre) {
        String sql = "UPDATE chambre SET numero = ?, type_id = ?, description = ?, prix_nuit = ?, "
                + "capacite = ?, image_url = ?, disponible = ? WHERE id = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, chambre.getNumero());
            ps.setInt(2, chambre.getTypeId());
            ps.setString(3, chambre.getDescription());
            ps.setBigDecimal(4, chambre.getPrixNuit());
            ps.setInt(5, chambre.getCapacite());
            ps.setString(6, chambre.getImageUrl());
            ps.setBoolean(7, chambre.isDisponible());
            ps.setInt(8, chambre.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la mise à jour de la chambre " + chambre.getId(), e);
        }
    }

    @Override
    public void supprimer(int id) {
        String sql = "DELETE FROM chambre WHERE id = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression de la chambre " + id, e);
        }
    }

    private List<Chambre> lireListe(ResultSet rs) throws SQLException {
        List<Chambre> liste = new ArrayList<>();
        while (rs.next()) {
            liste.add(mapper(rs));
        }
        return liste;
    }

    private Chambre mapper(ResultSet rs) throws SQLException {
        Chambre c = new Chambre();
        c.setId(rs.getInt("id"));
        c.setNumero(rs.getString("numero"));
        c.setTypeId(rs.getInt("type_id"));
        c.setTypeLibelle(rs.getString("type_libelle"));
        c.setDescription(rs.getString("description"));
        c.setPrixNuit(rs.getBigDecimal("prix_nuit"));
        c.setCapacite(rs.getInt("capacite"));
        c.setImageUrl(rs.getString("image_url"));
        c.setDisponible(rs.getBoolean("disponible"));
        return c;
    }
}
