package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Inscription {
    public static final int DUREE_MIN     = 1;   // 1 mois minimum
    public static final int DUREE_MAX     = 12;  // 12 mois maximum
    public static final int DUREE_DEFAUT  = 1;   // défaut à l'inscription

    private int              id;
    private int              membreId;
    private int              activiteId;
    private LocalDate        dateDemande;
    private StatutInscription statut;
    private int              dureeMois;      // durée choisie (1-12)
    private LocalDate        dateExpiration; // dateDemande + dureeMois mois
    
    public Inscription() {
        this.statut     = StatutInscription.EN_ATTENTE;
        this.dateDemande = LocalDate.now();
        this.dureeMois   = DUREE_DEFAUT;
        calculerDateExpiration();
    }

    public Inscription(int membreId, int activiteId, int dureeMois) {
        this();
        setMembreId(membreId);
        setActiviteId(activiteId);
        setDureeMois(dureeMois); // recalcule dateExpiration
    }
    
    public int               getId()           { return id; }
    public void              setId(int id)     { this.id = id; }

    public int               getMembreId()     { return membreId; }
    public void              setMembreId(int v) {
        if (v <= 0) throw new IllegalArgumentException("membreId invalide.");
        this.membreId = v;
    }

    public int               getActiviteId()   { return activiteId; }
    public void              setActiviteId(int v) {
        if (v <= 0) throw new IllegalArgumentException("activiteId invalide.");
        this.activiteId = v;
    }

    public LocalDate          getDateDemande()  { return dateDemande; }
    public void               setDateDemande(LocalDate d) {
        this.dateDemande = d;
        calculerDateExpiration();
    }

    public StatutInscription  getStatut()       { return statut; }
    public void               setStatut(StatutInscription s) {
        if (s == null) throw new IllegalArgumentException("Statut invalide.");
        this.statut = s;
    }

    public int               getDureeMois()    { return dureeMois; }
    public void              setDureeMois(int duree) {
        if (duree < DUREE_MIN || duree > DUREE_MAX)
            throw new IllegalArgumentException(
                "La durée doit être entre " + DUREE_MIN
                + " et " + DUREE_MAX + " mois.");
        this.dureeMois = duree;
        calculerDateExpiration();
    }

    public LocalDate          getDateExpiration() { return dateExpiration; }
    /** Usage DAO uniquement — lors de la reconstruction depuis la base. */
    public void               setDateExpiration(LocalDate d) {
        this.dateExpiration = d;
    }
    
    private void calculerDateExpiration() {
        if (dateDemande != null)
            this.dateExpiration = dateDemande.plusMonths(dureeMois);
    }

    /**
     * Vérifie si l'inscription est encore valide aujourd'hui.
     * @return true si dateExpiration est aujourd'hui ou dans le futur
     */
    public boolean estValide() {
        if (dateExpiration == null) return false;
        return !LocalDate.now().isAfter(dateExpiration);
    }

    /**
     * Nombre de jours restants avant expiration.
     * Retourne 0 si déjà expirée.
     */
    public long joursRestants() {
        if (dateExpiration == null || !estValide()) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), dateExpiration);
    }

    /**
     * Libellé lisible de l'expiration pour l'affichage.
     * Ex : "Expire dans 23 jours (15/06/2025)"
     *      "Expirée le 10/03/2025"
     */
    public String getLibelleExpiration() {
        if (dateExpiration == null) return "—";
        String dateStr = dateExpiration.getDayOfMonth() + "/"
            + dateExpiration.getMonthValue() + "/"
            + dateExpiration.getYear();
        if (!estValide())
            return "⚠ Expirée le " + dateStr;
        long jours = joursRestants();
        if (jours <= 7)
            return "⚠ Expire dans " + jours + " j (" + dateStr + ")";
        return "✔ Expire le " + dateStr;
    }

    @Override
    public String toString() {
        return "Inscription{id=" + id
            + ", membreId="      + membreId
            + ", activiteId="    + activiteId
            + ", statut="        + statut
            + ", duree="         + dureeMois + "mois"
            + ", expiration="    + dateExpiration + '}';
    }
    
}
