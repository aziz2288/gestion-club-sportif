package model;
import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;


public class Membre {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern TEL_PATTERN =
    		
        Pattern.compile("^[0-9]{8,15}$");
    // INTEGER PRIMARY KEY AUTOINCREMENT
    private int id;

    // TEXT NOT NULL UNIQUE
    private String    login;

    // TEXT NOT NULL  (haché SHA-256 par PasswordUtil)
    private String    motDePasse;

    // TEXT NOT NULL
    private String    nom;
    private String    prenom;

    // TEXT  (format ISO "YYYY-MM-DD", converti via LocalDate)
    private LocalDate dateNaissance;

    // TEXT
    private String    adresse;
    private String    telephone;

    // TEXT NOT NULL UNIQUE
    private String    email;

    // REAL
    private double    poids;   // kg
    private double    taille;  // cm

    // INTEGER  (0 = false, 1 = true — convention SQLite)
    private boolean   estAdmin;
    private boolean   premierAcces;

    // TEXT  (format ISO "YYYY-MM-DD")
    private LocalDate dateInscription;
    
    public Membre() {
        this.dateInscription = LocalDate.now();
        this.premierAcces    = true;
        this.estAdmin        = false;
    }

    /** Constructeur pour la création d'un nouveau membre (id généré par SQLite) */
    public Membre(String login, String motDePasse, String nom, String prenom,
                  LocalDate dateNaissance, String adresse,
                  String telephone, String email,
                  double poids, double taille) {
        this();
        setLogin(login);
        setMotDePasse(motDePasse);
        setNom(nom);
        setPrenom(prenom);
        setDateNaissance(dateNaissance);
        setAdresse(adresse);
        setTelephone(telephone);
        setEmail(email);
        setPoids(poids);
        setTaille(taille);
    }
    
    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("Id invalide.");
        this.id = id;
    }

    public String getLogin() { return login; }
    public void setLogin(String login) {
        if (login == null || login.trim().length() < 3)
            throw new IllegalArgumentException("Login invalide (min. 3 caractères).");
        this.login = login.trim();
    }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.isEmpty())
            throw new IllegalArgumentException("Mot de passe obligatoire.");
        this.motDePasse = motDePasse;
    }

    public String getNom() { return nom; }
    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty())
            throw new IllegalArgumentException("Nom obligatoire.");
        this.nom = nom.trim();
    }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) {
        if (prenom == null || prenom.trim().isEmpty())
            throw new IllegalArgumentException("Prénom obligatoire.");
        this.prenom = prenom.trim();
    }

    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate d) {
        if (d == null || d.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Date de naissance invalide.");
        this.dateNaissance = d;
    }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) {
        this.adresse = (adresse != null) ? adresse.trim() : null;
    }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) {
        if (telephone != null && !telephone.isBlank()
                && !TEL_PATTERN.matcher(telephone.replaceAll("\\s", "")).matches())
            throw new IllegalArgumentException("Téléphone invalide (8-15 chiffres).");
        this.telephone = (telephone != null && !telephone.isBlank())
            ? telephone.trim() : null;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches())
            throw new IllegalArgumentException("Email invalide.");
        this.email = email.toLowerCase().trim();
    }

    public double getPoids() { return poids; }
    public void setPoids(double poids) {
        if (poids > 0 && (poids < 20 || poids > 300))
            throw new IllegalArgumentException("Poids invalide (20-300 kg).");
        this.poids = poids;
    }

    public double getTaille() { return taille; }
    public void setTaille(double taille) {
        if (taille > 0 && (taille < 100 || taille > 250))
            throw new IllegalArgumentException("Taille invalide (100-250 cm).");
        this.taille = taille;
    }

    public boolean isEstAdmin()         { return estAdmin; }
    public void    setEstAdmin(boolean v)   { this.estAdmin = v; }

    public boolean isPremierAcces()      { return premierAcces; }
    public void    setPremierAcces(boolean v) { this.premierAcces = v; }

    public LocalDate getDateInscription()        { return dateInscription; }
    public void      setDateInscription(LocalDate d) { this.dateInscription = d; }
    
    /** Âge calculé à partir de la date de naissance. */
    public int getAge() {
        if (dateNaissance == null) return 0;
        return Period.between(dateNaissance, LocalDate.now()).getYears();
    }

    /** IMC = poids / (taille_en_m)². Arrondi à 2 décimales. */
    public double getIMC() {
        if (taille <= 0 || poids <= 0) return 0;
        double tm = taille / 100.0;
        return Math.round((poids / (tm * tm)) * 100.0) / 100.0;
    }

    /** "Prénom NOM" */
    public String getNomComplet() {
        return prenom + " " + nom.toUpperCase();
    }

    /** Vrai si les champs obligatoires sont renseignés. */
    public boolean isValide() {
        return login != null && !login.isEmpty()
            && nom   != null && !nom.isEmpty()
            && prenom != null && !prenom.isEmpty()
            && email  != null && !email.isEmpty()
            && dateNaissance != null;
    }
    
    @Override
    public String toString() {
        return "Membre{id=" + id
            + ", login='"  + login + '\''
            + ", nom='"    + getNomComplet() + '\''
            + ", email='"  + email + '\''
            + ", age="     + getAge()
            + ", admin="   + estAdmin + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Membre)) return false;
        Membre m = (Membre) o;
        return id == m.id || (login != null && login.equals(m.login));
    }

    @Override
    public int hashCode() {
        return login != null ? login.hashCode() : id;
    }
    
}
