package DAO;

import model.Seance;
import model.Seance.Salle;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class SeanceDAO {
    private final Connection connection;

    public SeanceDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public boolean ajouter(Seance seance) throws DAOException {
        String sql = """
            INSERT INTO seances
              (activite_id, date, temps_debut, temps_fin, salle, capacite)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, seance.getActiviteId());
            ps.setString(2, seance.getDate().toString());
            ps.setString(3, seance.getTempsDebut().toString());
            ps.setString(4, seance.getTempsFin().toString());
            ps.setString(5, seance.getSalle().getLibelle());
            ps.setInt   (6, seance.getCapacite());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) seance.setId(keys.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur ajout séance : " + e.getMessage(), e);
        }
    }
    
    public Seance trouverParId(int id) throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM seances WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return construire(rs);
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur recherche séance : " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Retourne toutes les séances d'une activité, triées par date puis heure.
     * Utilisé par SeanceListView (admin) et SeancesMembreView (membre).
     */
    public List<Seance> trouverParActivite(int activiteId) throws DAOException {
        String sql = """
            SELECT * FROM seances
            WHERE activite_id = ?
            ORDER BY date ASC, temps_debut ASC
            """;
        List<Seance> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, activiteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construire(rs));
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur liste séances : " + e.getMessage(), e);
        }
        return liste;
    }

    public List<Seance> trouverToutes() throws DAOException {
        String sql = """
            SELECT * FROM seances
            ORDER BY date ASC, temps_debut ASC
            """;
        List<Seance> liste = new ArrayList<>();
        try (Statement st  = connection.createStatement();
             ResultSet  rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(construire(rs));
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur liste toutes séances : " + e.getMessage(), e);
        }
        return liste;
    }
    
    public boolean modifier(Seance seance) throws DAOException {
        String sql = """
            UPDATE seances SET
                activite_id = ?,
                date        = ?,
                temps_debut = ?,
                temps_fin   = ?,
                salle       = ?,
                capacite    = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt   (1, seance.getActiviteId());
            ps.setString(2, seance.getDate().toString());
            ps.setString(3, seance.getTempsDebut().toString());
            ps.setString(4, seance.getTempsFin().toString());
            ps.setString(5, seance.getSalle().getLibelle());
            ps.setInt   (6, seance.getCapacite());
            ps.setInt   (7, seance.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur modification séance : " + e.getMessage(), e);
        }
    }
    
    public boolean supprimer(int id) throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "DELETE FROM seances WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur suppression séance : " + e.getMessage(), e);
        }
    }
    
    public boolean salleOccupee(Salle salle, LocalDate date,
            LocalTime debut, LocalTime fin,
            int excludeId) throws DAOException {
		String sql = """
			SELECT COUNT(*) FROM seances
			WHERE salle       = ?
			AND date        = ?
			AND id         != ?
			AND temps_debut <  ?
			AND temps_fin   >  ?
			""";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, salle.getLibelle());
			ps.setString(2, date.toString());
			ps.setInt   (3, excludeId);
			ps.setString(4, fin.toString());   // debut_existant < fin_nouvelle
			ps.setString(5, debut.toString()); // fin_existante  > debut_nouvelle
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() && rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			throw new DAOException("Erreur vérification salle : " + e.getMessage(), e);
		}
	}
    
    public int compterParActivite(int activiteId) throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT COUNT(*) FROM seances WHERE activite_id = ?")) {
            ps.setInt(1, activiteId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur comptage séances : " + e.getMessage(), e);
        }
    }

    /** Mappe une ligne ResultSet → objet Seance. */
    private Seance construire(ResultSet rs) throws SQLException {
        Seance s = new Seance();
        s.setId         (rs.getInt   ("id"));
        s.setActiviteId (rs.getInt   ("activite_id"));
        s.setDate       (LocalDate.parse(rs.getString("date")));
        s.setTempsDebut (LocalTime.parse(rs.getString("temps_debut")));
        s.setTempsFin   (LocalTime.parse(rs.getString("temps_fin")));
        s.setSalle      (Salle.depuisLibelle(rs.getString("salle")));
        // capacite est recalculée par setSalle() — pas besoin de la relire
        return s;
    }
}
