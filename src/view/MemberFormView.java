package view;

import controller.ControllerException;
import controller.MembreController;
import model.Membre;
import util.PasswordUtil;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class MemberFormView extends JDialog {
    private final MembreController ctrl = new MembreController();
    private final Membre membre;
    private final boolean modeEdition;

    private JTextField fLogin, fNom, fPrenom, fEmail, fTel, fAdresse;
    private JTextField fDateNaissance;
    private JTextField fPoids, fTaille;
    private JPasswordField fMotDePasse;
    private JCheckBox cbAdmin;
    private JLabel labelErreur;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public MemberFormView(JFrame parent, Membre membre) {
        super(parent, membre == null ? "Ajouter un membre" : "Modifier le membre", true);
        this.membre = membre;
        this.modeEdition = membre != null;

        setSize(620, 690);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout());

        initialiserUI();
        if (modeEdition) preremplir();
    }

    private void initialiserUI() {
        JPanel fond = ViewStyle.fondPanel();
        JPanel carte = ViewStyle.cartePanel();

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel titre = new JLabel(modeEdition ? "Modifier le membre" : "Nouveau membre");
        titre.setFont(new Font("SansSerif", Font.BOLD, 26));
        titre.setForeground(ViewStyle.TEXTE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sousTitre = new JLabel(modeEdition
                ? "Mettez a jour les informations du compte"
                : "Creez un compte membre ou administrateur");
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sousTitre.setForeground(ViewStyle.SOUS_TEXTE);
        sousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(titre);
        header.add(Box.createVerticalStrut(6));
        header.add(sousTitre);

        carte.add(header, BorderLayout.NORTH);
        carte.add(construireFormulaire(), BorderLayout.CENTER);
        carte.add(construireBoutons(), BorderLayout.SOUTH);
        fond.add(carte, BorderLayout.CENTER);
        add(fond, BorderLayout.CENTER);
    }

    private JScrollPane construireFormulaire() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 5, 6, 5);
        g.weightx = 1;

        fLogin = champ();
        fNom = champ();
        fPrenom = champ();
        fEmail = champ();
        fTel = champ();
        fAdresse = champ();
        fDateNaissance = champ();
        fPoids = champ();
        fTaille = champ();
        fMotDePasse = new JPasswordField();
        ViewStyle.styliserChamp(fMotDePasse);

        cbAdmin = new JCheckBox("Compte administrateur");
        cbAdmin.setOpaque(false);
        cbAdmin.setForeground(ViewStyle.SOUS_TEXTE);
        cbAdmin.setFont(new Font("SansSerif", Font.PLAIN, 12));

        Object[][] lignes = {
                {"Login *", fLogin, 0, 0, 1},
                {"Mot de passe *", fMotDePasse, 1, 0, 1},
                {"Nom *", fNom, 0, 1, 1},
                {"Prenom *", fPrenom, 1, 1, 1},
                {"Email *", fEmail, 0, 2, 2},
                {"Telephone", fTel, 0, 3, 1},
                {"Date naissance", fDateNaissance, 1, 3, 1},
                {"Adresse", fAdresse, 0, 4, 2},
                {"Poids (kg)", fPoids, 0, 5, 1},
                {"Taille (cm)", fTaille, 1, 5, 1},
        };

        for (Object[] ligne : lignes) {
            String libelle = (String) ligne[0];
            JComponent champ = (JComponent) ligne[1];
            int cx = (Integer) ligne[2];
            int cy = (Integer) ligne[3];
            int cw = (Integer) ligne[4];

            g.gridx = cx * 2;
            g.gridy = cy * 2;
            g.gridwidth = cw * 2;
            form.add(ViewStyle.label(libelle), g);

            g.gridy = cy * 2 + 1;
            form.add(champ, g);
        }

        g.gridx = 0;
        g.gridy = 13;
        g.gridwidth = 4;
        g.insets = new Insets(10, 5, 8, 5);
        form.add(cbAdmin, g);

        labelErreur = new JLabel(" ");
        labelErreur.setForeground(ViewStyle.ERREUR);
        labelErreur.setFont(new Font("SansSerif", Font.PLAIN, 12));
        labelErreur.setVisible(false);
        g.gridy = 15;
        g.insets = new Insets(2, 5, 4, 5);
        form.add(labelErreur, g);

        fDateNaissance.setToolTipText("Format : jj/MM/aaaa");

        if (modeEdition) {
            fLogin.setEditable(false);
            fLogin.setBackground(new Color(45, 45, 48));
            fLogin.setForeground(ViewStyle.SOUS_TEXTE);
            fMotDePasse.setToolTipText("Laisser vide pour ne pas changer le mot de passe");
        }

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(ViewStyle.FOND_CARTE);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel construireBoutons() {
        JPanel barre = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        barre.setOpaque(false);
        barre.setBorder(new EmptyBorder(14, 0, 0, 0));

        JButton btnAnnuler = ViewStyle.boutonSecondaire("Annuler");
        btnAnnuler.addActionListener(e -> dispose());

        JButton btnValider = ViewStyle.boutonPrincipal(modeEdition ? "Enregistrer" : "Creer le compte");
        btnValider.addActionListener(e -> onValider());

        barre.add(btnAnnuler);
        barre.add(btnValider);
        return barre;
    }

    private void preremplir() {
        fLogin.setText(membre.getLogin());
        fNom.setText(membre.getNom());
        fPrenom.setText(membre.getPrenom());
        fEmail.setText(membre.getEmail());
        fTel.setText(membre.getTelephone() != null ? membre.getTelephone() : "");
        fAdresse.setText(membre.getAdresse() != null ? membre.getAdresse() : "");
        fDateNaissance.setText(membre.getDateNaissance() != null ? membre.getDateNaissance().format(FMT) : "");
        fPoids.setText(membre.getPoids() > 0 ? String.valueOf(membre.getPoids()) : "");
        fTaille.setText(membre.getTaille() > 0 ? String.valueOf(membre.getTaille()) : "");
        cbAdmin.setSelected(membre.isEstAdmin());
    }

    private void onValider() {
        try {
            String login = fLogin.getText().trim();
            String mdp = new String(fMotDePasse.getPassword()).trim();
            String nom = fNom.getText().trim();
            String prenom = fPrenom.getText().trim();
            String email = fEmail.getText().trim();
            String tel = fTel.getText().trim();
            String adresse = fAdresse.getText().trim();
            String dateTxt = fDateNaissance.getText().trim();

            if (login.isEmpty() || nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
                afficherErreur("Les champs marques * sont obligatoires.");
                return;
            }
            if (!modeEdition && mdp.isEmpty()) {
                afficherErreur("Le mot de passe est obligatoire a la creation.");
                return;
            }
            if (!mdp.isEmpty() && !PasswordUtil.estAssezSolide(mdp)) {
                afficherErreur("Mot de passe trop faible (6 car. min, 1 lettre + 1 chiffre).");
                return;
            }

            LocalDate dateNaissance = null;
            if (!dateTxt.isEmpty()) {
                try {
                    dateNaissance = LocalDate.parse(dateTxt, FMT);
                } catch (DateTimeParseException ex) {
                    afficherErreur("Date invalide. Format attendu : jj/MM/aaaa.");
                    return;
                }
            }

            double poids = 0;
            double taille = 0;
            try {
                if (!fPoids.getText().trim().isEmpty()) poids = Double.parseDouble(fPoids.getText().trim());
                if (!fTaille.getText().trim().isEmpty()) taille = Double.parseDouble(fTaille.getText().trim());
            } catch (NumberFormatException ex) {
                afficherErreur("Poids et taille doivent etre des nombres.");
                return;
            }

            if (!modeEdition) {
                ctrl.creerMembre(login, mdp, nom, prenom, dateNaissance,
                        adresse, tel, email, poids, taille, cbAdmin.isSelected());
                JOptionPane.showMessageDialog(this, "Membre cree avec succes.",
                        "Succes", JOptionPane.INFORMATION_MESSAGE);
            } else {
                ctrl.modifierMembre(membre.getId(), nom, prenom, dateNaissance,
                        adresse, tel, email, poids, taille, cbAdmin.isSelected());
                if (!mdp.isEmpty()) {
                    ctrl.changerMotDePasse(membre.getId(), null, mdp, mdp, true);
                }
                JOptionPane.showMessageDialog(this, "Membre modifie avec succes.",
                        "Succes", JOptionPane.INFORMATION_MESSAGE);
            }
            dispose();
        } catch (ControllerException e) {
            afficherErreur(e.getMessage());
        }
    }

    private void afficherErreur(String msg) {
        labelErreur.setText("! " + msg);
        labelErreur.setVisible(true);
        pack();
    }

    private JTextField champ() {
        return ViewStyle.champTexte();
    }
}
