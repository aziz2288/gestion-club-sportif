package controller;
import DAO.DAOException;
import DAO.MembreDAO;
import model.Membre;
import util.PasswordUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

public class MembreController {
    private final MembreDAO membreDAO;

    // Patterns de validation (partagés avec le modèle, réutilisés ici pour les messages)
    private static final Pattern EMAIL   = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern TEL     = Pattern.compile("^[0-9]{8,15}$");
    private static final int     LOGIN_MIN = 3;
    private static final int     MDP_MIN   = 6;

    public MembreController() {
        this.membreDAO = new MembreDAO();
    }
    
    public Membre creerMembre(String login, String motDePasse,
            String nom, String prenom,
            LocalDate dateNaissance,
            String adresse, String telephone, String email,
            double poids, double taille,
            boolean estAdmin) throws ControllerException {
		// ── 1. Validation des champs ─────────────────────────────────────────
		validerLogin(login);
		validerMotDePasse(motDePasse);
		validerNomPrenom(nom, "nom");
		validerNomPrenom(prenom, "prénom");
		validerEmail(email);
		validerTelephone(telephone);
		if (poids  > 0) validerPoids(poids);
		if (taille > 0) validerTaille(taille);
		
		// ── 2. Vérification unicité en base ──────────────────────────────────
		try {
			if (membreDAO.loginExiste(login))
			throw new ControllerException("Le login '" + login + "' est déjà utilisé.");
			if (membreDAO.emailExiste(email, 0))
			throw new ControllerException("L'email '" + email + "' est déjà utilisé.");
			
			// ── 3. Construction de l'objet ───────────────────────────────────────
			Membre membre = new Membre();
			membre.setLogin(login);
			membre.setMotDePasse(PasswordUtil.hacher(motDePasse)); // hachage SHA-256
			membre.setNom(nom);
			membre.setPrenom(prenom);
			if (dateNaissance != null) membre.setDateNaissance(dateNaissance);
			if (adresse  != null && !adresse.isBlank())  membre.setAdresse(adresse);
			if (telephone != null && !telephone.isBlank()) membre.setTelephone(telephone);
			membre.setEmail(email);
			if (poids  > 0) membre.setPoids(poids);
			if (taille > 0) membre.setTaille(taille);
			membre.setEstAdmin(estAdmin);
			membre.setPremierAcces(true);
			
			// ── 4. Persistance ───────────────────────────────────────────────────
			boolean ok = membreDAO.ajouter(membre);
			if (!ok) throw new ControllerException("Échec de la création du membre.");
			
			return membre; // id injecté par le DAO
		
		} catch (DAOException e) {
		throw new ControllerException("Erreur base de données : " + e.getMessage(), e);
		}
	}
    
    public List<Membre> obtenirTousLesMembres() throws ControllerException {
        try {
            return membreDAO.trouverTous();
        } catch (DAOException e) {
            throw new ControllerException("Impossible de charger les membres : " + e.getMessage(), e);
        }
    }
    
    public Membre obtenirMembreParId(int id) throws ControllerException {
        try {
            Membre m = membreDAO.trouverParId(id);
            if (m == null)
                throw new ControllerException("Aucun membre trouvé avec l'id " + id);
            return m;
        } catch (DAOException e) {
            throw new ControllerException("Erreur recherche membre : " + e.getMessage(), e);
        }
    }
    
    public Membre modifierMembre(int id,
            String nom, String prenom,
            LocalDate dateNaissance,
            String adresse, String telephone, String email,
            double poids, double taille,
            boolean estAdmin) throws ControllerException {
		// ── 1. Vérifier que le membre existe ─────────────────────────────────
		Membre membre = obtenirMembreParId(id);
		
		// ── 2. Validation ────────────────────────────────────────────────────
		validerNomPrenom(nom, "nom");
		validerNomPrenom(prenom, "prénom");
		validerEmail(email);
		if (telephone != null && !telephone.isBlank()) validerTelephone(telephone);
		if (poids  > 0) validerPoids(poids);
		if (taille > 0) validerTaille(taille);
		
		try {
			// ── 3. Vérifier unicité email (en excluant ce membre) ────────────────
			if (membreDAO.emailExiste(email, id))
			throw new ControllerException("L'email '" + email + "' est déjà utilisé.");
			
			// ── 4. Appliquer les nouvelles valeurs ───────────────────────────────
			membre.setNom(nom);
			membre.setPrenom(prenom);
			if (dateNaissance != null) membre.setDateNaissance(dateNaissance);
			if (adresse  != null) membre.setAdresse(adresse);
			if (telephone != null) membre.setTelephone(telephone);
			membre.setEmail(email);
			if (poids  > 0) membre.setPoids(poids);
			if (taille > 0) membre.setTaille(taille);
			membre.setEstAdmin(estAdmin);
			
			// ── 5. Persistance ───────────────────────────────────────────────────
			boolean ok = membreDAO.modifier(membre);
			if (!ok) throw new ControllerException("Échec de la mise à jour du membre.");
			
			return membre;
		
		} catch (DAOException e) {
		throw new ControllerException("Erreur base de données : " + e.getMessage(), e);
		}
	}
    
    public void changerMotDePasse(int membreId,
            String ancienMdp,
            String nouveauMdp,
            String confirmation,
            boolean resetAdmin) throws ControllerException {
		// ── 1. Validation du nouveau mot de passe ────────────────────────────
		validerMotDePasse(nouveauMdp);
		
		if (!nouveauMdp.equals(confirmation))
		throw new ControllerException("Les deux mots de passe ne correspondent pas.");
		
		try {
			Membre membre = membreDAO.trouverParId(membreId);
			if (membre == null)
			throw new ControllerException("Membre introuvable.");
			
			// ── 2. Vérifier l'ancien mot de passe (sauf reset admin) ─────────────
			if (!resetAdmin) {
			if (ancienMdp == null || ancienMdp.isBlank())
			throw new ControllerException("L'ancien mot de passe est requis.");
			if (!PasswordUtil.verifier(ancienMdp, membre.getMotDePasse()))
			throw new ControllerException("Ancien mot de passe incorrect.");
			}
			
			// ── 3. Hacher et persister ───────────────────────────────────────────
			String hash = PasswordUtil.hacher(nouveauMdp);
			boolean ok = membreDAO.modifierMotDePasse(membreId, hash);
			if (!ok) throw new ControllerException("Échec du changement de mot de passe.");
		
		} catch (DAOException e) {
		throw new ControllerException("Erreur base de données : " + e.getMessage(), e);
		}
	}
    
    public void supprimerMembre(int idASupprimer, int idAdminCourant)
            throws ControllerException {

        if (idASupprimer == idAdminCourant)
            throw new ControllerException("Un administrateur ne peut pas supprimer son propre compte.");

        try {
            if (membreDAO.trouverParId(idASupprimer) == null)
                throw new ControllerException("Membre introuvable (id = " + idASupprimer + ").");

            boolean ok = membreDAO.supprimer(idASupprimer);
            if (!ok) throw new ControllerException("Échec de la suppression du membre.");

        } catch (DAOException e) {
            throw new ControllerException("Erreur base de données : " + e.getMessage(), e);
        }
    }
    
    public int compterMembres() throws ControllerException {
        try {
            return membreDAO.compter();
        } catch (DAOException e) {
            throw new ControllerException("Erreur comptage : " + e.getMessage(), e);
        }
    }
    
    private void validerLogin(String login) throws ControllerException {
        if (login == null || login.isBlank())
            throw new ControllerException("Le login est obligatoire.");
        if (login.trim().length() < LOGIN_MIN)
            throw new ControllerException("Le login doit contenir au moins " + LOGIN_MIN + " caractères.");
        if (login.contains(" "))
            throw new ControllerException("Le login ne doit pas contenir d'espaces.");
    }

    private void validerMotDePasse(String mdp) throws ControllerException {
        if (mdp == null || mdp.isBlank())
            throw new ControllerException("Le mot de passe est obligatoire.");
        if (mdp.length() < MDP_MIN)
            throw new ControllerException("Le mot de passe doit contenir au moins " + MDP_MIN + " caractères.");
    }

    private void validerNomPrenom(String valeur, String champ) throws ControllerException {
        if (valeur == null || valeur.isBlank())
            throw new ControllerException("Le champ '" + champ + "' est obligatoire.");
        if (valeur.trim().length() < 2)
            throw new ControllerException("Le champ '" + champ + "' doit contenir au moins 2 caractères.");
    }

    private void validerEmail(String email) throws ControllerException {
        if (email == null || email.isBlank())
            throw new ControllerException("L'email est obligatoire.");
        if (!EMAIL.matcher(email.trim()).matches())
            throw new ControllerException("L'adresse email '" + email + "' est invalide.");
    }

    private void validerTelephone(String tel) throws ControllerException {
        if (tel != null && !tel.isBlank()) {
            String nettoye = tel.replaceAll("\\s", "");
            if (!TEL.matcher(nettoye).matches())
                throw new ControllerException("Le numéro de téléphone '" + tel + "' est invalide (8-15 chiffres).");
        }
    }

    private void validerPoids(double poids) throws ControllerException {
        if (poids < 20 || poids > 300)
            throw new ControllerException("Le poids doit être entre 20 et 300 kg.");
    }

    private void validerTaille(double taille) throws ControllerException {
        if (taille < 100 || taille > 250)
            throw new ControllerException("La taille doit être entre 100 et 250 cm.");
    }
}
