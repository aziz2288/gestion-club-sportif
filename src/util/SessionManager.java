package util;
import model.Membre;

public class SessionManager {
    private static SessionManager instance = null;

    /** Membre actuellement connecté (null = personne) */
    private Membre membreCourant = null;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    /** Ouvre une session pour le membre authentifié. */
    public void ouvrirSession(Membre membre) {
        this.membreCourant = membre;
    }

    /** Ferme la session courante. */
    public void fermerSession() {
        this.membreCourant = null;
    }

    /** Retourne le membre connecté, ou null si aucune session. */
    public Membre getMembreCourant() {
        return membreCourant;
    }

    /** Raccourci : true si une session est active. */
    public boolean estConnecte() {
        return membreCourant != null;
    }

    /** Raccourci : true si le membre connecté est admin. */
    public boolean estAdmin() {
        return membreCourant != null && membreCourant.isEstAdmin();
    }
}
