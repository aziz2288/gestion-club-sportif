package DAO;

import model.Participation;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ParticipationDAO {
    private final Connection connection;

    public ParticipationDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public Participation ajouter(int membreId, int seanceId)
            throws DAOException {
        String sql = """
            INSERT INTO participations (membre_id, seance_id, date_inscription)
            VALUES (?, ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, membreId);
            ps.setInt   (2, seanceId);
            ps.setString(3, LocalDateTime.now().toString());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    Participation p = new Participation(membreId, seanceId);
                    p.setId(keys.getInt(1));
                    return p;
                }
            }
            throw new DAOException("Participation créée mais id non récupéré.");
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE"))
                throw new DAOException(
                    "Ce membre participe déjà à cette séance.", e);
            throw new DAOException(
                "Erreur ajout participation : " + e.getMessage(), e);
        }
    }
    
    public boolean supprimer(int membreId, int seanceId)
            throws DAOException {
        String sql = """
            DELETE FROM participations
            WHERE membre_id = ? AND seance_id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, membreId);
            ps.setInt(2, seanceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur suppression participation : " + e.getMessage(), e);
        }
    }
    
    public List<Participation> trouverParSeance(int seanceId)
            throws DAOException {
        String sql = """
            SELECT * FROM participations
            WHERE seance_id = ?
            ORDER BY date_inscription ASC
            """;
        List<Participation> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, seanceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construire(rs));
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur liste participations séance : " + e.getMessage(), e);
        }
        return liste;
    }

    /**
     * Retourne toutes les participations d'un membre (toutes séances).
     * Utilisé dans l'espace membre pour afficher ses séances.
     */
    public List<Participation> trouverParMembre(int membreId)
            throws DAOException {
        String sql = """
            SELECT * FROM participations
            WHERE membre_id = ?
            ORDER BY date_inscription DESC
            """;
        List<Participation> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, membreId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construire(rs));
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur liste participations membre : " + e.getMessage(), e);
        }
        return liste;
    }
    
    public int getPlacesRestantes(int seanceId, int capacite)
            throws DAOException {
        String sql = """
            SELECT COUNT(*) FROM participations
            WHERE seance_id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, seanceId);
            try (ResultSet rs = ps.executeQuery()) {
                int nbParticipants = rs.next() ? rs.getInt(1) : 0;
                return Math.max(0, capacite - nbParticipants);
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur calcul places restantes : " + e.getMessage(), e);
        }
    }
    
    public int compterParSeance(int seanceId) throws DAOException {
        String sql = """
            SELECT COUNT(*) FROM participations
            WHERE seance_id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, seanceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur comptage participants : " + e.getMessage(), e);
        }
    }

    /**
     * Vérifie si un membre participe déjà à une séance.
     *
     * @param membreId  id du membre
     * @param seanceId  id de la séance
     * @return true si une participation existe
     */
    public boolean estDejaParticipant(int membreId, int seanceId)
            throws DAOException {
        String sql = """
            SELECT COUNT(*) FROM participations
            WHERE membre_id = ? AND seance_id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, membreId);
            ps.setInt(2, seanceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur vérification participation : " + e.getMessage(), e);
        }
    }
    
    private Participation construire(ResultSet rs) throws SQLException {
        Participation p = new Participation();
        p.setId       (rs.getInt   ("id"));
        p.setMembreId (rs.getInt   ("membre_id"));
        p.setSeanceId (rs.getInt   ("seance_id"));
        String d = rs.getString("date_inscription");
        if (d != null && !d.isEmpty())
            p.setDateInscription(LocalDateTime.parse(d));
        return p;
    }
}
