package hotel.dao.impl;

import hotel.config.Db;
import hotel.dao.UtilisateurDao;
import hotel.model.Role;
import hotel.model.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class UtilisateurDaoJdbc implements UtilisateurDao {

    private static final String BASE_SELECT = """
            SELECT id, nom, prenom, email, mot_de_passe, telephone, role,
                   date_inscription, actif, photo, archivage_auto, notifications_systeme
            FROM utilisateur
            """;

    @Override
    public List<Utilisateur> findAll() {
        List<Utilisateur> list = new ArrayList<>();
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(BASE_SELECT + " ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la lecture des utilisateurs.", e);
        }
    }

    @Override
    public Optional<Utilisateur> findById(Long id) {
        if (id == null) return Optional.empty();
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(BASE_SELECT + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la recherche de l'utilisateur " + id + ".", e);
        }
    }

    @Override
    public Optional<Utilisateur> findByEmail(String email) {
        if (email == null) return Optional.empty();
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(BASE_SELECT + " WHERE LOWER(email) = LOWER(?)")) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la recherche de l'utilisateur par email.", e);
        }
    }

    @Override
    public Utilisateur save(Utilisateur entity) {
        String[] parts = splitNom(entity.getNom());
        String prenom = parts[0];
        String nom = parts[1];

        try (Connection cn = Db.getConnection()) {
            if (entity.getId() == null) {
                if (entity.getDateCreation() == null) {
                    entity.setDateCreation(LocalDateTime.now());
                }
                String sql = """
                        INSERT INTO utilisateur
                          (nom, prenom, email, mot_de_passe, telephone, role, date_inscription, actif, photo, archivage_auto, notifications_systeme)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nom);
                    ps.setString(2, prenom);
                    ps.setString(3, entity.getEmail());
                    ps.setString(4, entity.getMotDePasseHash());
                    ps.setString(5, entity.getTelephone());
                    ps.setString(6, toDbRole(entity.getRole()));
                    ps.setTimestamp(7, Timestamp.valueOf(entity.getDateCreation()));
                    ps.setBoolean(8, entity.isActif());
                    if (entity.getPhoto() == null) {
                        ps.setNull(9, Types.VARCHAR);
                    } else {
                        ps.setString(9, entity.getPhoto());
                    }
                    ps.setBoolean(10, entity.isArchivageAuto());
                    ps.setBoolean(11, entity.isNotificationsSysteme());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            entity.setId(keys.getLong(1));
                        }
                    }
                }
            } else {
                String sql = """
                        UPDATE utilisateur
                        SET nom = ?, prenom = ?, email = ?, mot_de_passe = ?, telephone = ?, role = ?,
                            actif = ?, photo = ?, archivage_auto = ?, notifications_systeme = ?
                        WHERE id = ?
                        """;
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, nom);
                    ps.setString(2, prenom);
                    ps.setString(3, entity.getEmail());
                    ps.setString(4, entity.getMotDePasseHash());
                    ps.setString(5, entity.getTelephone());
                    ps.setString(6, toDbRole(entity.getRole()));
                    ps.setBoolean(7, entity.isActif());
                    if (entity.getPhoto() == null) {
                        ps.setNull(8, Types.VARCHAR);
                    } else {
                        ps.setString(8, entity.getPhoto());
                    }
                    ps.setBoolean(9, entity.isArchivageAuto());
                    ps.setBoolean(10, entity.isNotificationsSysteme());
                    ps.setLong(11, entity.getId());
                    ps.executeUpdate();
                }
            }
            return entity;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de l'enregistrement de l'utilisateur.", e);
        }
    }

    @Override
    public void delete(Long id) {
        if (id == null) return;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM utilisateur WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la suppression de l'utilisateur " + id + ".", e);
        }
    }

    private String[] splitNom(String nomComplet) {
        String s = nomComplet == null ? "" : nomComplet.trim();
        int idx = s.indexOf(' ');
        if (idx > 0) {
            return new String[] { s.substring(0, idx).trim(), s.substring(idx + 1).trim() };
        }
        return new String[] { "", s };
    }

    private String toDbRole(Role role) {
        Role r = role == null ? Role.CLIENT : role;
        return r.name().toLowerCase(Locale.ROOT);
    }

    private Role fromDbRole(String role) {
        if (role == null || role.isBlank()) return Role.CLIENT;
        return Role.valueOf(role.trim().toUpperCase(Locale.ROOT));
    }

    private Utilisateur map(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getLong("id"));
        String prenom = rs.getString("prenom");
        String nom = rs.getString("nom");
        String fullName = ((prenom == null ? "" : prenom.trim()) + " " + (nom == null ? "" : nom.trim())).trim();
        u.setNom(fullName);
        u.setEmail(rs.getString("email"));
        u.setMotDePasseHash(rs.getString("mot_de_passe"));
        u.setTelephone(rs.getString("telephone"));
        u.setRole(fromDbRole(rs.getString("role")));
        Timestamp ts = rs.getTimestamp("date_inscription");
        u.setDateCreation(ts != null ? ts.toLocalDateTime() : LocalDateTime.now());
        u.setActif(rs.getBoolean("actif"));
        u.setPhoto(rs.getString("photo"));
        u.setArchivageAuto(rs.getBoolean("archivage_auto"));
        u.setNotificationsSysteme(rs.getBoolean("notifications_systeme"));
        return u;
    }
}
