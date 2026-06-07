package controller;
import DAO.ActiviteDAO;
import DAO.DAOException;
import DAO.SeanceDAO;
import model.Seance;
import model.Seance.Salle;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class SeanceController {
    private final SeanceDAO   seanceDAO;
    private final ActiviteDAO activiteDAO;

    public SeanceController() {
        this.seanceDAO   = new SeanceDAO();
        this.activiteDAO = new ActiviteDAO();
    }
    
    public Seance creerSeance(int activiteId, LocalDate date,
            LocalTime tempsDebut, LocalTime tempsFin,
            Salle salle) throws ControllerException {
			// ── 1. Validation ────────────────────────────────────────────────────
			validerActivite(activiteId);
			validerDate(date);
			validerHeures(tempsDebut, tempsFin);
		
		try {
			// ── 2. Contrôle chevauchement (excludeId=0 → aucune séance exclue) ──
			if (seanceDAO.salleOccupee(salle, date, tempsDebut, tempsFin, 0))
				throw new ControllerException(
					"La " + salle.getLibelle()
					+ " est déjà occupée le " + date
					+ " de " + tempsDebut + " à " + tempsFin + ".");
			
			// ── 3. Construction (capacite déduite dans setSalle) ─────────────────
			Seance seance = new Seance(activiteId, date,
			                     tempsDebut, tempsFin, salle);
			
			// ── 4. Persistance ───────────────────────────────────────────────────
			boolean ok = seanceDAO.ajouter(seance);
			if (!ok) throw new ControllerException(
				"Échec de la création de la séance.");
				return seance;
		
		} catch (DAOException e) {
			throw new ControllerException(
			"Erreur base de données : " + e.getMessage(), e);
		}
	}
    
    public List<Seance> obtenirSeancesParActivite(int activiteId)
            throws ControllerException {
        try {
            return seanceDAO.trouverParActivite(activiteId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Impossible de charger les séances : " + e.getMessage(), e);
        }
    }

    public Seance obtenirSeanceParId(int id) throws ControllerException {
        try {
            Seance s = seanceDAO.trouverParId(id);
            if (s == null)
                throw new ControllerException(
                    "Séance introuvable (id=" + id + ").");
            return s;
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur recherche séance : " + e.getMessage(), e);
        }
    }
    
    public Seance modifierSeance(int id, LocalDate date,
            LocalTime tempsDebut, LocalTime tempsFin,
            Salle salle) throws ControllerException {
			Seance seance = obtenirSeanceParId(id);
			validerDate(date);
			validerHeures(tempsDebut, tempsFin);
		
		try {
			if (seanceDAO.salleOccupee(salle, date, tempsDebut, tempsFin, id))
			throw new ControllerException(
			"La " + salle.getLibelle()
			+ " est déjà occupée le " + date
			+ " de " + tempsDebut + " à " + tempsFin + ".");
			
			seance.setDate(date);
			seance.setTempsDebut(tempsDebut);
			seance.setTempsFin(tempsFin);
			seance.setSalle(salle);
			
			boolean ok = seanceDAO.modifier(seance);
			if (!ok) throw new ControllerException("Échec de la modification.");
			return seance;
		} catch (DAOException e) {
			throw new ControllerException(
			"Erreur base de données : " + e.getMessage(), e);
		}
	}
    
    public void supprimerSeance(int id) throws ControllerException {
        try {
            if (seanceDAO.trouverParId(id) == null)
                throw new ControllerException(
                    "Séance introuvable (id=" + id + ").");
            boolean ok = seanceDAO.supprimer(id);
            if (!ok) throw new ControllerException(
                "Échec de la suppression.");
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur base de données : " + e.getMessage(), e);
        }
    }

    public int compterSeancesParActivite(int activiteId)
            throws ControllerException {
        try {
            return seanceDAO.compterParActivite(activiteId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur comptage : " + e.getMessage(), e);
        }
    }
    
    private void validerActivite(int activiteId)
            throws ControllerException {
        try {
            if (activiteDAO.trouverParId(activiteId) == null)
                throw new ControllerException(
                    "Activité introuvable (id=" + activiteId + ").");
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur vérif. activité : " + e.getMessage(), e);
        }
    }

    private void validerDate(LocalDate date)
            throws ControllerException {
        if (date == null)
            throw new ControllerException("La date est obligatoire.");
    }

    private void validerHeures(LocalTime debut, LocalTime fin)
            throws ControllerException {
        if (debut == null)
            throw new ControllerException("L'heure de début est obligatoire.");
        if (fin == null)
            throw new ControllerException("L'heure de fin est obligatoire.");
        if (!fin.isAfter(debut))
            throw new ControllerException(
                "L'heure de fin doit être après l'heure de début.");
    }
}
