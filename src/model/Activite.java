package model;

public class Activite {
    private int     id;
    private String  nom;
    private String  description;
    private boolean actif;

    public Activite() { this.actif = true; }

    public Activite(String nom, String description) {
        this();
        setNom(nom);
        this.description = description;
    }

    // Getters & Setters avec validation minimale
    public int getId(){ return id; }
    public void setId(int id){ this.id = id; }

    public String getNom(){ return nom; }
    public void setNom(String nom) {
        if (nom == null || nom.isBlank())
            throw new IllegalArgumentException("Le nom de l'activité est obligatoire.");
        this.nom = nom.trim();
    }

    public String  getDescription()    { return description; }
    public void    setDescription(String d) { this.description = d; }

    public boolean isActif()           { return actif; }
    public void    setActif(boolean a) { this.actif = a; }

    @Override
    public String toString() {
        return "Activite{id=" + id + ", nom='" + nom
             + "', actif=" + actif + '}';
    }

}
