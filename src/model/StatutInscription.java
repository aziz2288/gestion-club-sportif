package model;

public enum StatutInscription {
    /** Demande soumise, en attente de décision de l'admin */
    EN_ATTENTE,

    /** Inscription validée par l'admin */
    ACCEPTEE,

    /** Inscription refusée par l'admin */
    REFUSEE;  // ← POINT-VIRGULE obligatoire ici (séparateur constantes / méthodes)

    /**
     * Retourne le libellé français pour l'affichage Swing.
     * Exemple : StatutInscription.EN_ATTENTE.getLibelle() → "En attente"
     */
    public String getLibelle() {
        switch (this) {
            case EN_ATTENTE: return "En attente";
            case ACCEPTEE:   return "Acceptée";
            case REFUSEE:    return "Refusée";
            default:         return name();
        }
    }
}
