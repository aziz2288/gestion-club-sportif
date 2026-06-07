package DAO;
import model.Membre;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MembreDAO {
    private final Connection connection;

    public MembreDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public boolean ajouter(Membre membre) throws DAOException {
        String sql = """
            INSERT INTO membres
              (login, mot_de_passe, nom, prenom, date_naissance,
               adresse, telephone, email, poids, taille,
               est_admin, premier_acces, date_inscription)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)
            """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1,  membre.getLogin());
            ps.setString(2,  membre.getMotDePasse());
            ps.setString(3,  membre.getNom());
            ps.setString(4,  membre.getPrenom());
            ps.setString(5,  membre.getDateNaissance() != null
                             ? membre.getDateNaissance().toString() : null);
            ps.setString(6,  membre.getAdresse());
            ps.setString(7,  membre.getTelephone());
            ps.setString(8,  membre.getEmail());
            ps.setDouble(9,  membre.getPoids());
            ps.setDouble(10, membre.getTaille());
            ps.setInt(11,    membre.isEstAdmin()    ? 1 : 0);
            ps.setInt(12,    membre.isPremierAcces() ? 1 : 0);
            ps.setString(13, membre.getDateInscription() != null
                             ? membre.getDateInscription().toString() : LocalDate.now().toString());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                // Récupérer l'id généré par SQLite et l'injecter dans l'objet
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        membre.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                throw new DAOException("Login ou email déjà utilisé.", e);
            }
            throw new DAOException("Erreur lors de l'ajout du membre : " + e.getMessage(), e);
        }
    }
    
    public Membre trouverParId(int id) throws DAOException {
        String sql = "SELECT * FROM membres WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construireDepuisResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur recherche par id : " + e.getMessage(), e);
        }
        return null;
    }
    
    public Membre trouverParLogin(String login) throws DAOException {
        String sql = "SELECT * FROM membres WHERE login = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construireDepuisResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur recherche par login : " + e.getMessage(), e);
        }
        return null;
    }
    
    public List<Membre> trouverTous() throws DAOException {
        String sql = "SELECT * FROM membres ORDER BY nom ASC, prenom ASC";
        List<Membre> liste = new ArrayList<>();

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                liste.add(construireDepuisResultSet(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur récupération membres : " + e.getMessage(), e);
        }
        return liste;
    }
    
    public boolean modifier(Membre membre) throws DAOException {
        String sql = """
            UPDATE membres SET
                nom            = ?,
                prenom         = ?,
                date_naissance = ?,
                adresse        = ?,
                telephone      = ?,
                email          = ?,
                poids          = ?,
                taille         = ?,
                est_admin      = ?,
                premier_acces  = ?
            WHERE id = ?
            """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1,  membre.getNom());
            ps.setString(2,  membre.getPrenom());
            ps.setString(3,  membre.getDateNaissance() != null
                             ? membre.getDateNaissance().toString() : null);
            ps.setString(4,  membre.getAdresse());
            ps.setString(5,  membre.getTelephone());
            ps.setString(6,  membre.getEmail());
            ps.setDouble(7,  membre.getPoids());
            ps.setDouble(8,  membre.getTaille());
            ps.setInt(9,     membre.isEstAdmin()    ? 1 : 0);
            ps.setInt(10,    membre.isPremierAcces() ? 1 : 0);
            ps.setInt(11,    membre.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                throw new DAOException("Email déjà utilisé par un autre membre.", e);
            }
            throw new DAOException("Erreur modification membre : " + e.getMessage(), e);
        }
    }
    
    public boolean modifierMotDePasse(int membreId, String nouveauMdpHache)
            throws DAOException {
        String sql = """
            UPDATE membres
            SET mot_de_passe = ?, premier_acces = 0
            WHERE id = ?
            """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nouveauMdpHache);
            ps.setInt(2,    membreId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Erreur modification mot de passe : " + e.getMessage(), e);
        }
    }
    
    public boolean supprimer(int id) throws DAOException {
        String sql = "DELETE FROM membres WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Erreur suppression membre : " + e.getMessage(), e);
        }
    }
    
    public boolean loginExiste(String login) throws DAOException {
        String sql = "SELECT COUNT(*) FROM membres WHERE login = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur vérification login : " + e.getMessage(), e);
        }
    }


    public boolean emailExiste(String email, int excludeId) throws DAOException {
        String sql = "SELECT COUNT(*) FROM membres WHERE email = ? AND id != ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2,    excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur vérification email : " + e.getMessage(), e);
        }
    }
    
    public int compter() throws DAOException {
        String sql = "SELECT COUNT(*) FROM membres";
        try (Statement st  = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DAOException("Erreur comptage membres : " + e.getMessage(), e);
        }
    }
    
    private Membre construireDepuisResultSet(ResultSet rs) throws SQLException {
        Membre m = new Membre();

        m.setId(rs.getInt("id"));
        m.setLogin(rs.getString("login"));
        m.setMotDePasse(rs.getString("mot_de_passe"));
        m.setNom(rs.getString("nom"));
        m.setPrenom(rs.getString("prenom"));

        // Conversion TEXT → LocalDate (peut être null)
        String dn = rs.getString("date_naissance");
        if (dn != null && !dn.isEmpty()) {
            m.setDateNaissance(LocalDate.parse(dn));
        }

        m.setAdresse(rs.getString("adresse"));
        m.setTelephone(rs.getString("telephone"));
        m.setEmail(rs.getString("email"));
        m.setPoids(rs.getDouble("poids"));
        m.setTaille(rs.getDouble("taille"));

        // Conversion INTEGER 0/1 → boolean
        m.setEstAdmin(rs.getInt("est_admin")    == 1);
        m.setPremierAcces(rs.getInt("premier_acces") == 1);

        String di = rs.getString("date_inscription");
        if (di != null && !di.isEmpty()) {
            m.setDateInscription(LocalDate.parse(di));
        }

        return m;
    }
}
