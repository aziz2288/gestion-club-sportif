package controller;

import DAO.DAOException;
import DAO.NotificationDAO;
import model.Notification;
import model.TypeNotification;
import util.SessionManager;

import java.util.List;

public class NotificationController {
    private final NotificationDAO dao;

    public NotificationController() {
        this.dao = new NotificationDAO();
    }
    
    public void notifierMembre(int membreId,
                               TypeNotification type,
                               String message,
                               int lienId) {
        try {
            if (lienId > 0 && dao.existeDeja(membreId, type, lienId)) return;
            dao.ajouter(new Notification(membreId, type, message, lienId > 0 ? lienId : null));
        } catch (DAOException e) {
            System.err.println("[NOTIF] Erreur envoi membre "
                + membreId + " : " + e.getMessage());
        }
    }

    /**
     * Envoie une notification à TOUS les administrateurs.
     * Ignore les admins déjà notifiés (anti-doublon par lienId).
     */
    public void notifierAdmins(TypeNotification type,
                               String message,
                               int lienId) {
        try {
            for (int adminId : dao.trouverAdmins()) {
                if (lienId > 0 && dao.existeDeja(adminId, type, lienId)) continue;
                dao.ajouter(new Notification(adminId, type, message, lienId > 0 ? lienId : null));
            }
        } catch (DAOException e) {
            System.err.println("[NOTIF] Erreur envoi admins : " + e.getMessage());
        }
    }

    /** Appelé par InscriptionController.validerInscription() */
    public void notifierInscriptionAcceptee(
            int membreId, String nomActivite, int inscriptionId) {
        notifierMembre(membreId,
            TypeNotification.INSCRIPTION_ACCEPTEE,
            "Votre inscription à '" + nomActivite
                + "' a été acceptée. Vous pouvez maintenant voir les séances.",
            inscriptionId);
    }

    /** Appelé par InscriptionController.refuserInscription() */
    public void notifierInscriptionRefusee(
            int membreId, String nomActivite, int inscriptionId) {
        notifierMembre(membreId,
            TypeNotification.INSCRIPTION_REFUSEE,
            "Votre inscription à '" + nomActivite
                + "' a été refusée. Contactez l'administrateur.",
            inscriptionId);
    }

    /** Appelé par InscriptionController.sInscrire() — notif admin */
    public void notifierNouvelleInscription(
            String nomMembre, String nomActivite, int inscriptionId) {
        notifierAdmins(
            TypeNotification.NOUVELLE_INSCRIPTION,
            "Nouvelle inscription en attente : "
                + nomMembre + " → " + nomActivite,
            inscriptionId);
    }

    /** Appelé quand le scheduler détecte une séance dans 24h */
    public void notifierRappelSeance(
            int membreId, String nomActivite,
            String dateSeance, String heureDebut,
            String salle, int seanceId) {
        notifierMembre(membreId,
            TypeNotification.SEANCE_RAPPEL_24H,
            "Rappel : séance '" + nomActivite
                + "' demain " + dateSeance
                + " à " + heureDebut
                + " (" + salle + ")",
            seanceId);
    }

    /** Appelé quand une séance est supprimée (SeanceController) */
    public void notifierSeanceAnnulee(
            int membreId, String nomActivite,
            String dateSeance, String heureDebut, int seanceId) {
        notifierMembre(membreId,
            TypeNotification.SEANCE_ANNULEE,
            "La séance '" + nomActivite
                + "' du " + dateSeance
                + " à " + heureDebut
                + " a été annulée.",
            seanceId);
    }

    /** Appelé par le scheduler quand inscription expire bientôt */
    public void notifierExpirationProche(
            int membreId, String nomActivite,
            String dateExpiration, long joursRestants,
            int inscriptionId) {
        notifierMembre(membreId,
            TypeNotification.INSCRIPTION_EXPIRE_BIENTOT,
            "Votre inscription à '" + nomActivite
                + "' expire dans " + joursRestants
                + " jour(s) (le " + dateExpiration + "). Pensez à renouveler.",
            inscriptionId);
    }

    /** Appelé par le scheduler quand inscription expirée */
    public void notifierInscriptionExpiree(
            int membreId, String nomMembre,
            String nomActivite, int inscriptionId) {
        notifierMembre(membreId,
            TypeNotification.INSCRIPTION_EXPIREE,
            "Votre inscription à '" + nomActivite
                + "' a expiré. Renouvelez-la depuis 'Mes inscriptions'.",
            inscriptionId);
        notifierAdmins(
            TypeNotification.INSCRIPTION_EXPIREE_ADMIN,
            "L'inscription de " + nomMembre
                + " à '" + nomActivite + "' a expiré.",
            inscriptionId);
    }

    /** Appelé par le scheduler quand une séance est complète */
    public void notifierSeanceComplete(
            String nomActivite, String dateSeance,
            String salle, int seanceId) {
        notifierAdmins(
            TypeNotification.SEANCE_COMPLETE,
            "La séance '" + nomActivite
                + "' du " + dateSeance
                + " (" + salle + ") est complète.",
            seanceId);
    }

    /** Appelé par InscriptionController.renouvelerInscription() */
    public void notifierRenouvellement(
            String nomMembre, String nomActivite, int inscriptionId) {
        notifierAdmins(
            TypeNotification.RENOUVELLEMENT_INSCRIPTION,
            nomMembre + " a renouvelé son inscription à '"
                + nomActivite + "' — en attente de validation.",
            inscriptionId);
    }
    
    /**
     * Retourne les 50 dernières notifications du membre connecté.
     */
    public List<Notification> getMesNotifications()
            throws ControllerException {
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance()
            .getMembreCourant().getId();
        try {
            return dao.trouverParMembre(membreId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur chargement notifications : " + e.getMessage(), e);
        }
    }

    /**
     * Retourne le nombre de notifications non lues du membre connecté.
     * Utilisé pour afficher le badge rouge sur la cloche.
     */
    public int compterNonLus() throws ControllerException {
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance()
            .getMembreCourant().getId();
        try {
            return dao.compterNonLus(membreId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur comptage non lus : " + e.getMessage(), e);
        }
    }

    /** Marque une notification comme lue. */
    public void marquerLu(int notifId) throws ControllerException {
        try {
            dao.marquerLu(notifId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur marquer lu : " + e.getMessage(), e);
        }
    }

    /** Marque toutes les notifications du membre connecté comme lues. */
    public void toutMarquerLu() throws ControllerException {
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance()
            .getMembreCourant().getId();
        try {
            dao.toutMarquerLu(membreId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur tout marquer lu : " + e.getMessage(), e);
        }
    }

    /** Supprime une notification. */
    public void supprimer(int notifId) throws ControllerException {
        try {
            dao.supprimer(notifId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur suppression : " + e.getMessage(), e);
        }
    }

    /** Supprime toutes les notifications lues du membre connecté. */
    public void supprimerLues() throws ControllerException {
        AuthController.exigerSession();
        int membreId = SessionManager.getInstance()
            .getMembreCourant().getId();
        try {
            dao.supprimerLues(membreId);
        } catch (DAOException e) {
            throw new ControllerException(
                "Erreur suppression lues : " + e.getMessage(), e);
        }
    }
}
