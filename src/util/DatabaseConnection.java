package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:club_sportif.db";

    private static DatabaseConnection instance   = null;
    private        Connection          connection = null;

    private DatabaseConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            connection.createStatement()
                .execute("PRAGMA foreign_keys = ON");
            System.out.println(
                "[DB] Connexion SQLite établie : " + DB_URL);
            creerTables();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                "Driver SQLite introuvable.", e);
        } catch (SQLException e) {
            throw new RuntimeException(
                "Impossible d'ouvrir la base : " + e.getMessage(), e);
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
                connection.createStatement()
                    .execute("PRAGMA foreign_keys = ON");
                System.out.println("[DB] Reconnexion effectuée.");
            }
        } catch (SQLException e) {
            throw new RuntimeException(
                "Erreur reconnexion : " + e.getMessage(), e);
        }
        return connection;
    }
    
    private void creerTables() throws SQLException {
        try (Statement st = connection.createStatement()) {

            // ── 1. membres ───────────────────────────────────────────────────
            st.execute("""
                CREATE TABLE IF NOT EXISTS membres (
                    id               INTEGER PRIMARY KEY AUTOINCREMENT,
                    login            TEXT    NOT NULL UNIQUE,
                    mot_de_passe     TEXT    NOT NULL,
                    nom              TEXT    NOT NULL,
                    prenom           TEXT    NOT NULL,
                    date_naissance   TEXT,
                    adresse          TEXT,
                    telephone        TEXT,
                    email            TEXT    NOT NULL UNIQUE,
                    poids            REAL    DEFAULT 0,
                    taille           REAL    DEFAULT 0,
                    est_admin        INTEGER DEFAULT 0,
                    premier_acces    INTEGER DEFAULT 1,
                    date_inscription TEXT    DEFAULT (date('now'))
                )
                """);

            // ── 2. activites ─────────────────────────────────────────────────
            st.execute("""
                CREATE TABLE IF NOT EXISTS activites (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom         TEXT    NOT NULL,
                    description TEXT,
                    actif       INTEGER DEFAULT 1
                )
                """);

            // ── 3. seances ───────────────────────────────────────────────────
            st.execute("""
                CREATE TABLE IF NOT EXISTS seances (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    activite_id INTEGER NOT NULL,
                    date        TEXT    NOT NULL,
                    temps_debut TEXT    NOT NULL,
                    temps_fin   TEXT    NOT NULL,
                    salle       TEXT    NOT NULL,
                    capacite    INTEGER NOT NULL,
                    FOREIGN KEY (activite_id)
                        REFERENCES activites(id) ON DELETE CASCADE
                )
                """);

            // ── 4. inscriptions ──────────────────────────────────────────────
            st.execute("""
                CREATE TABLE IF NOT EXISTS inscriptions (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    membre_id       INTEGER NOT NULL,
                    activite_id     INTEGER NOT NULL,
                    date_demande    TEXT    DEFAULT (date('now')),
                    statut          TEXT    DEFAULT 'EN_ATTENTE',
                    duree_mois      INTEGER DEFAULT 1,
                    date_expiration TEXT,
                    FOREIGN KEY (membre_id)
                        REFERENCES membres(id)   ON DELETE CASCADE,
                    FOREIGN KEY (activite_id)
                        REFERENCES activites(id) ON DELETE CASCADE,
                    UNIQUE (membre_id, activite_id)
                )
                """);

            // ── 5. participations ────────────────────────────────────────────
            st.execute("""
                CREATE TABLE IF NOT EXISTS participations (
                    id               INTEGER PRIMARY KEY AUTOINCREMENT,
                    membre_id        INTEGER NOT NULL,
                    seance_id        INTEGER NOT NULL,
                    date_inscription TEXT    DEFAULT (datetime('now')),
                    FOREIGN KEY (membre_id)
                        REFERENCES membres(id)  ON DELETE CASCADE,
                    FOREIGN KEY (seance_id)
                        REFERENCES seances(id)  ON DELETE CASCADE,
                    UNIQUE (membre_id, seance_id)
                )
                """);

            // ── 6. notifications ─────────────────────────────────────────────
            st.execute("""
                CREATE TABLE IF NOT EXISTS notifications (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    membre_id     INTEGER NOT NULL,
                    type          TEXT    NOT NULL,
                    message       TEXT    NOT NULL,
                    date_creation TEXT    DEFAULT (datetime('now')),
                    lu            INTEGER DEFAULT 0,
                    lien_id       INTEGER DEFAULT NULL,
                    FOREIGN KEY (membre_id)
                        REFERENCES membres(id) ON DELETE CASCADE
                )
                """);

            // ── Index ─────────────────────────────────────────────────────────
            // Inscriptions
            st.execute("CREATE INDEX IF NOT EXISTS idx_insc_membre   ON inscriptions(membre_id)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_insc_activite  ON inscriptions(activite_id)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_insc_statut    ON inscriptions(statut)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_insc_expir     ON inscriptions(date_expiration)");

            // Participations
            st.execute("CREATE INDEX IF NOT EXISTS idx_part_membre    ON participations(membre_id)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_part_seance    ON participations(seance_id)");

            // Notifications
            st.execute("CREATE INDEX IF NOT EXISTS idx_notif_membre   ON notifications(membre_id)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_notif_lu       ON notifications(lu)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_notif_type     ON notifications(type)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_notif_lien     ON notifications(lien_id)");

            System.out.println(
                "[DB] Tables vérifiées / créées avec succès.");
        }
    }
    
    public void fermer() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connexion SQLite fermée.");
            }
        } catch (SQLException e) {
            System.err.println(
                "[DB] Erreur fermeture : " + e.getMessage());
        } finally {
            instance   = null;
            connection = null;
        }
    }
}