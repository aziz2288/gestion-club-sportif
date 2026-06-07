package DAO;
import model.Activite;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ActiviteDAO {
    private final Connection connection;

    public ActiviteDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public boolean ajouter(Activite activite) throws DAOException {
        String sql = """
            INSERT INTO activites (nom, description, actif)
            VALUES (?, ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, activite.getNom());
            ps.setString(2, activite.getDescription());
            ps.setInt   (3, activite.isActif() ? 1 : 0);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) activite.setId(keys.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new DAOException("Erreur ajout activité : " + e.getMessage(), e);
        }
    }
    
    public Activite trouverParId(int id) throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM activites WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return construire(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur recherche activité : " + e.getMessage(), e);
        }
        return null;
    }

    public List<Activite> trouverToutes() throws DAOException {
        return executerListe("SELECT * FROM activites ORDER BY nom ASC");
    }

    public List<Activite> trouverActives() throws DAOException {
        return executerListe(
            "SELECT * FROM activites WHERE actif = 1 ORDER BY nom ASC");
    }

    private List<Activite> executerListe(String sql) throws DAOException {
        List<Activite> liste = new ArrayList<>();
        try (Statement st  = connection.createStatement();
             ResultSet  rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(construire(rs));
        } catch (SQLException e) {
            throw new DAOException("Erreur liste activités : " + e.getMessage(), e);
        }
        return liste;
    }
    
    public boolean modifier(Activite activite) throws DAOException {
        String sql = """
            UPDATE activites SET
                nom         = ?,
                description = ?,
                actif       = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, activite.getNom());
            ps.setString(2, activite.getDescription());
            ps.setInt   (3, activite.isActif() ? 1 : 0);
            ps.setInt   (4, activite.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Erreur modification activité : " + e.getMessage(), e);
        }
    }
    
    public boolean supprimer(int id) throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "DELETE FROM activites WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Erreur suppression activité : " + e.getMessage(), e);
        }
    }

    public boolean nomExiste(String nom, int excludeId) throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT COUNT(*) FROM activites WHERE nom = ? AND id != ?")) {
            ps.setString(1, nom);
            ps.setInt   (2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur vérif. nom : " + e.getMessage(), e);
        }
    }
    
    public List<Object[]> getActivitesPopulaires(int limite) throws DAOException {
        String sql = """
            SELECT a.id, a.nom,
                   COUNT(i.id) AS nb_inscriptions
            FROM activites a
            LEFT JOIN inscriptions i ON i.activite_id = a.id
            GROUP BY a.id, a.nom
            ORDER BY nb_inscriptions DESC
            LIMIT ?
            """;
        List<Object[]> resultats = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultats.add(new Object[]{
                        rs.getInt   ("id"),
                        rs.getString("nom"),
                        rs.getInt   ("nb_inscriptions")
                    });
                }
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur statistiques activités : " + e.getMessage(), e);
        }
        return resultats;
    }

    public int compter() throws DAOException {
        try (Statement st  = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM activites")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DAOException("Erreur comptage : " + e.getMessage(), e);
        }
    }
    
    private Activite construire(ResultSet rs) throws SQLException {
        Activite a = new Activite();
        a.setId         (rs.getInt   ("id"));
        a.setNom        (rs.getString("nom"));
        a.setDescription(rs.getString("description"));
        a.setActif      (rs.getInt   ("actif") == 1);
        return a;
    }

}
