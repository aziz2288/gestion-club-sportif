package application;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import util.DatabaseConnection;
import view.LoginView;

public class Main {

    public static void main(String[] args) {

        // 1. Look and Feel natif
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Look and Feel non disponible : " + e.getMessage());
        }

        // 2. Initialisation SQLite (doit se faire AVANT l'EDT)
        try {
            DatabaseConnection.getInstance();
            util.NotificationScheduler.getInstance().demarrer();
            try {
                controller.MembreController mc = new controller.MembreController();
                mc.creerMembre(
                    "admin",
                    "Admin123",
                    "Administrateur",
                    "Club",
                    null,
                    "Siège social",
                    "00000000",
                    "admin@club.fr",
                    0,
                    0,
                    true
                );
                System.out.println("[MAIN] Compte admin créé.");
            } catch (Exception ex) {
                System.out.println("[MAIN] Admin : " + ex.getMessage());
            }
            System.out.println("[MAIN] Base de données initialisée.");
        } catch (RuntimeException e) {
            javax.swing.JOptionPane.showMessageDialog(
                null,
                "Impossible d'initialiser la base de données :\n" + e.getMessage()
                + "\n\nVérifiez que sqlite-jdbc.jar est dans le classpath.",
                "Erreur de démarrage",
                javax.swing.JOptionPane.ERROR_MESSAGE
            );
            System.exit(1);
        }

        // 3. Shutdown hook — fermeture propre
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            util.NotificationScheduler.getInstance().shutdown();  // ← ajouter
            DatabaseConnection.getInstance().fermer();
            System.out.println("[MAIN] Application fermée proprement.");
        }));

        // 4. Lancement de l'interface sur l'EDT
        SwingUtilities.invokeLater(() -> {
            LoginView login = new LoginView();
            login.setVisible(true);
            
            
        });
    }
}
