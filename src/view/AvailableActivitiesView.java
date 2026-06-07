package view;

import controller.ActiviteController;
import controller.ControllerException;
import controller.InscriptionController;
import model.Activite;
import model.Inscription;
import model.Membre;
import model.StatutInscription;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AvailableActivitiesView extends JPanel {
    private final JFrame parent;
    private final Membre membre;
    private final ActiviteController actCtrl = new ActiviteController();
    private final InscriptionController insCtrl = new InscriptionController();

    private JTable table;
    private DefaultTableModel modele;
    private JTextField champRecherche;
    private List<Activite> activites;

    private static final String[] COLS = {"#", "Activite", "Description", "Mon statut", "Expiration"};

    public AvailableActivitiesView(JFrame parent, Membre membre) {
        this.parent = parent;
        this.membre = membre;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);
        add(construireBarre(), BorderLayout.NORTH);
        add(construireTable(), BorderLayout.CENTER);
        add(construireBoutons(), BorderLayout.SOUTH);
        chargerDonnees();
    }

    private JPanel construireBarre() {
        JPanel barre = new JPanel(new BorderLayout(12, 0));
        barre.setOpaque(false);
        barre.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel blocRecherche = new JPanel();
        blocRecherche.setOpaque(false);
        blocRecherche.setLayout(new BoxLayout(blocRecherche, BoxLayout.Y_AXIS));

        JLabel lblRecherche = new JLabel("Rechercher");
        lblRecherche.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblRecherche.setForeground(ViewStyle.ACCENT);
        lblRecherche.setAlignmentX(Component.LEFT_ALIGNMENT);

        champRecherche = ViewStyle.champTexte();
        champRecherche.setToolTipText("Rechercher une activite...");
        champRecherche.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrer(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrer(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrer(); }
        });

        blocRecherche.add(lblRecherche);
        blocRecherche.add(Box.createVerticalStrut(6));
        blocRecherche.add(champRecherche);

        barre.add(blocRecherche, BorderLayout.CENTER);
        return barre;
    }

    private JScrollPane construireTable() {
        modele = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(modele);
        ViewStyle.styliserTable(table);

        int[] w = {50, 170, 330, 120, 180};
        for (int i = 0; i < w.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) {
                    setBackground(ViewStyle.TABLE_SELECTION);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(row % 2 == 0 ? ViewStyle.TABLE_LIGNE : ViewStyle.TABLE_LIGNE_ALT);
                    setForeground(ViewStyle.TEXTE);
                    if (col == 3) {
                        String s = String.valueOf(v);
                        setFont(getFont().deriveFont(Font.BOLD));
                        switch (s) {
                            case "AcceptÃ©e":
                            case "Acceptee":
                                setForeground(ViewStyle.VERT);
                                break;
                            case "En attente":
                                setForeground(ViewStyle.ORANGE);
                                break;
                            case "RefusÃ©e":
                            case "Refusee":
                                setForeground(ViewStyle.ROUGE);
                                break;
                            default:
                                setForeground(ViewStyle.GRIS);
                        }
                    }
                    if (col == 4) {
                        String s = String.valueOf(v);
                        if (s.startsWith("âš  Expir") || s.startsWith("! Expir")) {
                            setFont(getFont().deriveFont(Font.BOLD));
                            setForeground(s.contains("Expire le") ? ViewStyle.ORANGE : ViewStyle.ROUGE);
                        } else if (s.startsWith("âœ”") || s.startsWith("OK")) {
                            setForeground(ViewStyle.VERT);
                        }
                    }
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(col == 0 || col == 3 || col == 4 ? CENTER : LEFT);
                return this;
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) voirSeances();
            }
        });

        return ViewStyle.scrollTable(table);
    }

    private JPanel construireBoutons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        p.setOpaque(false);
        JButton inscrire = ViewStyle.boutonPrincipal("+ S'inscrire");
        inscrire.addActionListener(e -> sInscrire());
        JButton seances = ViewStyle.bouton("Voir seances", new Color(30, 30, 34), new Color(46, 28, 58), ViewStyle.TEXTE);
        seances.addActionListener(e -> voirSeances());
        p.add(inscrire);
        p.add(seances);
        return p;
    }

    public void chargerDonnees() {
        try {
            activites = actCtrl.obtenirActivitesActives();
            remplirModele(activites);
        } catch (ControllerException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrer() {
        String t = champRecherche.getText().toLowerCase().trim();
        if (t.isEmpty() || activites == null) {
            remplirModele(activites);
            return;
        }
        remplirModele(activites.stream()
                .filter(a -> a.getNom().toLowerCase().contains(t)
                        || (a.getDescription() != null && a.getDescription().toLowerCase().contains(t)))
                .collect(java.util.stream.Collectors.toList()));
    }

    private void remplirModele(List<Activite> liste) {
        modele.setRowCount(0);
        if (liste == null) return;
        for (Activite a : liste) {
            StatutInscription statut = null;
            String expiration = "—";
            try {
                Inscription ins = insCtrl.getMonInscription(a.getId());
                if (ins != null) {
                    statut = ins.getStatut();
                    expiration = ins.getLibelleExpiration();
                }
            } catch (ControllerException ignored) {
            }

            modele.addRow(new Object[]{
                    a.getId(), a.getNom(),
                    a.getDescription() != null ? a.getDescription() : "—",
                    statut != null ? statut.getLibelle() : "Non inscrit",
                    expiration
            });
        }
    }

    private void sInscrire() {
        Activite a = getSelection();
        if (a == null) {
            info("Selectionnez une activite.");
            return;
        }

        int row = table.getSelectedRow();
        String statut = (String) modele.getValueAt(row, 3);
        if (!"Non inscrit".equals(statut)) {
            info("Vous etes deja inscrit(e) a cette activite.\n"
                    + "Statut : " + statut
                    + "\nUtilisez 'Mes inscriptions' pour renouveler.");
            return;
        }

        String[] options = new String[Inscription.DUREE_MAX];
        for (int i = 0; i < Inscription.DUREE_MAX; i++) {
            options[i] = (i + 1) + (i == 0 ? " mois (defaut)" : " mois");
        }

        JComboBox<String> combo = new JComboBox<>(options);
        ViewStyle.styliserCombo(combo);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.add(new JLabel("<html>S'inscrire a <b>" + a.getNom() + "</b><br>"
                + "Choisissez la duree de votre inscription :</html>"), BorderLayout.NORTH);
        panel.add(combo, BorderLayout.CENTER);
        panel.add(new JLabel("<html><small>Votre inscription sera en attente de validation.</small></html>"),
                BorderLayout.SOUTH);

        int rep = JOptionPane.showConfirmDialog(parent, panel, "Nouvelle inscription",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (rep != JOptionPane.OK_OPTION) return;

        int dureeMois = combo.getSelectedIndex() + 1;
        try {
            insCtrl.sInscrire(a.getId(), dureeMois);
            JOptionPane.showMessageDialog(parent,
                    "Inscription enregistree pour " + dureeMois + " mois !\n"
                            + "En attente de validation par l'administrateur.",
                    "Succes", JOptionPane.INFORMATION_MESSAGE);
            chargerDonnees();
        } catch (ControllerException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void voirSeances() {
        Activite a = getSelection();
        if (a == null) {
            info("Selectionnez une activite.");
            return;
        }
        try {
            StatutInscription statut = insCtrl.getMonStatut(a.getId());
            if (statut == null) {
                info("Inscrivez-vous d'abord a cette activite\npour acceder a ses seances.");
                return;
            }
            if (!insCtrl.estInscriptionValide(a.getId())) {
                info("Votre inscription a expire.\nRenouvelez-la depuis 'Mes inscriptions' pour acceder aux seances.");
                return;
            }
        } catch (ControllerException ignored) {
        }
        new SeancesMembreView(parent, a, membre).setVisible(true);
    }

    private Activite getSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || activites == null) return null;
        int id = (Integer) modele.getValueAt(row, 0);
        return activites.stream().filter(a -> a.getId() == id).findFirst().orElse(null);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}
