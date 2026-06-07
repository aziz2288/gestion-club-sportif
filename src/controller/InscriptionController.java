package controller;

import DAO.ActiviteDAO;
import DAO.DAOException;
import DAO.InscriptionDAO;
import model.Activite;
import model.Inscription;
import model.Membre;
import model.StatutInscription;
import util.SessionManager;

import java.util.List;

public class InscriptionController {
    private final InscriptionDAO inscriptionDAO;
    private final ActiviteDAO    activiteDAO;

    public InscriptionController() {
        this.inscriptionDAO = new InscriptionDAO();
        this.activiteDAO    = new ActiviteDAO();
    }
    
    public Inscription sInscrire(int activiteId, int dureeMois)
            throws ControllerException {
        // ── 1. Session active ────────────────────────────────────────────────
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance().getMembreCourant().getId();

        // ── 2. Valider la durée ──────────────────────────────────────────────
        if (dureeMois < Inscription.DUREE_MIN || dureeMois > Inscription.DUREE_MAX)
            throw new ControllerException(
                "La durée doit être entre " + Inscription.DUREE_MIN
                + " et " + Inscription.DUREE_MAX + " mois.");

        try {
            // ── 3. Activité existe et est active ─────────────────────────────────
            Activite activite = activiteDAO.trouverParId(activiteId);
            if (activite == null)
                throw new ControllerException(
                    "Activité introuvable (id=" + activiteId + ").");
            if (!activite.isActif())
                throw new ControllerException(
                    "L'activité '" + activite.getNom() + "' n'est plus disponible.");

            // ── 4. Pas déjà inscrit ──────────────────────────────────────────────
            if (inscriptionDAO.estDejaInscrit(membreId, activiteId))
                throw new ControllerException(
                    "Vous êtes déjà inscrit(e) à '" + activite.getNom()
                    + "'. Utilisez le renouvellement si votre inscription a expiré.");

            // ── 5. Créer l'inscription avec la durée choisie ─────────────────────
            Inscription ins = inscriptionDAO.inscrire(membreId, activiteId, dureeMois);

            System.out.println("[INSCRIPTION] Membre " + membreId
                + " → " + activite.getNom()
                + " | durée : " + dureeMois + " mois"
                + " | expiration : " + ins.getDateExpiration());
            
            NotificationController nc = new NotificationController();
            Membre m = new DAO.MembreDAO().trouverParId(membreId);
            nc.notifierNouvelleInscription(
                m != null ? m.getNomComplet() : "?",
                activite.getNom(), ins.getId());

            return ins;

        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur base de données : " + e.getMessage(), e);
        }
    }

    /**
     * Surcharge sans durée → utilise la durée par défaut (1 mois).
     * Maintient la compatibilité avec l'ancien code.
     */
    public Inscription sInscrire(int activiteId) throws ControllerException {
        return sInscrire(activiteId, Inscription.DUREE_DEFAUT);
        
    }
    
    public void renouvelerInscription(int inscriptionId, int dureeMois)
            throws ControllerException {
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance().getMembreCourant().getId();

        // ── Valider la durée ─────────────────────────────────────────────────
        if (dureeMois < Inscription.DUREE_MIN || dureeMois > Inscription.DUREE_MAX)
            throw new ControllerException(
                "La durée doit être entre " + Inscription.DUREE_MIN
                + " et " + Inscription.DUREE_MAX + " mois.");

        try {
            // ── Vérifier que l'inscription appartient au membre ──────────────────
            Inscription ins = inscriptionDAO.trouverParId(inscriptionId);
            if (ins == null)
                throw new ControllerException(
                    "Inscription introuvable (id=" + inscriptionId + ").");
            if (ins.getMembreId() != membreId)
                throw new ControllerException(
                    "Vous ne pouvez renouveler que vos propres inscriptions.");

            // ── Info pour le log ─────────────────────────────────────────────────
            String typeRenouvellement = ins.estValide()
                ? "prolongation depuis " + ins.getDateExpiration()
                : "remise à zéro (expirée)";

            // ── Renouveler ───────────────────────────────────────────────────────
            boolean ok = inscriptionDAO.renouveler(inscriptionId, dureeMois);
            if (!ok)
                throw new ControllerException("Échec du renouvellement.");

            System.out.println("[RENOUVELLEMENT] Inscription " + inscriptionId
                + " | " + typeRenouvellement
                + " | + " + dureeMois + " mois");
            
            NotificationController nc = new NotificationController();
            Activite a = activiteDAO.trouverParId(ins.getActiviteId());
            Membre  m  = new DAO.MembreDAO().trouverParId(membreId);
            nc.notifierRenouvellement(
                m != null ? m.getNomComplet() : "?",
                a != null ? a.getNom() : "?", inscriptionId);

        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur base de données : " + e.getMessage(), e);
        }
    }
    
    public boolean estValide(int inscriptionId) throws ControllerException {
        try {
            Inscription ins = inscriptionDAO.trouverParId(inscriptionId);
            if (ins == null) return false;
            return ins.estValide();
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur vérification validité : " + e.getMessage(), e);
        }
    }

    /**
     * Vérifie si l'inscription du membre connecté à une activité est valide.
     * Version orientée activité (plus pratique pour les vues).
     *
     * @param activiteId  id de l'activité
     * @return true si inscription existante et non expirée
     */
    public boolean estInscriptionValide(int activiteId)
            throws ControllerException {
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance().getMembreCourant().getId();
        try {
            List<Inscription> liste =
                inscriptionDAO.trouverParMembre(membreId);
            return liste.stream()
                .filter(i -> i.getActiviteId() == activiteId)
                .anyMatch(Inscription::estValide);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur vérification : " + e.getMessage(), e);
        }
    }
    
    public Inscription getMonInscription(int activiteId)
            throws ControllerException {
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance().getMembreCourant().getId();
        try {
            return inscriptionDAO.trouverParMembre(membreId).stream()
                .filter(i -> i.getActiviteId() == activiteId)
                .findFirst()
                .orElse(null);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur recherche inscription : " + e.getMessage(), e);
        }
    }
    
    public void annulerInscription(int inscriptionId)
            throws ControllerException {
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance().getMembreCourant().getId();
        try {
            Inscription ins = getInscriptionOuErreur(inscriptionId);
            if (ins.getMembreId() != membreId)
                throw new ControllerException(
                    "Vous ne pouvez pas annuler l'inscription d'un autre membre.");
            if (!inscriptionDAO.supprimer(inscriptionId))
                throw new ControllerException("Échec de l'annulation.");
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur base de données : " + e.getMessage(), e);
        }
    }

    public void validerInscription(int inscriptionId)
            throws ControllerException {
        AuthController.exigerAdmin();
        try {
            Inscription ins = getInscriptionOuErreur(inscriptionId);
            if (ins.getStatut() != StatutInscription.EN_ATTENTE)
                throw new ControllerException(
                    "Seules les inscriptions EN_ATTENTE peuvent être validées.");
            // Vérifier que l'inscription n'est pas expirée avant de valider
            if (!ins.estValide())
                throw new ControllerException(
                    "Cette inscription est expirée (le "
                    + ins.getDateExpiration() + "). Le membre doit la renouveler.");
            if (!inscriptionDAO.changerStatut(inscriptionId, StatutInscription.ACCEPTEE))
                throw new ControllerException("Échec de la validation.");
            
            NotificationController nc = new NotificationController();
            Activite a = activiteDAO.trouverParId(ins.getActiviteId());
            nc.notifierInscriptionAcceptee(ins.getMembreId(),
                a != null ? a.getNom() : "?", inscriptionId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur base de données : " + e.getMessage(), e);
        }
    }

    public void refuserInscription(int inscriptionId)
            throws ControllerException {
        AuthController.exigerAdmin();
        try {
            Inscription ins = getInscriptionOuErreur(inscriptionId);
            if (ins.getStatut() == StatutInscription.REFUSEE)
                throw new ControllerException(
                    "Cette inscription est déjà refusée.");
            if (!inscriptionDAO.changerStatut(inscriptionId, StatutInscription.REFUSEE))
                throw new ControllerException("Échec du refus.");
            
            NotificationController nc = new NotificationController();
            Activite a = activiteDAO.trouverParId(ins.getActiviteId());
            nc.notifierInscriptionRefusee(ins.getMembreId(),
                a != null ? a.getNom() : "?", inscriptionId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur base de données : " + e.getMessage(), e);
        }
    }

    public void supprimerInscription(int inscriptionId)
            throws ControllerException {
        AuthController.exigerAdmin();
        try {
            getInscriptionOuErreur(inscriptionId);
            if (!inscriptionDAO.supprimer(inscriptionId))
                throw new ControllerException("Échec de la suppression.");
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur base de données : " + e.getMessage(), e);
        }
    }
    
    public List<Inscription> getMesInscriptions() throws ControllerException {
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance().getMembreCourant().getId();
        try {
            return inscriptionDAO.trouverParMembre(membreId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur chargement inscriptions : " + e.getMessage(), e);
        }
    }

    public StatutInscription getMonStatut(int activiteId)
            throws ControllerException {
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance().getMembreCourant().getId();
        try {
            return inscriptionDAO.getStatutInscription(membreId, activiteId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur vérification statut : " + e.getMessage(), e);
        }
    }

    public List<Inscription> getToutesLesInscriptions()
            throws ControllerException {
        AuthController.exigerAdmin();
        try {
            return inscriptionDAO.trouverToutes();
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur chargement inscriptions : " + e.getMessage(), e);
        }
    }

    public List<Inscription> getInscriptionsParActivite(int activiteId)
            throws ControllerException {
        AuthController.exigerAdmin();
        try {
            return inscriptionDAO.trouverParActivite(activiteId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur chargement : " + e.getMessage(), e);
        }
    }

    public List<Inscription> getInscriptionsParStatut(
            int activiteId, StatutInscription statut)
            throws ControllerException {
        AuthController.exigerAdmin();
        try {
            return inscriptionDAO.trouverParActiviteEtStatut(activiteId, statut);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur filtre : " + e.getMessage(), e);
        }
    }

    public List<Object[]> getMembresActifs(int limite)
            throws ControllerException {
        AuthController.exigerAdmin();
        if (limite <= 0) limite = 5;
        try {
            return inscriptionDAO.getMembresActifs(limite);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur membres actifs : " + e.getMessage(), e);
        }
    }

    public int[] getResumeParStatut(int activiteId)
            throws ControllerException {
        try {
            return new int[]{
                inscriptionDAO.compterParStatut(
                    activiteId, StatutInscription.EN_ATTENTE),
                inscriptionDAO.compterParStatut(
                    activiteId, StatutInscription.ACCEPTEE),
                inscriptionDAO.compterParStatut(
                    activiteId, StatutInscription.REFUSEE)
            };
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur résumé statuts : " + e.getMessage(), e);
        }
    }
    
    private Inscription getInscriptionOuErreur(int id)
            throws DAOException, ControllerException {
        Inscription ins = inscriptionDAO.trouverParId(id);
        if (ins == null)
            throw new ControllerException(
                "Inscription introuvable (id=" + id + ").");
        return ins;
    }
}
