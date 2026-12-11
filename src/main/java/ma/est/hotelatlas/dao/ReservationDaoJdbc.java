package ma.est.hotelatlas.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import ma.est.hotelatlas.modele.Reservation;
import ma.est.hotelatlas.modele.ServiceHotel;
import ma.est.hotelatlas.modele.TableauBord;

/**
 * Implémentation JDBC de {@link ReservationDao}.
 * Garantit l'atomicité des écritures multi-tables via des transactions explicites.
 */
public class ReservationDaoJdbc implements ReservationDao {
    private static final String SELECT_BASE =
            "SELECT r.id, r.utilisateur_id, CONCAT(u.prenom, ' ', u.nom) AS client_nom, u.email AS client_email, "
            + "r.chambre_id, c.numero AS chambre_numero, t.libelle AS chambre_type, c.image_url AS chambre_image, "
            + "r.date_arrivee, r.date_depart, r.nb_personnes, r.prix_total, r.statut, r.commentaire, r.date_reservation "
            + "FROM reservation r "
            + "JOIN utilisateur u ON u.id = r.utilisateur_id "
            + "JOIN chambre c ON c.id = r.chambre_id "
            + "JOIN type_chambre t ON t.id = c.type_id ";

    private final DataSource source;

    public ReservationDaoJdbc(DataSource source) {
        this.source = source;
    }

    @Override
    public int creer(Reservation reservation, List<Integer> serviceIds) {
        String sqlRes = "INSERT INTO reservation (utilisateur_id, chambre_id, date_arrivee, date_depart, "
                + "nb_personnes, prix_total, statut, commentaire) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlSrv = "INSERT INTO reservation_service (reservation_id, service_id) VALUES (?, ?)";

        try (Connection conn = source.getConnection()) {
            boolean autoCommitInitial = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement psRes = conn.prepareStatement(sqlRes, Statement.RETURN_GENERATED_KEYS)) {
                psRes.setInt(1, reservation.getUtilisateurId());
                psRes.setInt(2, reservation.getChambreId());
                psRes.setDate(3, Date.valueOf(reservation.getDateArrivee()));
                psRes.setDate(4, Date.valueOf(reservation.getDateDepart()));
                psRes.setInt(5, reservation.getNbPersonnes());
                psRes.setBigDecimal(6, reservation.getPrixTotal());
                psRes.setString(7, reservation.getStatut() == null ? "en_attente" : reservation.getStatut());
                psRes.setString(8, reservation.getCommentaire());
                psRes.executeUpdate();

                int reservationId;
                try (ResultSet cles = psRes.getGeneratedKeys()) {
                    if (!cles.next()) {
                        throw new DaoException("Impossible de récupérer l'identifiant de la réservation.");
                    }
                    reservationId = cles.getInt(1);
                    reservation.setId(reservationId);
                }

                if (serviceIds != null && !serviceIds.isEmpty()) {
                    try (PreparedStatement psSrv = conn.prepareStatement(sqlSrv)) {
                        for (Integer serviceId : serviceIds) {
                            psSrv.setInt(1, reservationId);
                            psSrv.setInt(2, serviceId);
                            psSrv.addBatch();
                        }
                        psSrv.executeBatch();
                    }
                }

                conn.commit();
                return reservationId;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitInitial);
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur transactionnelle lors de la création de la réservation.", e);
        }
    }

    @Override
    public Optional<Reservation> trouverParId(int id) {
        String sql = SELECT_BASE + "WHERE r.id = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Reservation r = mapper(rs);
                chargerServices(conn, List.of(r));
                return Optional.of(r);
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de la réservation " + id, e);
        }
    }

    @Override
    public List<Reservation> listerParUtilisateur(int utilisateurId) {
        String sql = SELECT_BASE + "WHERE r.utilisateur_id = ? ORDER BY r.date_reservation DESC, r.id DESC";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Reservation> liste = lireListe(rs);
                chargerServices(conn, liste);
                return liste;
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la lecture des réservations du client.", e);
        }
    }

    @Override
    public List<Reservation> listerToutes(String statutFiltre, String rechercheClient) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (statutFiltre != null && !statutFiltre.isBlank()) {
            sql.append("AND r.statut = ? ");
            params.add(statutFiltre.trim());
        }
        if (rechercheClient != null && !rechercheClient.isBlank()) {
            sql.append("AND (u.nom LIKE ? OR u.prenom LIKE ? OR u.email LIKE ? OR c.numero LIKE ?) ");
            String motif = "%" + rechercheClient.trim() + "%";
            params.add(motif);
            params.add(motif);
            params.add(motif);
            params.add(motif);
        }
        sql.append("ORDER BY r.date_reservation DESC, r.id DESC");

        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Reservation> liste = lireListe(rs);
                chargerServices(conn, liste);
                return liste;
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la lecture de toutes les réservations.", e);
        }
    }

    @Override
    public boolean existeChevauchement(int chambreId, LocalDate dateArrivee, LocalDate dateDepart) {
        String sql = "SELECT COUNT(*) FROM reservation "
                + "WHERE chambre_id = ? AND statut IN ('en_attente', 'confirmee') "
                + "AND date_arrivee < ? AND date_depart > ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, chambreId);
            ps.setDate(2, Date.valueOf(dateDepart));
            ps.setDate(3, Date.valueOf(dateArrivee));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors du contrôle de disponibilité de la chambre.", e);
        }
    }

    @Override
    public boolean chambreAReservationActive(int chambreId) {
        String sql = "SELECT COUNT(*) FROM reservation WHERE chambre_id = ? AND statut IN ('en_attente', 'confirmee')";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, chambreId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la vérification des réservations de la chambre.", e);
        }
    }

    @Override
    public boolean serviceEstUtilise(int serviceId) {
        String sql = "SELECT COUNT(*) FROM reservation_service WHERE service_id = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la vérification d'utilisation du service.", e);
        }
    }

    @Override
    public void mettreAJourStatut(int reservationId, String nouveauStatut) {
        String sql = "UPDATE reservation SET statut = ? WHERE id = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nouveauStatut);
            ps.setInt(2, reservationId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erreur lors du changement de statut de la réservation " + reservationId, e);
        }
    }

    @Override
    public TableauBord calculerIndicateurs() {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM chambre) AS total_chambres, "
                + "(SELECT COUNT(*) FROM chambre WHERE disponible = TRUE) AS chambres_disponibles, "
                + "(SELECT COUNT(*) FROM utilisateur WHERE role = 'client') AS total_clients, "
                + "(SELECT COUNT(*) FROM reservation) AS total_reservations, "
                + "(SELECT COUNT(*) FROM reservation WHERE statut = 'en_attente') AS res_attente, "
                + "(SELECT COUNT(*) FROM reservation WHERE statut = 'confirmee') AS res_confirmees, "
                + "(SELECT COALESCE(SUM(prix_total), 0) FROM reservation WHERE statut = 'confirmee') AS ca_confirme";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            TableauBord tb = new TableauBord();
            if (rs.next()) {
                tb.setTotalChambres(rs.getInt("total_chambres"));
                tb.setChambresDisponibles(rs.getInt("chambres_disponibles"));
                tb.setTotalClients(rs.getInt("total_clients"));
                tb.setTotalReservations(rs.getInt("total_reservations"));
                tb.setReservationsEnAttente(rs.getInt("res_attente"));
                tb.setReservationsConfirmees(rs.getInt("res_confirmees"));
                tb.setChiffreAffaires(rs.getBigDecimal("ca_confirme"));
            }
            return tb;
        } catch (SQLException e) {
            throw new DaoException("Erreur lors du calcul des indicateurs du tableau de bord.", e);
        }
    }

    private void chargerServices(Connection conn, List<Reservation> reservations) throws SQLException {
        if (reservations.isEmpty()) {
            return;
        }
        Map<Integer, Reservation> parId = new HashMap<>();
        StringBuilder placeholders = new StringBuilder("(");
        for (int i = 0; i < reservations.size(); i++) {
            Reservation r = reservations.get(i);
            parId.put(r.getId(), r);
            if (i > 0) {
                placeholders.append(", ");
            }
            placeholders.append("?");
        }
        placeholders.append(")");

        String sql = "SELECT rs.reservation_id, s.id, s.nom, s.description, s.prix, s.image_url "
                + "FROM reservation_service rs "
                + "JOIN service_hotel s ON s.id = rs.service_id "
                + "WHERE rs.reservation_id IN " + placeholders + " ORDER BY s.id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < reservations.size(); i++) {
                ps.setInt(i + 1, reservations.get(i).getId());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reservation r = parId.get(rs.getInt("reservation_id"));
                    if (r != null) {
                        ServiceHotel s = new ServiceHotel();
                        s.setId(rs.getInt("id"));
                        s.setNom(rs.getString("nom"));
                        s.setDescription(rs.getString("description"));
                        s.setPrix(rs.getBigDecimal("prix"));
                        s.setImageUrl(rs.getString("image_url"));
                        r.getServices().add(s);
                    }
                }
            }
        }
    }

    private List<Reservation> lireListe(ResultSet rs) throws SQLException {
        List<Reservation> liste = new ArrayList<>();
        while (rs.next()) {
            liste.add(mapper(rs));
        }
        return liste;
    }

    private Reservation mapper(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setUtilisateurId(rs.getInt("utilisateur_id"));
        r.setClientNomComplet(rs.getString("client_nom"));
        r.setClientEmail(rs.getString("client_email"));
        r.setChambreId(rs.getInt("chambre_id"));
        r.setChambreNumero(rs.getString("chambre_numero"));
        r.setChambreType(rs.getString("chambre_type"));
        r.setChambreImageUrl(rs.getString("chambre_image"));
        r.setDateArrivee(rs.getDate("date_arrivee").toLocalDate());
        r.setDateDepart(rs.getDate("date_depart").toLocalDate());
        r.setNbPersonnes(rs.getInt("nb_personnes"));
        r.setPrixTotal(rs.getBigDecimal("prix_total"));
        r.setStatut(rs.getString("statut"));
        r.setCommentaire(rs.getString("commentaire"));
        Timestamp ts = rs.getTimestamp("date_reservation");
        if (ts != null) {
            r.setDateReservation(ts.toLocalDateTime());
        }
        return r;
    }
}
