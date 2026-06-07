package view;

import controller.ActiviteController;
import controller.ControllerException;
import model.Activite;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class ActivityFormView extends JDialog {
    private final ActiviteController ctrl = new ActiviteController();
    private final Activite activite;
    private final boolean modeEdition;

    private JTextField fNom;
    private JTextArea fDescription;
    private JCheckBox cbActif;
    private JLabel labelErreur;

    public ActivityFormView(JFrame parent, Activite activite) {
        super(parent, activite == null ? "Ajouter une activite" : "Modifier l'activite", true);
        this.activite = activite;
        this.modeEdition = activite != null;

        setSize(520, 430);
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

        JLabel titre = new JLabel(modeEdition ? "Modifier l'activite" : "Nouvelle activite");
        titre.setFont(new Font("SansSerif", Font.BOLD, 26));
        titre.setForeground(ViewStyle.TEXTE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sousTitre = new JLabel("Renseignez les informations visibles par les membres");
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

    private JPanel construireFormulaire() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        fNom = ViewStyle.champTexte();
        fDescription = new JTextArea(4, 20);
        ViewStyle.styliserTextArea(fDescription);

        JScrollPane descScroll = new JScrollPane(fDescription);
        descScroll.setBorder(new LineBorder(ViewStyle.BORDURE, 1, true));
        descScroll.getViewport().setBackground(ViewStyle.CHAMP);
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        cbActif = new JCheckBox("Activite active (visible par les membres)");
        cbActif.setOpaque(false);
        cbActif.setForeground(ViewStyle.SOUS_TEXTE);
        cbActif.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cbActif.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbActif.setSelected(true);

        ajouterBloc(form, "Nom *", fNom);
        ajouterBloc(form, "Description", descScroll);

        if (modeEdition) {
            form.add(cbActif);
            form.add(Box.createVerticalStrut(12));
        }

        labelErreur = new JLabel(" ");
        labelErreur.setForeground(ViewStyle.ERREUR);
        labelErreur.setFont(new Font("SansSerif", Font.PLAIN, 12));
        labelErreur.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelErreur.setVisible(false);
        form.add(labelErreur);

        return form;
    }

    private JPanel construireBoutons() {
        JPanel b = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        b.setOpaque(false);
        b.setBorder(new EmptyBorder(14, 0, 0, 0));

        JButton annuler = ViewStyle.boutonSecondaire("Annuler");
        annuler.addActionListener(e -> dispose());

        JButton valider = ViewStyle.boutonPrincipal(modeEdition ? "Enregistrer" : "Creer");
        valider.addActionListener(e -> onValider());

        b.add(annuler);
        b.add(valider);
        return b;
    }

    private void preremplir() {
        fNom.setText(activite.getNom());
        fDescription.setText(activite.getDescription() != null ? activite.getDescription() : "");
        cbActif.setSelected(activite.isActif());
    }

    private void onValider() {
        String nom = fNom.getText().trim();
        String desc = fDescription.getText().trim();
        if (nom.isEmpty()) {
            afficherErreur("Le nom est obligatoire.");
            return;
        }
        try {
            if (!modeEdition) {
                ctrl.creerActivite(nom, desc);
                JOptionPane.showMessageDialog(this, "Activite creee avec succes.", "Succes",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                ctrl.modifierActivite(activite.getId(), nom, desc, cbActif.isSelected());
                JOptionPane.showMessageDialog(this, "Activite modifiee.", "Succes",
                        JOptionPane.INFORMATION_MESSAGE);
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

    private void ajouterBloc(JPanel parent, String titre, Component comp) {
        JLabel label = ViewStyle.label(titre);
        if (comp instanceof JComponent) {
            ((JComponent) comp).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        parent.add(label);
        parent.add(Box.createVerticalStrut(6));
        parent.add(comp);
        parent.add(Box.createVerticalStrut(16));
    }
}
