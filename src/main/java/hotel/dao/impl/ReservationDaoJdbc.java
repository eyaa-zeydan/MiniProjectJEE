package hotel.dao.impl;

import hotel.config.Db;
import hotel.dao.ReservationDao;
import hotel.model.Reservation;
import hotel.model.Statut;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ReservationDaoJdbc implements ReservationDao {

    private static final String BASE_SELECT = """
            SELECT id, utilisateur_id, chambre_id, date_arrivee, date_depart,
                   prix_total, statut, date_reservation, motif_refus
            FROM reservation
            """;

    @Override
    public List<Reservation> findAll() {
        List<Reservation> list = new ArrayList<>();
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(BASE_SELECT + " ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la lecture des réservations.", e);
        }
    }

    @Override
    public Optional<Reservation> findById(Long id) {
        if (id == null) return Optional.empty();
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(BASE_SELECT + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la recherche de la réservation " + id + ".", e);
        }
    }

    @Override
    public List<Reservation> findByChambre(Long chambreId) {
        if (chambreId == null) return List.of();
        List<Reservation> list = new ArrayList<>();
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(BASE_SELECT + " WHERE chambre_id = ? ORDER BY id")) {
            ps.setLong(1, chambreId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la recherche des réservations de la chambre " + chambreId + ".", e);
        }
    }

    @Override
    public boolean existsByChambre(Long chambreId) {
        if (chambreId == null) return false;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM reservation WHERE chambre_id = ? LIMIT 1")) {
            ps.setLong(1, chambreId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la vérification des réservations de la chambre.", e);
        }
    }

    @Override
    public boolean existsByClient(Long clientId) {
        if (clientId == null) return false;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM reservation WHERE utilisateur_id = ? LIMIT 1")) {
            ps.setLong(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la vérification des réservations du client.", e);
        }
    }

    @Override
    public Reservation save(Reservation entity) {
        try (Connection cn = Db.getConnection()) {
            if (entity.getId() == null) {
                if (entity.getDateDemande() == null) {
                    entity.setDateDemande(LocalDateTime.now());
                }
                double prixTotal = entity.getPrixTotal() != null
                        ? entity.getPrixTotal()
                        : calculerPrixTotal(cn, entity);
                entity.setPrixTotal(prixTotal);

                String sql = """
                        INSERT INTO reservation
                          (utilisateur_id, chambre_id, date_arrivee, date_depart, nb_personnes, prix_total, statut, date_reservation, motif_refus)
                        VALUES (?, ?, ?, ?, 1, ?, ?, ?, ?)
                        """;
                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, entity.getClientId());
                    ps.setLong(2, entity.getChambreId());
                    ps.setDate(3, Date.valueOf(entity.getDateDebut()));
                    ps.setDate(4, Date.valueOf(entity.getDateFin()));
                    ps.setDouble(5, prixTotal);
                    ps.setString(6, toDbStatut(entity.getStatut()));
                    ps.setTimestamp(7, Timestamp.valueOf(entity.getDateDemande()));
                    if (entity.getMotifRefus() == null) {
                        ps.setNull(8, Types.VARCHAR);
                    } else {
                        ps.setString(8, entity.getMotifRefus());
                    }
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            entity.setId(keys.getLong(1));
                        }
                    }
                }
            } else {
                String sql = """
                        UPDATE reservation
                        SET utilisateur_id = ?, chambre_id = ?, date_arrivee = ?, date_depart = ?, statut = ?, motif_refus = ?
                        WHERE id = ?
                        """;
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setLong(1, entity.getClientId());
                    ps.setLong(2, entity.getChambreId());
                    ps.setDate(3, Date.valueOf(entity.getDateDebut()));
                    ps.setDate(4, Date.valueOf(entity.getDateFin()));
                    ps.setString(5, toDbStatut(entity.getStatut()));
                    if (entity.getMotifRefus() == null) {
                        ps.setNull(6, Types.VARCHAR);
                    } else {
                        ps.setString(6, entity.getMotifRefus());
                    }
                    ps.setLong(7, entity.getId());
                    ps.executeUpdate();
                }
            }
            return entity;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de l'enregistrement de la réservation.", e);
        }
    }

    @Override
    public void delete(Long id) {
        if (id == null) return;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM reservation WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL lors de la suppression de la réservation " + id + ".", e);
        }
    }

    private double calculerPrixTotal(Connection cn, Reservation r) throws SQLException {
        long nuits = Math.max(0, ChronoUnit.DAYS.between(r.getDateDebut(), r.getDateFin()));
        try (PreparedStatement ps = cn.prepareStatement("SELECT prix_nuit FROM chambre WHERE id = ?")) {
            ps.setLong(1, r.getChambreId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("prix_nuit") * nuits;
                }
            }
        }
        return 0.0;
    }

    private String toDbStatut(Statut statut) {
        Statut s = statut == null ? Statut.EN_ATTENTE : statut;
        return s.name().toLowerCase(Locale.ROOT);
    }

    private Statut fromDbStatut(String s) {
        if (s == null || s.isBlank()) return Statut.EN_ATTENTE;
        return Statut.valueOf(s.trim().toUpperCase(Locale.ROOT));
    }

    private Reservation map(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getLong("id"));
        r.setClientId(rs.getLong("utilisateur_id"));
        r.setChambreId(rs.getLong("chambre_id"));
        Date arr = rs.getDate("date_arrivee");
        Date dep = rs.getDate("date_depart");
        r.setDateDebut(arr != null ? arr.toLocalDate() : null);
        r.setDateFin(dep != null ? dep.toLocalDate() : null);
        r.setPrixTotal(rs.getDouble("prix_total"));
        r.setStatut(fromDbStatut(rs.getString("statut")));
        Timestamp ts = rs.getTimestamp("date_reservation");
        r.setDateDemande(ts != null ? ts.toLocalDateTime() : null);
        r.setMotifRefus(rs.getString("motif_refus"));
        return r;
    }
}
