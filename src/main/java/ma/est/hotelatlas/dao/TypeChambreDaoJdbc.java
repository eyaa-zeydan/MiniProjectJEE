package ma.est.hotelatlas.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import ma.est.hotelatlas.modele.TypeChambre;

/**
 * Implémentation JDBC de {@link TypeChambreDao}.
 */
public class TypeChambreDaoJdbc implements TypeChambreDao {
    private final DataSource source;

    public TypeChambreDaoJdbc(DataSource source) {
        this.source = source;
    }

    @Override
    public List<TypeChambre> listerTous() {
        String sql = "SELECT id, libelle, description FROM type_chambre ORDER BY id";
        List<TypeChambre> types = new ArrayList<>();
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                types.add(mapper(rs));
            }
            return types;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la lecture des types de chambres.", e);
        }
    }

    @Override
    public Optional<TypeChambre> trouverParId(int id) {
        String sql = "SELECT id, libelle, description FROM type_chambre WHERE id = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapper(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche du type de chambre " + id, e);
        }
    }

    private TypeChambre mapper(ResultSet rs) throws SQLException {
        return new TypeChambre(
                rs.getInt("id"),
                rs.getString("libelle"),
                rs.getString("description")
        );
    }
}
