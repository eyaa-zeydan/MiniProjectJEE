package ma.est.hotelatlas.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import ma.est.hotelatlas.modele.Utilisateur;

/**
 * Implémentation JDBC de {@link UtilisateurDao}.
 */
public class UtilisateurDaoJdbc implements UtilisateurDao {
    private static final String SELECT_BASE =
            "SELECT id, nom, prenom, email, mot_de_passe, telephone, role, date_inscription FROM utilisateur ";

    private final DataSource source;

    public UtilisateurDaoJdbc(DataSource source) {
        this.source = source;
    }

    @Override
    public Optional<Utilisateur> trouverParEmail(String email) {
        String sql = SELECT_BASE + "WHERE email = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'utilisateur par email.", e);
        }
    }

    @Override
    public Optional<Utilisateur> trouverParId(int id) {
        String sql = SELECT_BASE + "WHERE id = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'utilisateur " + id, e);
        }
    }

    @Override
    public List<Utilisateur> listerClients() {
        String sql = SELECT_BASE + "WHERE role = 'client' ORDER BY date_inscription DESC";
        List<Utilisateur> clients = new ArrayList<>();
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clients.add(mapper(rs));
            }
            return clients;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la lecture de la liste des clients.", e);
        }
    }

    @Override
    public int creer(Utilisateur utilisateur) {
        String sql = "INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, telephone, role) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, utilisateur.getNom());
            ps.setString(2, utilisateur.getPrenom());
            ps.setString(3, utilisateur.getEmail());
            ps.setString(4, utilisateur.getMotDePasse());
            ps.setString(5, utilisateur.getTelephone());
            ps.setString(6, utilisateur.getRole() == null ? "client" : utilisateur.getRole());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    int id = cles.getInt(1);
                    utilisateur.setId(id);
                    return id;
                }
            }
            throw new DaoException("Impossible de récupérer l'identifiant du compte créé.");
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'enregistrement de l'utilisateur.", e);
        }
    }

    private Utilisateur mapper(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setTelephone(rs.getString("telephone"));
        u.setRole(rs.getString("role"));
        Timestamp ts = rs.getTimestamp("date_inscription");
        if (ts != null) {
            u.setDateInscription(ts.toLocalDateTime());
        }
        return u;
    }
}
