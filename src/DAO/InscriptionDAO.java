package DAO;

import model.Inscription;
import model.StatutInscription;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.StatutInscription;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InscriptionDAO {
    private final Connection connection;

    public InscriptionDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public Inscription inscrire(int membreId, int activiteId, int dureeMois)
            throws DAOException {
        String sql = """
            INSERT INTO inscriptions
              (membre_id, activite_id, date_demande, statut,
               duree_mois, date_expiration)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        Inscription ins = new Inscription(membreId, activiteId, dureeMois);
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, ins.getMembreId());
            ps.setInt   (2, ins.getActiviteId());
            ps.setString(3, ins.getDateDemande().toString());
            ps.setString(4, ins.getStatut().name());
            ps.setInt   (5, ins.getDureeMois());
            ps.setString(6, ins.getDateExpiration().toString());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) ins.setId(keys.getInt(1));
            }
            return ins;
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE"))
                throw new DAOException(
                    "Ce membre est déjà inscrit à cette activité.", e);
            throw new DAOException(
                "Erreur inscription : " + e.getMessage(), e);
        }
    }
    
    public boolean renouveler(int inscriptionId, int dureeMois)
            throws DAOException {
        // Lire la date d'expiration actuelle
        Inscription ins = trouverParId(inscriptionId);
        if (ins == null)
            throw new DAOException("Inscription introuvable.");

        // Calculer la nouvelle date d'expiration
        LocalDate base = ins.estValide()
            ? ins.getDateExpiration()   // prolonger depuis l'expiration actuelle
            : LocalDate.now();           // repartir d'aujourd'hui si expirée
        LocalDate nouvelleExpiration = base.plusMonths(dureeMois);

        String sql = """
            UPDATE inscriptions SET
                duree_mois      = ?,
                date_expiration = ?,
                statut          = ?
            WHERE id = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt   (1, dureeMois);
            ps.setString(2, nouvelleExpiration.toString());
            ps.setString(3, StatutInscription.EN_ATTENTE.name());
            ps.setInt   (4, inscriptionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur renouvellement : " + e.getMessage(), e);
        }
    }
    
    public Inscription trouverParId(int id) throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM inscriptions WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return construire(rs);
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur recherche inscription : " + e.getMessage(), e);
        }
        return null;
    }

    public List<Inscription> trouverParMembre(int membreId)
            throws DAOException {
        String sql = """
            SELECT * FROM inscriptions
            WHERE membre_id = ?
            ORDER BY date_expiration DESC
            """;
        return executerListe(sql, membreId);
    }

    public List<Inscription> trouverToutes() throws DAOException {
        String sql = """
            SELECT * FROM inscriptions
            ORDER BY date_demande DESC
            """;
        List<Inscription> liste = new ArrayList<>();
        try (Statement st  = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(construire(rs));
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur liste inscriptions : " + e.getMessage(), e);
        }
        return liste;
    }

    public List<Inscription> trouverParActivite(int activiteId)
            throws DAOException {
        return executerListe(
            "SELECT * FROM inscriptions WHERE activite_id = ?",
            activiteId);
    }

    public List<Inscription> trouverParActiviteEtStatut(
            int activiteId, StatutInscription statut) throws DAOException {
        String sql = """
            SELECT * FROM inscriptions
            WHERE activite_id = ? AND statut = ?
            """;
        List<Inscription> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt   (1, activiteId);
            ps.setString(2, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construire(rs));
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur filtre inscriptions : " + e.getMessage(), e);
        }
        return liste;
    }

    private List<Inscription> executerListe(String sql, int param)
            throws DAOException {
        List<Inscription> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construire(rs));
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur liste : " + e.getMessage(), e);
        }
        return liste;
    }
    
    public boolean changerStatut(int id, StatutInscription statut)
            throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE inscriptions SET statut = ? WHERE id = ?")) {
            ps.setString(1, statut.name());
            ps.setInt   (2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur changement statut : " + e.getMessage(), e);
        }
    }

    public boolean supprimer(int id) throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "DELETE FROM inscriptions WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur suppression inscription : " + e.getMessage(), e);
        }
    }

    public boolean estDejaInscrit(int membreId, int activiteId)
            throws DAOException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT COUNT(*) FROM inscriptions WHERE membre_id=? AND activite_id=?")) {
            ps.setInt(1, membreId);
            ps.setInt(2, activiteId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur vérification doublon : " + e.getMessage(), e);
        }
    }

    public int compterParStatut(int activiteId, StatutInscription statut)
            throws DAOException {
        String sql = """
            SELECT COUNT(*) FROM inscriptions
            WHERE activite_id = ? AND statut = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt   (1, activiteId);
            ps.setString(2, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur comptage : " + e.getMessage(), e);
        }
    }
    
    public StatutInscription getStatutInscription(
            int membreId, int activiteId) throws DAOException {
        String sql = """
            SELECT statut FROM inscriptions
            WHERE membre_id = ? AND activite_id = ?
            LIMIT 1
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, membreId);
            ps.setInt(2, activiteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return StatutInscription.valueOf(rs.getString("statut"));
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur statut inscription : " + e.getMessage(), e);
        }
        return null;
    }

    public List<Object[]> getMembresActifs(int limite) throws DAOException {
        String sql = """
            SELECT m.id, m.login, m.nom, m.prenom,
                   COUNT(i.id) AS nb_inscriptions
            FROM membres m
            JOIN inscriptions i ON i.membre_id = m.id
            WHERE i.statut = 'ACCEPTEE'
            GROUP BY m.id, m.login, m.nom, m.prenom
            ORDER BY nb_inscriptions DESC
            LIMIT ?
            """;
        List<Object[]> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Object[]{
                        rs.getInt   ("id"),
                        rs.getString("login"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getInt   ("nb_inscriptions")
                    });
                }
            }
        } catch (SQLException e) {
            throw new DAOException(
                "Erreur membres actifs : " + e.getMessage(), e);
        }
        return liste;
    }
    
    private Inscription construire(ResultSet rs) throws SQLException {
        Inscription ins = new Inscription();
        ins.setId        (rs.getInt   ("id"));
        ins.setMembreId  (rs.getInt   ("membre_id"));
        ins.setActiviteId(rs.getInt   ("activite_id"));

        String dd = rs.getString("date_demande");
        if (dd != null && !dd.isEmpty())
            ins.setDateDemande(LocalDate.parse(dd));

        ins.setStatut(StatutInscription.valueOf(rs.getString("statut")));

        // Durée et expiration — compatibilité si colonnes absentes (ancien .db)
        try {
            ins.setDureeMois(rs.getInt("duree_mois"));
            String de = rs.getString("date_expiration");
            if (de != null && !de.isEmpty())
                ins.setDateExpiration(LocalDate.parse(de));
        } catch (SQLException ignored) {
            // Ancienne base sans ces colonnes → valeurs par défaut déjà appliquées
        }
        return ins;
    }
}
