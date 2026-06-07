package controller;
import DAO.DAOException;
import DAO.MembreDAO;
import model.Membre;
import util.PasswordUtil;
import util.SessionManager;

public class AuthController {
    /** Nombre maximum de tentatives avant verrouillage */
    private static final int  MAX_TENTATIVES   = 5;

    /** Durée du verrouillage en millisecondes (2 minutes) */
    private static final long DUREE_VERROU_MS  = 2 * 60 * 1000L;

    /** Compteur de tentatives échouées pour la session courante */
    private int  tentativesEchouees = 0;

    /** Timestamp du verrouillage (0 = pas verrouillé) */
    private long timestampVerrouillage = 0;

    private final MembreDAO membreDAO;

    public AuthController() {
        this.membreDAO = new MembreDAO();
    }
    
    public Membre seConnecter(String login, String motDePasseClair)
            throws ControllerException {

        // ── 1. Vérifier le verrouillage ──────────────────────────────────────
        verifierVerrouillage();

        // ── 2. Validation basique des champs ─────────────────────────────────
        if (login == null || login.isBlank())
            throw new ControllerException("Veuillez saisir votre login.");
        if (motDePasseClair == null || motDePasseClair.isEmpty())
            throw new ControllerException("Veuillez saisir votre mot de passe.");

        try {
            // ── 3. Recherche en base ─────────────────────────────────────────────
            Membre membre = membreDAO.trouverParLogin(login.trim());

            // ── 4. Vérification mot de passe ─────────────────────────────────────
            if (membre == null ||
                !PasswordUtil.verifier(motDePasseClair, membre.getMotDePasse())) {

                enregistrerEchec(); // incrémenter le compteur
                throw new ControllerException(
                    "Login ou mot de passe incorrect."
                    + obtenirMessageTentatives());
            }

            // ── 5. Connexion réussie — ouvrir la session ─────────────────────────
            SessionManager.getInstance().ouvrirSession(membre);
            tentativesEchouees = 0; // réinitialiser le compteur

            System.out.println("[AUTH] Connexion réussie : " + membre.getNomComplet()
                + (membre.isEstAdmin() ? " [ADMIN]" : " [MEMBRE]"));

            return membre;

        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur de connexion à la base de données.", e);
        }
    }
    
    public void seDeconnecter() {
        Membre courant = SessionManager.getInstance().getMembreCourant();
        if (courant != null) {
            System.out.println("[AUTH] Déconnexion : " + courant.getNomComplet());
        }
        SessionManager.getInstance().fermerSession();
    }
    
    public boolean estPremierAcces() {
        Membre m = SessionManager.getInstance().getMembreCourant();
        return m != null && m.isPremierAcces();
    }
    
    public boolean estAdmin() {
        Membre m = SessionManager.getInstance().getMembreCourant();
        return m != null && m.isEstAdmin();
    }

    /**
     * Retourne le membre actuellement connecté.
     *
     * @return Membre connecté, ou null si personne n'est connecté
     */
    public Membre getMembreConnecte() {
        return SessionManager.getInstance().getMembreCourant();
    }

    /**
     * Vérifie qu'une session est bien active.
     * À utiliser en garde au début des méthodes sensibles des autres contrôleurs.
     *
     * @throws ControllerException si aucune session n'est ouverte
     */
    public static void exigerSession() throws ControllerException {
        if (SessionManager.getInstance().getMembreCourant() == null)
            throw new ControllerException("Accès refusé : aucune session active.");
    }

    /**
     * Vérifie que l'utilisateur connecté est administrateur.
     *
     * @throws ControllerException si l'utilisateur n'est pas admin
     */
    public static void exigerAdmin() throws ControllerException {
        exigerSession();
        Membre m = SessionManager.getInstance().getMembreCourant();
        if (!m.isEstAdmin())
            throw new ControllerException("Accès refusé : droits administrateur requis.");
    }
    
    /**
     * Enregistre un échec de connexion et verrouille le compte
     * si le nombre maximum de tentatives est atteint.
     */
    private void enregistrerEchec() {
        tentativesEchouees++;
        if (tentativesEchouees >= MAX_TENTATIVES) {
            timestampVerrouillage = System.currentTimeMillis();
            System.out.println("[AUTH] Compte verrouillé après "
                + MAX_TENTATIVES + " tentatives.");
        }
    }

    /**
     * Vérifie si le compte est actuellement verrouillé.
     * Si le délai est écoulé, le verrou est levé automatiquement.
     *
     * @throws ControllerException si le compte est encore verrouillé
     */
    private void verifierVerrouillage() throws ControllerException {
        if (timestampVerrouillage == 0) return; // pas verrouillé

        long ecoulé = System.currentTimeMillis() - timestampVerrouillage;
        if (ecoulé < DUREE_VERROU_MS) {
            long resteSecondes = (DUREE_VERROU_MS - ecoulé) / 1000;
            throw new ControllerException(
                "Trop de tentatives échouées. Réessayez dans "
                + resteSecondes + " secondes.");
        }

        // Délai écoulé — lever le verrou
        timestampVerrouillage = 0;
        tentativesEchouees    = 0;
    }

    /**
     * Retourne un message indiquant le nombre de tentatives restantes.
     * Retourne une chaîne vide si on n'approche pas de la limite.
     */
    private String obtenirMessageTentatives() {
        int restantes = MAX_TENTATIVES - tentativesEchouees;
        if (restantes <= 2 && restantes > 0) {
            return " (" + restantes + " tentative(s) restante(s) avant verrouillage)";
        }
        return "";
    }

}
