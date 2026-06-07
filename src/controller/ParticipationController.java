package controller;

import DAO.DAOException;
import DAO.InscriptionDAO;
import DAO.ParticipationDAO;
import DAO.SeanceDAO;
import model.Inscription;
import model.Participation;
import model.Seance;
import model.StatutInscription;
import util.SessionManager;

import java.util.List;


public class ParticipationController {
    private final ParticipationDAO participationDAO;
    private final InscriptionDAO   inscriptionDAO;
    private final SeanceDAO        seanceDAO;

    public ParticipationController() {
        this.participationDAO = new ParticipationDAO();
        this.inscriptionDAO   = new InscriptionDAO();
        this.seanceDAO        = new SeanceDAO();
    }


    public Participation participer(int seanceId)
            throws ControllerException {
        // ── 1. Session ───────────────────────────────────────────────────────
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance().getMembreCourant().getId();

        try {
            // ── 2. Séance existe ─────────────────────────────────────────────────
            Seance seance = seanceDAO.trouverParId(seanceId);
            if (seance == null)
                throw new ControllerException(
                    "Séance introuvable (id=" + seanceId + ").");

            // ── 3. Inscription ACCEPTEE à l'activité parente ─────────────────────
            StatutInscription statut = inscriptionDAO
                .getStatutInscription(membreId, seance.getActiviteId());

            if (statut == null)
                throw new ControllerException(
                    "Vous devez être inscrit(e) à l'activité "
                    + "pour participer à cette séance.");

            if (statut != StatutInscription.ACCEPTEE)
                throw new ControllerException(
                    "Votre inscription doit être acceptée avant de participer. "
                    + "Statut actuel : " + statut.getLibelle());

            // ── 3b. Vérifier que l'inscription n'est pas expirée ─────────────────
            Inscription inscription = inscriptionDAO
                .trouverParMembre(membreId).stream()
                .filter(i -> i.getActiviteId() == seance.getActiviteId())
                .findFirst().orElse(null);

            if (inscription != null && !inscription.estValide())
                throw new ControllerException(
                    "Votre inscription a expiré le "
                    + inscription.getDateExpiration()
                    + ".\nRendez-vous dans 'Mes inscriptions' pour la renouveler.");

            // ── 4. Pas déjà participant ───────────────────────────────────────────
            if (participationDAO.estDejaParticipant(membreId, seanceId))
                throw new ControllerException(
                    "Vous participez déjà à cette séance.");

            // ── 5. Places disponibles ────────────────────────────────────────────
            int places = participationDAO.getPlacesRestantes(
                seanceId, seance.getCapacite());
            if (places <= 0)
                throw new ControllerException(
                    "Cette séance est complète (0 place disponible).");

            // ── 6. Enregistrement ────────────────────────────────────────────────
            return participationDAO.ajouter(membreId, seanceId);

        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur base de données : " + e.getMessage(), e);
        }
    }

    // ── Méthodes inchangées ───────────────────────────────────────────────────

    public void annulerParticipation(int seanceId)
            throws ControllerException {
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance().getMembreCourant().getId();
        try {
            if (!participationDAO.estDejaParticipant(membreId, seanceId))
                throw new ControllerException(
                    "Vous ne participez pas à cette séance.");
            if (!participationDAO.supprimer(membreId, seanceId))
                throw new ControllerException("Échec de l'annulation.");
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur base de données : " + e.getMessage(), e);
        }
    }

    public int getPlacesRestantes(int seanceId)
            throws ControllerException {
        try {
            Seance seance = seanceDAO.trouverParId(seanceId);
            if (seance == null) return 0;
            return participationDAO.getPlacesRestantes(
                seanceId, seance.getCapacite());
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur calcul places : " + e.getMessage(), e);
        }
    }

    public boolean estParticipant(int seanceId)
            throws ControllerException {
        try {
            AuthController.exigerSession();
            int membreId = SessionManager.getInstance()
                .getMembreCourant().getId();
            return participationDAO.estDejaParticipant(membreId, seanceId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur vérification : " + e.getMessage(), e);
        }
    }

    public List<Participation> getMesParticipations()
            throws ControllerException {
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance().getMembreCourant().getId();
        try {
            return participationDAO.trouverParMembre(membreId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur chargement participations : " + e.getMessage(), e);
        }
    }

    public List<Participation> getParticipationsParSeance(int seanceId)
            throws ControllerException {
        AuthController.exigerAdmin();
        try {
            return participationDAO.trouverParSeance(seanceId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur chargement participants : " + e.getMessage(), e);
        }
    }
}
