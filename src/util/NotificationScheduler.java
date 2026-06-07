package util;

import DAO.*;
import controller.NotificationController;
import model.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class NotificationScheduler {
    private static final int  INTERVALLE_MINUTES = 5;
    private static final int  JOURS_ALERTE_EXPIR = 7;

    private static NotificationScheduler instance;
    private final  ScheduledExecutorService executor;
    private final  NotificationController   notifCtrl;

    private NotificationScheduler() {
        this.executor  = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "NotificationScheduler");
            t.setDaemon(true); // arrêt automatique si JVM s'arrête
            return t;
        });
        this.notifCtrl = new NotificationController();
    }

    public static synchronized NotificationScheduler getInstance() {
        if (instance == null) instance = new NotificationScheduler();
        return instance;
    }
    
    public void demarrer() {
        executor.scheduleAtFixedRate(
            this::executerToutes,
            0,                      // délai initial (0 = immédiat)
            INTERVALLE_MINUTES,
            TimeUnit.MINUTES);
        System.out.println(
            "[SCHEDULER] Démarré — vérification toutes les "
            + INTERVALLE_MINUTES + " min.");
    }

    /** Arrête proprement le scheduler (appelé dans shutdownHook de Main). */
    public void shutdown() {
        executor.shutdownNow();
        System.out.println("[SCHEDULER] Arrêté.");
    }
    
    private void executerToutes() {
        try {
            System.out.println("[SCHEDULER] Vérification : "
                + java.time.LocalDateTime.now());
            verifierRappelsSeances();
            verifierExpirationsProches();
            verifierInscriptionsExpirees();
            verifierSeancesCompletes();
        } catch (Exception e) {
            // Ne jamais laisser une exception arrêter le scheduler
            System.err.println(
                "[SCHEDULER] Erreur cycle : " + e.getMessage());
        }
    }
    
    /**
     * Pour chaque séance dont la date = demain :
     * notifier chaque membre participant (participation enregistrée
     * ET inscription ACCEPTEE ET non expirée).
     */
    private void verifierRappelsSeances() {
        try {
            LocalDate demain = LocalDate.now().plusDays(1);
            SeanceDAO      seanceDAO      = new SeanceDAO();
            ParticipationDAO partDAO      = new ParticipationDAO();
            InscriptionDAO inscDAO        = new InscriptionDAO();
            ActiviteDAO    activiteDAO    = new ActiviteDAO();
            MembreDAO      membreDAO      = new MembreDAO();

            List<Seance> seances = seanceDAO.trouverToutes();

            for (Seance seance : seances) {
                if (!demain.equals(seance.getDate())) continue;

                Activite activite = activiteDAO.trouverParId(
                    seance.getActiviteId());
                if (activite == null) continue;

                // Tous les participants de cette séance
                List<Participation> participants =
                    partDAO.trouverParSeance(seance.getId());

                for (Participation part : participants) {
                    // Vérifier inscription valide
                    StatutInscription statut = inscDAO.getStatutInscription(
                        part.getMembreId(), seance.getActiviteId());
                    if (statut != StatutInscription.ACCEPTEE) continue;

                    // Vérifier non expirée
                    List<Inscription> inscriptions =
                        inscDAO.trouverParMembre(part.getMembreId());
                    boolean valide = inscriptions.stream()
                        .filter(i -> i.getActiviteId() == seance.getActiviteId())
                        .anyMatch(Inscription::estValide);
                    if (!valide) continue;

                    notifCtrl.notifierRappelSeance(
                        part.getMembreId(),
                        activite.getNom(),
                        seance.getDate().toString(),
                        seance.getTempsDebut().toString(),
                        seance.getSalle().getLibelle(),
                        seance.getId());
                }
            }
        } catch (Exception e) {
            System.err.println(
                "[SCHEDULER] Rappels séances : " + e.getMessage());
        }
    }
    
    private void verifierExpirationsProches() {
        try {
            InscriptionDAO inscDAO   = new InscriptionDAO();
            ActiviteDAO    actDAO    = new ActiviteDAO();
            LocalDate      auj       = LocalDate.now();
            LocalDate      limite    = auj.plusDays(JOURS_ALERTE_EXPIR);

            List<Inscription> toutes = inscDAO.trouverToutes();

            for (Inscription ins : toutes) {
                if (ins.getDateExpiration() == null) continue;
                if (!ins.estValide())           continue; // déjà expirée
                if (ins.getDateExpiration().isAfter(limite)) continue;

                long joursRestants = ChronoUnit.DAYS.between(
                    auj, ins.getDateExpiration());

                Activite activite = actDAO.trouverParId(ins.getActiviteId());
                if (activite == null) continue;

                notifCtrl.notifierExpirationProche(
                    ins.getMembreId(),
                    activite.getNom(),
                    ins.getDateExpiration().toString(),
                    joursRestants,
                    ins.getId());
            }
        } catch (Exception e) {
            System.err.println(
                "[SCHEDULER] Expirations proches : " + e.getMessage());
        }
    }
    
    private void verifierInscriptionsExpirees() {
        try {
            InscriptionDAO inscDAO = new InscriptionDAO();
            ActiviteDAO    actDAO  = new ActiviteDAO();
            MembreDAO      memDAO  = new MembreDAO();

            List<Inscription> toutes = inscDAO.trouverToutes();

            for (Inscription ins : toutes) {
                if (ins.estValide()) continue; // pas encore expirée
                if (ins.getDateExpiration() == null) continue;

                Activite activite = actDAO.trouverParId(ins.getActiviteId());
                Membre   membre   = memDAO.trouverParId(ins.getMembreId());
                if (activite == null || membre == null) continue;

                notifCtrl.notifierInscriptionExpiree(
                    ins.getMembreId(),
                    membre.getNomComplet(),
                    activite.getNom(),
                    ins.getId());
            }
        } catch (Exception e) {
            System.err.println(
                "[SCHEDULER] Inscriptions expirées : " + e.getMessage());
        }
    }
    
    private void verifierSeancesCompletes() {
        try {
            SeanceDAO      seanceDAO = new SeanceDAO();
            ParticipationDAO partDAO = new ParticipationDAO();
            ActiviteDAO     actDAO  = new ActiviteDAO();
            LocalDate       auj     = LocalDate.now();

            List<Seance> seances = seanceDAO.trouverToutes();

            for (Seance seance : seances) {
                // Seulement les séances futures
                if (!seance.getDate().isAfter(auj)) continue;

                int places = partDAO.getPlacesRestantes(
                    seance.getId(), seance.getCapacite());
                if (places > 0) continue;

                Activite activite = actDAO.trouverParId(
                    seance.getActiviteId());
                if (activite == null) continue;

                notifCtrl.notifierSeanceComplete(
                    activite.getNom(),
                    seance.getDate().toString(),
                    seance.getSalle().getLibelle(),
                    seance.getId());
            }
        } catch (Exception e) {
            System.err.println(
                "[SCHEDULER] Séances complètes : " + e.getMessage());
        }
    }
}
