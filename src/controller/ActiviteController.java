package controller;
import DAO.ActiviteDAO;
import DAO.DAOException;
import model.Activite;

import java.util.List;

public class ActiviteController {
    private final ActiviteDAO activiteDAO;

    private static final int NOM_MIN = 3;

    public ActiviteController() {
        this.activiteDAO = new ActiviteDAO();
    }
    
    public Activite creerActivite(String nom, String description)
            throws ControllerException {
        validerNom(nom);
        try {
            if (activiteDAO.nomExiste(nom.trim(), 0))
                throw new ControllerException(
                    "Une activité nommée '" + nom.trim() + "' existe déjà.");

            Activite a = new Activite(
                nom.trim(),
                description != null ? description.trim() : ""
            );
            boolean ok = activiteDAO.ajouter(a);
            if (!ok) throw new ControllerException(
                "Échec de la création de l'activité.");
            return a;
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur base de données : " + e.getMessage(), e);
        }
    }
    
    public List<Activite> obtenirToutesLesActivites()
            throws ControllerException {
        try {
            return activiteDAO.trouverToutes();
        } catch (DAOException e) {
            throw new ControllerException(
                "Impossible de charger les activités : " + e.getMessage(), e);
        }
    }

    public List<Activite> obtenirActivitesActives()
            throws ControllerException {
        try {
            return activiteDAO.trouverActives();
        } catch (DAOException e) {
            throw new ControllerException(
                "Impossible de charger les activités : " + e.getMessage(), e);
        }
    }

    public Activite obtenirActiviteParId(int id)
            throws ControllerException {
        try {
            Activite a = activiteDAO.trouverParId(id);
            if (a == null)
                throw new ControllerException(
                    "Aucune activité trouvée avec l'id " + id);
            return a;
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur recherche : " + e.getMessage(), e);
        }
    }
    
    public Activite modifierActivite(int id, String nom,
            String description, boolean actif)
			throws ControllerException {
			Activite a = obtenirActiviteParId(id);
			validerNom(nom);
		try {
			if (activiteDAO.nomExiste(nom.trim(), id))
				throw new ControllerException(
				"Une autre activité nommée '" + nom.trim() + "' existe déjà.");
			
			a.setNom(nom.trim());
			a.setDescription(description != null ? description.trim() : "");
			a.setActif(actif);
			
			boolean ok = activiteDAO.modifier(a);
			if (!ok) throw new ControllerException(
					"Échec de la mise à jour.");
			return a;
		} catch (DAOException e) {
			throw new ControllerException(
			"Erreur base de données : " + e.getMessage(), e);
		}
	}
    
    public void supprimerActivite(int id) throws ControllerException {
        try {
            if (activiteDAO.trouverParId(id) == null)
                throw new ControllerException(
                    "Activité introuvable (id=" + id + ").");
            boolean ok = activiteDAO.supprimer(id);
            if (!ok) throw new ControllerException(
                "Échec de la suppression.");
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur base de données : " + e.getMessage(), e);
        }
    }
    
    public List<Object[]> getActivitesPopulaires(int limite)
            throws ControllerException {
        if (limite <= 0) limite = 5;
        try {
            return activiteDAO.getActivitesPopulaires(limite);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur statistiques activités : " + e.getMessage(), e);
        }
    }

    public int compterActivites() throws ControllerException {
        try {
            return activiteDAO.compter();
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur comptage : " + e.getMessage(), e);
        }
    }

    private void validerNom(String nom) throws ControllerException {
        if (nom == null || nom.isBlank())
            throw new ControllerException("Le nom est obligatoire.");
        if (nom.trim().length() < NOM_MIN)
            throw new ControllerException(
                "Le nom doit contenir au moins " + NOM_MIN + " caractères.");
    }
}
