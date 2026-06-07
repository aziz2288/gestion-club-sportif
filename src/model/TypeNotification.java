package model;

public enum TypeNotification {
    // ── Notifications MEMBRE ──────────────────────────────────────────────

    /** Inscription à une activité validée par l'admin. */
    INSCRIPTION_ACCEPTEE(
        "✔ Inscription acceptée",
        "✔", "#27AE60", false),

    /** Inscription à une activité refusée par l'admin. */
    INSCRIPTION_REFUSEE(
        "✘ Inscription refusée",
        "✘", "#C0392B", false),

    /** Inscription expire dans <= 7 jours. */
    INSCRIPTION_EXPIRE_BIENTOT(
        "⚠ Inscription bientôt expirée",
        "⚠", "#E67E22", false),

    /** Inscription expirée (dateExpiration < aujourd'hui). */
    INSCRIPTION_EXPIREE(
        "🕐 Inscription expirée",
        "🕐", "#E74C3C", false),

    /** Rappel 24h avant une séance à laquelle le membre participe. */
    SEANCE_RAPPEL_24H(
        "🔔 Rappel séance demain",
        "🔔", "#2980B9", false),

    /** Une séance à laquelle le membre participait a été supprimée. */
    SEANCE_ANNULEE(
        "❌ Séance annulée",
        "❌", "#C0392B", false),

    // ── Notifications ADMIN ───────────────────────────────────────────────

    /** Nouveau membre en attente d'approbation d'inscription. */
    NOUVELLE_INSCRIPTION(
        "📋 Nouvelle inscription en attente",
        "📋", "#8E44AD", true),

    /** Toutes les séances d'une activité sont complètes. */
    ACTIVITE_COMPLETE(
        "🏁 Activité complète",
        "🏁", "#E67E22", true),

    /** Une séance spécifique est complète (plus de places). */
    SEANCE_COMPLETE(
        "🏁 Séance complète",
        "🏁", "#E67E22", true),

    /** L'inscription d'un membre a expiré (info admin). */
    INSCRIPTION_EXPIREE_ADMIN(
        "🕐 Inscription expirée (membre)",
        "🕐", "#95A5A6", true),

    /** Renouvellement d'inscription soumis par un membre. */
    RENOUVELLEMENT_INSCRIPTION(
        "🔄 Renouvellement en attente",
        "🔄", "#2980B9", true);

    // ─────────────────────────────────────────────────────────────────────

    private final String  libelle;     // titre affiché dans la vue
    private final String  icone;       // emoji affiché devant le message
    private final String  couleurHex;  // couleur de la bande latérale
    private final boolean pourAdmin;   // true = notif admin, false = notif membre

    TypeNotification(String libelle, String icone,
                     String couleurHex, boolean pourAdmin) {
        this.libelle    = libelle;
        this.icone      = icone;
        this.couleurHex = couleurHex;
        this.pourAdmin  = pourAdmin;
    }

    public String  getLibelle()    { return libelle; }
    public String  getIcone()      { return icone; }
    public String  getCouleurHex() { return couleurHex; }
    public boolean isPourAdmin()   { return pourAdmin; }

    /** Retourne la couleur java.awt.Color depuis le code hex. */
    public java.awt.Color getCouleur() {
        return java.awt.Color.decode(couleurHex);
    }
}
