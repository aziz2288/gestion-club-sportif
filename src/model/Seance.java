package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Seance {
    public enum Salle {
        SALLE_A("Salle A", 20),
        SALLE_B("Salle B", 30),
        SALLE_C("Salle C", 40),
        SALLE_D("Salle D", 50);

        private final String libelle;
        private final int    capacite;

        Salle(String libelle, int capacite) {
            this.libelle  = libelle;
            this.capacite = capacite;
        }

        public String getLibelle()  { return libelle; }
        public int    getCapacite() { return capacite; }

        /** Retrouver une Salle depuis son libellé (ex: "Salle B") */
        public static Salle depuisLibelle(String lib) {
            for (Salle s : values())
                if (s.libelle.equalsIgnoreCase(lib)) return s;
            throw new IllegalArgumentException("Salle inconnue : " + lib);
        }

        /** Tableau des libellés pour la JComboBox */
        public static String[] libelles() {
            return new String[]{
                SALLE_A.libelle, SALLE_B.libelle,
                SALLE_C.libelle, SALLE_D.libelle
            };
        }
    }
    private int       id;
    private int       activiteId;
    private LocalDate date;         // jour de la séance
    private LocalTime tempsDebut;   // heure de début
    private LocalTime tempsFin;     // heure de fin
    private Salle     salle;        // salle choisie (enum)
    private int       capacite;     // déduit automatiquement de la salle
    
    public Seance() {}

    /**
     * Constructeur principal utilisé lors de la création d'une séance.
     * La capacité est déduite automatiquement de la salle.
     */
    public Seance(int activiteId, LocalDate date,
                  LocalTime tempsDebut, LocalTime tempsFin, Salle salle) {
        setActiviteId(activiteId);
        setDate(date);
        setTempsDebut(tempsDebut);
        setTempsFin(tempsFin);
        setSalle(salle);  // setSalle affecte aussi capacite automatiquement
    }
    
    public int       getId()          { return id; }
    public void      setId(int id)    { this.id = id; }

    public int       getActiviteId()  { return activiteId; }
    public void      setActiviteId(int v) {
        if (v <= 0) throw new IllegalArgumentException("activiteId invalide.");
        this.activiteId = v;
    }

    public LocalDate getDate()        { return date; }
    public void      setDate(LocalDate d) {
        if (d == null)
            throw new IllegalArgumentException("La date est obligatoire.");
        this.date = d;
    }

    public LocalTime getTempsDebut()  { return tempsDebut; }
    public void      setTempsDebut(LocalTime t) {
        if (t == null)
            throw new IllegalArgumentException("L'heure de début est obligatoire.");
        this.tempsDebut = t;
    }

    public LocalTime getTempsFin()    { return tempsFin; }
    public void      setTempsFin(LocalTime t) {
        if (t == null)
            throw new IllegalArgumentException("L'heure de fin est obligatoire.");
        if (tempsDebut != null && !t.isAfter(tempsDebut))
            throw new IllegalArgumentException(
                "L'heure de fin doit être après l'heure de début.");
        this.tempsFin = t;
    }

    public Salle     getSalle()       { return salle; }
    public void      setSalle(Salle s) {
        if (s == null)
            throw new IllegalArgumentException("La salle est obligatoire.");
        this.salle    = s;
        this.capacite = s.getCapacite(); // affectation automatique
    }

    public int       getCapacite()    { return capacite; }
    // Pas de setCapacite public — valeur automatique via setSalle()
    public void      setCapacite(int c) { this.capacite = c; } // usage DAO uniquement

    @Override
    public String toString() {
        return "Seance{id=" + id
            + ", activiteId=" + activiteId
            + ", date="       + date
            + ", debut="      + tempsDebut
            + ", fin="        + tempsFin
            + ", salle="      + (salle != null ? salle.getLibelle() : "?")
            + ", capacite="   + capacite + '}';
    }
}
