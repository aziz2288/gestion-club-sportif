package DAO;

import model.Notification;
import model.TypeNotification;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {
    private final Connection connection;

    public NotificationDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public Notification ajouter(Notification notif) throws DAOException {
        String sql = """
            INSERT INTO notifications
              (membre_id, type, message, date_creation, lu, lien_id)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, notif.getMembreId());
            ps.setString(2, notif.getType().name());
            ps.setString(3, notif.getMessage());
            ps.setString(4, LocalDateTime.now().toString());
            ps.setInt   (5, notif.isLu() ? 1 : 0);
            if (notif.getLienId() != null)
                ps.setInt(6, notif.getLienId());
            else
                ps.setNull(6, Types.INTEGER);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) notif.setId(keys.getInt(1));
            }
            return notif;
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur ajout notification : " + e.getMessage(), e);
        }
    }
    
    public List<Notification> trouverParMembre(int membreId)
            throws DAOException {
        String sql = """
            SELECT * FROM notifications
            WHERE membre_id = ?
            ORDER BY date_creation DESC
            LIMIT 50
            """;
        List<Notification> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, membreId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construire(rs));
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur liste notifications : " + e.getMessage(), e);
        }
        return liste;
    }

    /**
     * Compte les notifications non lues d'un membre.
     * Utilisé pour le badge sur la cloche.
     */
    public int compterNonLus(int membreId) throws DAOException {
        String sql = """
            SELECT COUNT(*) FROM notifications
            WHERE membre_id = ? AND lu = 0
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, membreId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur comptage non lus : " + e.getMessage(), e);
        }
    }
    
    public boolean marquerLu(int notifId) throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE notifications SET lu = 1 WHERE id = ?")) {
            ps.setInt(1, notifId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur marquer lu : " + e.getMessage(), e);
        }
    }

    /** Marque toutes les notifications d'un membre comme lues. */
    public void toutMarquerLu(int membreId) throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE notifications SET lu = 1 WHERE membre_id = ?")) {
            ps.setInt(1, membreId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur tout marquer lu : " + e.getMessage(), e);
        }
    }

    /** Supprime une notification. */
    public boolean supprimer(int notifId) throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "DELETE FROM notifications WHERE id = ?")) {
            ps.setInt(1, notifId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur suppression notification : " + e.getMessage(), e);
        }
    }

    /** Supprime toutes les notifications lues d'un membre. */
    public void supprimerLues(int membreId) throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "DELETE FROM notifications WHERE membre_id = ? AND lu = 1")) {
            ps.setInt(1, membreId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur suppression lues : " + e.getMessage(), e);
        }
    }
    
    public boolean existeDeja(int membreId, TypeNotification type, int lienId) throws DAOException {
		String sql = """
		SELECT COUNT(*) FROM notifications
		WHERE membre_id = ?
		AND type      = ?
		AND lien_id   = ?
		AND date_creation >= datetime('now', '-24 hours')
		""";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setInt   (1, membreId);
			ps.setString(2, type.name());
			ps.setInt   (3, lienId);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() && rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
		throw new DAOException(
		"Erreur anti-doublon : " + e.getMessage(), e);
		}
	}
    
    public List<Integer> trouverAdmins() throws DAOException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM membres WHERE est_admin = 1";
        try (Statement st  = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) ids.add(rs.getInt("id"));
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur liste admins : " + e.getMessage(), e);
        }
        return ids;
    }
    
    private Notification construire(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId       (rs.getInt   ("id"));
        n.setMembreId (rs.getInt   ("membre_id"));
        n.setMessage  (rs.getString("message"));
        n.setLu       (rs.getInt   ("lu") == 1);

        String typeStr = rs.getString("type");
        if (typeStr != null) {
            try { n.setType(TypeNotification.valueOf(typeStr)); }
            catch (IllegalArgumentException ignored) {}
        }

        String dc = rs.getString("date_creation");
        if (dc != null && !dc.isEmpty())
            n.setDateCreation(LocalDateTime.parse(dc));

        int lienId = rs.getInt("lien_id");
        if (!rs.wasNull()) n.setLienId(lienId);

        return n;
    }
}
