package view;

import DAO.ActiviteDAO;
import DAO.DAOException;
import controller.ControllerException;
import controller.InscriptionController;
import model.Inscription;
import model.Membre;
import model.StatutInscription;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class MyEnrollmentsView extends JPanel {
    private final JFrame parent;
    private final Membre membre;
    private final InscriptionController insCtrl = new InscriptionController();

    private JTable table;
    private DefaultTableModel modele;
    private List<Inscription> inscriptions;

    private static final String[] COLS = {"#", "Activite", "Duree", "Date demande", "Expiration", "Statut"};

    public MyEnrollmentsView(JFrame parent, Membre membre) {
        this.parent = parent;
        this.membre = membre;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);
        add(construireResume(), BorderLayout.NORTH);
        add(construireTable(), BorderLayout.CENTER);
        add(construireBoutons(), BorderLayout.SOUTH);
        chargerDonnees();
    }

    private JPanel construireResume() {
        JPanel row = new JPanel(new GridLayout(1, 3, 10, 0));
        row.setOpaque(false);
        row.add(badge("En attente", "0", ViewStyle.ORANGE));
        row.add(badge("Acceptees", "0", ViewStyle.VERT));
        row.add(badge("Refusees", "0", ViewStyle.ROUGE));
        return row;
    }

    private JPanel badge(String titre, String valeur, Color couleur) {
        JPanel p = new JPanel(new BorderLayout(6, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ViewStyle.FOND_CARTE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(couleur);
                g2.fillRoundRect(0, 0, 4, getHeight(), 8, 8);
                g2.setColor(new Color(175, 255, 0, 35));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel lblTitre = new JLabel(titre);
        lblTitre.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTitre.setForeground(ViewStyle.SOUS_TEXTE);

        JLabel lblVal = new JLabel(valeur);
        lblVal.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblVal.setForeground(couleur);
        lblVal.setHorizontalAlignment(SwingConstants.RIGHT);

        p.add(lblTitre, BorderLayout.CENTER);
        p.add(lblVal, BorderLayout.EAST);
        return p;
    }

    private JScrollPane construireTable() {
        modele = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(modele);
        ViewStyle.styliserTable(table);

        int[] w = {50, 180, 80, 110, 190, 110};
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
                    if (col == 4) {
                        String s = String.valueOf(v);
                        setFont(getFont().deriveFont(Font.BOLD));
                        if (s.startsWith("âš  Expir") || s.startsWith("! Expir")) {
                            setForeground(s.contains("Expire le") ? ViewStyle.ORANGE : ViewStyle.ROUGE);
                        } else {
                            setForeground(ViewStyle.VERT);
                        }
                    }
                    if (col == 5) {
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
                        }
                    }
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(col == 0 || col == 2 || col == 5 ? CENTER : LEFT);
                return this;
            }
        });

        return ViewStyle.scrollTable(table);
    }

    private JPanel construireBoutons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        p.setOpaque(false);

        JButton renouveler = ViewStyle.bouton("Renouveler", new Color(30, 30, 34), new Color(40, 40, 46), ViewStyle.TEXTE);
        renouveler.addActionListener(e -> onRenouveler());
        JButton annuler = ViewStyle.boutonDanger("Annuler");
        annuler.addActionListener(e -> onAnnuler());

        p.add(renouveler);
        p.add(annuler);
        return p;
    }

    public void chargerDonnees() {
        try {
            inscriptions = insCtrl.getMesInscriptions();
            remplirModele(inscriptions);
            mettreAJourCompteurs();
        } catch (ControllerException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void remplirModele(List<Inscription> liste) {
        modele.setRowCount(0);
        if (liste == null) return;
        ActiviteDAO dao = new ActiviteDAO();
        for (Inscription ins : liste) {
            String nomActivite = "?";
            try {
                var a = dao.trouverParId(ins.getActiviteId());
                if (a != null) nomActivite = a.getNom();
            } catch (DAOException ignored) {
            }

            modele.addRow(new Object[]{
                    ins.getId(),
                    nomActivite,
                    ins.getDureeMois() + " mois",
                    ins.getDateDemande() != null ? ins.getDateDemande().toString() : "—",
                    ins.getLibelleExpiration(),
                    ins.getStatut().getLibelle()
            });
        }
    }

    private void mettreAJourCompteurs() {
        if (inscriptions == null) return;
        long att = inscriptions.stream().filter(i -> i.getStatut() == StatutInscription.EN_ATTENTE).count();
        long acc = inscriptions.stream().filter(i -> i.getStatut() == StatutInscription.ACCEPTEE).count();
        long ref = inscriptions.stream().filter(i -> i.getStatut() == StatutInscription.REFUSEE).count();
        JPanel resume = (JPanel) getComponent(0);
        mettreAJourBadge((JPanel) resume.getComponent(0), att);
        mettreAJourBadge((JPanel) resume.getComponent(1), acc);
        mettreAJourBadge((JPanel) resume.getComponent(2), ref);
    }

    private void mettreAJourBadge(JPanel badge, long count) {
        for (Component c : badge.getComponents()) {
            if (c instanceof JLabel && ((JLabel) c).getFont().isBold()) {
                ((JLabel) c).setText(String.valueOf(count));
                break;
            }
        }
    }

    private void onRenouveler() {

        Inscription ins = getSelection();

        if (ins == null) {
            info("Selectionnez une inscription a renouveler.");
            return;
        }

        // =========================
        // Combo duree
        // =========================
        String[] options = new String[Inscription.DUREE_MAX];

        for (int i = 0; i < Inscription.DUREE_MAX; i++) {
            options[i] = (i + 1) + (i == 0 ? " mois (defaut)" : " mois");
        }

        JComboBox<String> combo = new JComboBox<>(options);
        ViewStyle.styliserCombo(combo);
        combo.setPreferredSize(new Dimension(220, 38));

        // =========================
        // Etat inscription
        // =========================
        boolean valide = ins.estValide();

        String titreEtat = valide
                ? "Inscription active"
                : "Inscription expiree";

        String messageEtat = valide
                ? "Valide jusqu'au : " + ins.getDateExpiration()
                : "Expiree le : " + ins.getDateExpiration();

        String messageInfo = valide
                ? "La nouvelle duree sera ajoutee a la date actuelle d'expiration."
                : "Le renouvellement repartira a partir d'aujourd'hui.";

        Color accent = valide
                ? ViewStyle.VERT
                : ViewStyle.ORANGE;

        // =========================
        // Card etat
        // =========================
        JPanel cardEtat = new JPanel();
        cardEtat.setLayout(new BoxLayout(cardEtat, BoxLayout.Y_AXIS));
        cardEtat.setOpaque(true);
        cardEtat.setBackground(new Color(45, 45, 52));
        cardEtat.setBorder(new CompoundBorder(
                new LineBorder(accent, 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel lblTitre = new JLabel(titreEtat);
        lblTitre.setForeground(accent);
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 15));

        JLabel lblDate = new JLabel(messageEtat);
        lblDate.setForeground(Color.WHITE);
        lblDate.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JLabel lblInfo = new JLabel("<html><body style='width:260px'>" + messageInfo + "</body></html>");
        lblInfo.setForeground(ViewStyle.SOUS_TEXTE);
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));

        cardEtat.add(lblTitre);
        cardEtat.add(Box.createVerticalStrut(8));
        cardEtat.add(lblDate);
        cardEtat.add(Box.createVerticalStrut(10));
        cardEtat.add(lblInfo);

        // =========================
        // Zone choix duree
        // =========================
        JPanel zoneDuree = new JPanel(new BorderLayout(0, 8));
        zoneDuree.setOpaque(false);

        JLabel lblDuree = new JLabel("Duree du renouvellement");
        lblDuree.setForeground(ViewStyle.TEXTE);
        lblDuree.setFont(new Font("SansSerif", Font.BOLD, 13));

        zoneDuree.add(lblDuree, BorderLayout.NORTH);
        zoneDuree.add(combo, BorderLayout.CENTER);

        // =========================
        // Panel principal
        // =========================
        JPanel content = new JPanel();
        content.setLayout(new BorderLayout(0, 18));
        content.setBackground(ViewStyle.FOND_CARTE);
        content.setBorder(new EmptyBorder(18, 18, 18, 18));

        content.add(cardEtat, BorderLayout.NORTH);
        content.add(zoneDuree, BorderLayout.SOUTH);

        // =========================
        // Dialog
        // =========================
        int rep = JOptionPane.showConfirmDialog(
                parent,
                content,
                "Renouveler l'inscription",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (rep != JOptionPane.OK_OPTION) {
            return;
        }

        // =========================
        // Traitement
        // =========================
        int dureeMois = combo.getSelectedIndex() + 1;

        try {

            insCtrl.renouvelerInscription(ins.getId(), dureeMois);

            JOptionPane.showMessageDialog(
                    parent,
                    "Inscription renouvelee pour "
                            + dureeMois
                            + " mois.\n"
                            + "En attente de validation par l'administrateur.",
                    "Succes",
                    JOptionPane.INFORMATION_MESSAGE
            );

            chargerDonnees();

        } catch (ControllerException e) {

            JOptionPane.showMessageDialog(
                    parent,
                    e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void onAnnuler() {
        Inscription ins = getSelection();
        if (ins == null) {
            info("Selectionnez une inscription a annuler.");
            return;
        }
        if (ins.getStatut() == StatutInscription.REFUSEE) {
            info("Cette inscription est deja refusee.");
            return;
        }
        String nomActivite = (String) modele.getValueAt(table.getSelectedRow(), 1);
        int rep = JOptionPane.showConfirmDialog(parent,
                "Annuler votre inscription a '" + nomActivite + "' ?\nCette action est irreversible.",
                "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (rep != JOptionPane.YES_OPTION) return;
        try {
            insCtrl.annulerInscription(ins.getId());
            JOptionPane.showMessageDialog(parent, "Inscription annulee.", "Succes",
                    JOptionPane.INFORMATION_MESSAGE);
            chargerDonnees();
        } catch (ControllerException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Inscription getSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || inscriptions == null) return null;
        int id = (Integer) modele.getValueAt(row, 0);
        return inscriptions.stream().filter(i -> i.getId() == id).findFirst().orElse(null);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}
