package view;

import controller.ControllerException;
import controller.MembreController;
import model.Membre;
import util.PasswordUtil;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class ChangePasswordView extends JDialog {
    private JPasswordField champAncienMdp;
    private JPasswordField champNouveauMdp;
    private JPasswordField champConfirmation;
    private JLabel labelForce;
    private JProgressBar barreForce;
    private JLabel labelErreur;
    private JButton boutonValider;

    private final Membre membre;
    private final boolean premierAcces;
    private final MembreController membreController;

    public ChangePasswordView(Membre membre, boolean premierAcces) {
        super((Frame) null, "Changement de mot de passe", true);
        this.membre = membre;
        this.premierAcces = premierAcces;
        this.membreController = new MembreController();
        initialiserFenetre();
        initialiserComposants();
        configurerEvenements();
    }

    public ChangePasswordView(Membre membre) {
        this(membre, false);
    }

    private void initialiserFenetre() {
        setSize(520, premierAcces ? 600 : 560);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(premierAcces ? JDialog.DO_NOTHING_ON_CLOSE : JDialog.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
    }

    private void initialiserComposants() {
        JPanel fond = ViewStyle.fondPanel();
        JPanel carte = ViewStyle.cartePanel();

        JPanel panneau = new JPanel();
        panneau.setOpaque(false);
        panneau.setLayout(new BoxLayout(panneau, BoxLayout.Y_AXIS));

        JLabel titre = new JLabel(premierAcces ? "Bienvenue, " + membre.getPrenom() : "Changer le mot de passe");
        titre.setFont(new Font("SansSerif", Font.BOLD, 26));
        titre.setForeground(ViewStyle.TEXTE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sousTitre = new JLabel(premierAcces
                ? "Definissez un nouveau mot de passe pour continuer"
                : "Saisissez votre ancien mot de passe puis choisissez-en un nouveau");
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sousTitre.setForeground(ViewStyle.SOUS_TEXTE);
        sousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        panneau.add(titre);
        panneau.add(Box.createVerticalStrut(6));
        panneau.add(sousTitre);
        panneau.add(Box.createVerticalStrut(24));

        if (!premierAcces) {
            panneau.add(ViewStyle.label("Ancien mot de passe"));
            panneau.add(Box.createVerticalStrut(6));
            champAncienMdp = creerChampMdp();
            panneau.add(champAncienMdp);
            panneau.add(Box.createVerticalStrut(16));
        }

        panneau.add(ViewStyle.label("Nouveau mot de passe"));
        panneau.add(Box.createVerticalStrut(6));
        champNouveauMdp = creerChampMdp();
        panneau.add(champNouveauMdp);
        panneau.add(Box.createVerticalStrut(8));

        barreForce = new JProgressBar(0, 4);
        barreForce.setMaximumSize(new Dimension(Integer.MAX_VALUE, 7));
        barreForce.setAlignmentX(Component.LEFT_ALIGNMENT);
        barreForce.setBorderPainted(false);
        barreForce.setStringPainted(false);
        barreForce.setBackground(new Color(45, 45, 48));

        labelForce = new JLabel(" ");
        labelForce.setFont(new Font("SansSerif", Font.PLAIN, 11));
        labelForce.setForeground(ViewStyle.SOUS_TEXTE);
        labelForce.setAlignmentX(Component.LEFT_ALIGNMENT);

        panneau.add(barreForce);
        panneau.add(Box.createVerticalStrut(4));
        panneau.add(labelForce);
        panneau.add(Box.createVerticalStrut(16));

        panneau.add(ViewStyle.label("Confirmer le mot de passe"));
        panneau.add(Box.createVerticalStrut(6));
        champConfirmation = creerChampMdp();
        panneau.add(champConfirmation);
        panneau.add(Box.createVerticalStrut(12));

        labelErreur = new JLabel(" ");
        labelErreur.setFont(new Font("SansSerif", Font.PLAIN, 12));
        labelErreur.setForeground(ViewStyle.ERREUR);
        labelErreur.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelErreur.setVisible(false);
        panneau.add(labelErreur);
        panneau.add(Box.createVerticalStrut(18));

        JPanel panneauBoutons = new JPanel(new GridLayout(1, premierAcces ? 1 : 2, 10, 0));
        panneauBoutons.setOpaque(false);
        panneauBoutons.setAlignmentX(Component.LEFT_ALIGNMENT);
        panneauBoutons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        if (!premierAcces) {
            JButton boutonAnnuler = ViewStyle.boutonSecondaire("Annuler");
            boutonAnnuler.addActionListener(e -> dispose());
            panneauBoutons.add(boutonAnnuler);
        }

        boutonValider = ViewStyle.boutonPrincipal("Enregistrer");
        panneauBoutons.add(boutonValider);
        panneau.add(panneauBoutons);

        carte.add(panneau, BorderLayout.CENTER);
        fond.add(carte, BorderLayout.CENTER);
        add(fond, BorderLayout.CENTER);
    }

    private void configurerEvenements() {
        boutonValider.addActionListener(e -> validerChangement());
        champConfirmation.addActionListener(e -> validerChangement());

        champNouveauMdp.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { mettreAJourForce(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { mettreAJourForce(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { mettreAJourForce(); }
        });
    }

    private void validerChangement() {
        String ancienMdp = premierAcces ? null : new String(champAncienMdp.getPassword());
        String nouveauMdp = new String(champNouveauMdp.getPassword());
        String confirmation = new String(champConfirmation.getPassword());

        if (nouveauMdp.isEmpty()) {
            afficherErreur("Veuillez saisir un nouveau mot de passe.");
            champNouveauMdp.requestFocus();
            return;
        }
        if (nouveauMdp.length() < 6) {
            afficherErreur("Le mot de passe doit contenir au moins 6 caracteres.");
            champNouveauMdp.requestFocus();
            return;
        }
        if (!nouveauMdp.equals(confirmation)) {
            afficherErreur("Les deux mots de passe ne correspondent pas.");
            champConfirmation.setText("");
            champConfirmation.requestFocus();
            return;
        }
        if (!PasswordUtil.estAssezSolide(nouveauMdp)) {
            afficherErreur("Mot de passe trop simple (min. 6 car., 1 lettre + 1 chiffre).");
            return;
        }

        boutonValider.setEnabled(false);
        boutonValider.setText("Enregistrement...");

        try {
            membreController.changerMotDePasse(
                    membre.getId(), ancienMdp, nouveauMdp, confirmation, premierAcces);

            JOptionPane.showMessageDialog(this, "Mot de passe mis a jour avec succes.",
                    "Succes", JOptionPane.INFORMATION_MESSAGE);

            if (premierAcces) {
                if (membre.isEstAdmin()) {
                    new AdminDashboardView().setVisible(true);
                } else {
                    new MemberDashboardView(membre).setVisible(true);
                }
            }
            dispose();
        } catch (ControllerException e) {
            afficherErreur(e.getMessage());
            if (!premierAcces && champAncienMdp != null) {
                champAncienMdp.setText("");
                champAncienMdp.requestFocus();
            }
        } finally {
            boutonValider.setEnabled(true);
            boutonValider.setText("Enregistrer");
        }
    }

    private void mettreAJourForce() {
        String mdp = new String(champNouveauMdp.getPassword());
        int score = 0;

        if (mdp.length() >= 6) score++;
        if (mdp.length() >= 10) score++;
        if (mdp.matches(".*[A-Z].*") && mdp.matches(".*[a-z].*")) score++;
        if (mdp.matches(".*[^a-zA-Z0-9].*")) score++;

        barreForce.setValue(score);

        switch (score) {
            case 0:
            case 1:
                barreForce.setForeground(ViewStyle.ROUGE);
                labelForce.setText("Force : Faible");
                labelForce.setForeground(ViewStyle.ROUGE);
                break;
            case 2:
                barreForce.setForeground(ViewStyle.ORANGE);
                labelForce.setText("Force : Moyenne");
                labelForce.setForeground(ViewStyle.ORANGE);
                break;
            case 3:
                barreForce.setForeground(ViewStyle.VERT);
                labelForce.setText("Force : Bonne");
                labelForce.setForeground(ViewStyle.VERT);
                break;
            case 4:
                barreForce.setForeground(ViewStyle.ACCENT);
                labelForce.setText("Force : Excellente");
                labelForce.setForeground(ViewStyle.ACCENT);
                break;
        }
    }

    private void afficherErreur(String msg) {
        labelErreur.setText("! " + msg);
        labelErreur.setVisible(true);
        pack();
    }

    private JPasswordField creerChampMdp() {
        JPasswordField champ = new JPasswordField();
        ViewStyle.styliserChamp(champ);
        return champ;
    }
}
