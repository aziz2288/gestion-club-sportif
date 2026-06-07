package view;

import controller.ControllerException;
import controller.SeanceController;
import model.Activite;
import model.Seance;
import model.Seance.Salle;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class SeanceFormView extends JDialog {

    private final SeanceController ctrl = new SeanceController();
    private final Activite activite;
    private final Seance seance;
    private final boolean modeEdition;

    private JTextField fDate;
    private JTextField fDebut;
    private JTextField fFin;
    private JComboBox<String> cbSalle;
    private JTextField fCapacite;
    private JLabel labelErreur;

    private static final Color COULEUR_FOND = new Color(8, 8, 10);
    private static final Color COULEUR_FOND_CARTE = new Color(18, 18, 20);
    private static final Color COULEUR_ACCENT = new Color(175, 255, 0);
    private static final Color COULEUR_ACCENT_SURVOL = new Color(145, 230, 0);
    private static final Color COULEUR_TEXTE = Color.WHITE;
    private static final Color COULEUR_SOUS_TEXTE = new Color(190, 190, 190);
    private static final Color COULEUR_ERREUR = new Color(255, 90, 90);

    private static final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_HEURE = DateTimeFormatter.ofPattern("HH:mm");

    public SeanceFormView(JDialog parent, Activite activite, Seance seance) {
        super(parent, seance == null ? "Ajouter une séance" : "Modifier la séance", true);

        this.activite = activite;
        this.seance = seance;
        this.modeEdition = seance != null;

        initialiserFenetre();
        initialiserUI();

        if (modeEdition) {
            preremplir();
        }
    }

    private void initialiserFenetre() {
        setSize(640, 720);
        setMinimumSize(new Dimension(620, 700));
        setResizable(true);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
    }

    private void initialiserUI() {
        JPanel fond = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(5, 5, 7),
                        0, getHeight(), new Color(18, 18, 20)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(175, 255, 0, 35));
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(getWidth() - 180, 30, getWidth() - 40, 0);
                g2.drawLine(20, getHeight() - 80, 180, getHeight() - 10);

                g2.dispose();
            }
        };
        fond.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel carte = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(COULEUR_FOND_CARTE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);

                g2.setColor(new Color(175, 255, 0, 45));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 28, 28);

                g2.dispose();
            }
        };

        carte.setOpaque(false);
        carte.setBorder(new EmptyBorder(24, 24, 24, 24));

        carte.add(construireHeader(), BorderLayout.NORTH);
        carte.add(construireFormulaireScroll(), BorderLayout.CENTER);
        carte.add(construireBoutons(), BorderLayout.SOUTH);

        fond.add(carte, BorderLayout.CENTER);
        setContentPane(fond);
    }

    private JScrollPane construireFormulaireScroll() {
        JPanel form = construireFormulaire();

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.setPreferredSize(new Dimension(0, 500));

        return scroll;
    }

    private JPanel construireHeader() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel titre = new JLabel(modeEdition ? "Modifier la séance" : "Nouvelle séance");
        titre.setFont(new Font("SansSerif", Font.BOLD, 26));
        titre.setForeground(COULEUR_TEXTE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sousTitre = new JLabel("Activité : " + activite.getNom());
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sousTitre.setForeground(COULEUR_SOUS_TEXTE);
        sousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(titre);
        p.add(Box.createVerticalStrut(6));
        p.add(sousTitre);

        return p;
    }

    private JPanel construireFormulaire() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(0, 0, 28, 0));

        fDate = champ("jj/MM/aaaa");
        fDebut = champ("09:30");
        fFin = champ("11:00");

        cbSalle = new JComboBox<>(Salle.libelles());
        styliserCombo(cbSalle);
        cbSalle.setPrototypeDisplayValue("Salle très longue");
        cbSalle.setMaximumRowCount(Math.min(Salle.values().length, 8));
        cbSalle.addActionListener(e -> mettreAJourCapacite());

        fCapacite = new JTextField();
        fCapacite.setEditable(false);
        fCapacite.setFocusable(false);
        styliserChampLectureSeule(fCapacite);

        labelErreur = new JLabel(" ");
        labelErreur.setForeground(COULEUR_ERREUR);
        labelErreur.setFont(new Font("SansSerif", Font.PLAIN, 12));
        labelErreur.setVisible(false);
        labelErreur.setAlignmentX(Component.LEFT_ALIGNMENT);

        ajouterBloc(form, "Date *", fDate);
        ajouterBloc(form, "Heure début *", fDebut);
        ajouterBloc(form, "Heure fin *", fFin);
        ajouterBloc(form, "Salle *", cbSalle);
        ajouterBloc(form, "Capacité", fCapacite);

        form.add(Box.createVerticalStrut(10));
        form.add(labelErreur);
        form.add(Box.createVerticalStrut(34));

        mettreAJourCapacite();

        return form;
    }

    private JPanel construireBoutons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(18, 0, 0, 0));

        JButton annuler = boutonSecondaire("Annuler");
        annuler.addActionListener(e -> dispose());

        JButton valider = boutonPrincipal(modeEdition ? "Enregistrer" : "Ajouter la séance");
        valider.addActionListener(e -> onValider());

        p.add(annuler);
        p.add(valider);

        return p;
    }

    private void preremplir() {
        fDate.setText(seance.getDate().format(FMT_DATE));
        fDebut.setText(seance.getTempsDebut().format(FMT_HEURE));
        fFin.setText(seance.getTempsFin().format(FMT_HEURE));

        for (int i = 0; i < cbSalle.getItemCount(); i++) {
            if (cbSalle.getItemAt(i).equals(seance.getSalle().getLibelle())) {
                cbSalle.setSelectedIndex(i);
                break;
            }
        }

        mettreAJourCapacite();
    }

    private void mettreAJourCapacite() {
        String salleLib = (String) cbSalle.getSelectedItem();

        if (salleLib == null) {
            fCapacite.setText("");
            return;
        }

        try {
            Salle salle = Salle.depuisLibelle(salleLib);
            fCapacite.setText(salle.getCapacite() + " personnes");
        } catch (IllegalArgumentException e) {
            fCapacite.setText("");
        }
    }

    private void onValider() {
        labelErreur.setVisible(false);

        String dateTxt = fDate.getText().trim();
        String debutTxt = fDebut.getText().trim();
        String finTxt = fFin.getText().trim();
        String salleLib = (String) cbSalle.getSelectedItem();

        if (dateTxt.isEmpty() || debutTxt.isEmpty() || finTxt.isEmpty()) {
            afficherErreur("Tous les champs sont obligatoires.");
            return;
        }

        LocalDate date;
        LocalTime debut;
        LocalTime fin;

        try {
            date = LocalDate.parse(dateTxt, FMT_DATE);
        } catch (DateTimeParseException e) {
            afficherErreur("Date invalide. Format : jj/MM/aaaa.");
            return;
        }

        try {
            debut = LocalTime.parse(debutTxt, FMT_HEURE);
            fin = LocalTime.parse(finTxt, FMT_HEURE);
        } catch (DateTimeParseException e) {
            afficherErreur("Heure invalide. Format : HH:mm.");
            return;
        }

        Salle salle;
        try {
            salle = Salle.depuisLibelle(salleLib);
        } catch (IllegalArgumentException e) {
            afficherErreur("Salle invalide.");
            return;
        }

        try {
            if (!modeEdition) {
                ctrl.creerSeance(activite.getId(), date, debut, fin, salle);

                JOptionPane.showMessageDialog(
                        this,
                        "Séance ajoutée avec succès.",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                ctrl.modifierSeance(seance.getId(), date, debut, fin, salle);

                JOptionPane.showMessageDialog(
                        this,
                        "Séance modifiée avec succès.",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

            dispose();
        } catch (ControllerException e) {
            afficherErreur(e.getMessage());
        }
    }

    private void afficherErreur(String msg) {
        labelErreur.setText("⚠ " + msg);
        labelErreur.setVisible(true);
    }

    private void ajouterBloc(JPanel parent, String titre, Component comp) {
        JLabel lbl = new JLabel(titre);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(COULEUR_TEXTE);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (comp instanceof JComponent) {
            ((JComponent) comp).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        parent.add(lbl);
        parent.add(Box.createVerticalStrut(6));
        parent.add(comp);
        parent.add(Box.createVerticalStrut(16));
    }

    private JTextField champ(String placeholder) {
        JTextField champ = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(150, 150, 150));
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 12, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };

        styliserChamp(champ);
        return champ;
    }

    private void styliserChamp(JTextField champ) {
        champ.setFont(new Font("SansSerif", Font.PLAIN, 13));
        champ.setPreferredSize(new Dimension(460, 44));
        champ.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        champ.setForeground(Color.WHITE);
        champ.setCaretColor(COULEUR_ACCENT);
        champ.setBackground(new Color(30, 30, 32));
        champ.setBorder(new CompoundBorder(
                new LineBorder(new Color(70, 70, 72), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));

        champ.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                champ.setBorder(new CompoundBorder(
                        new LineBorder(COULEUR_ACCENT, 2, true),
                        new EmptyBorder(7, 11, 7, 11)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                champ.setBorder(new CompoundBorder(
                        new LineBorder(new Color(70, 70, 72), 1, true),
                        new EmptyBorder(8, 12, 8, 12)
                ));
            }
        });
    }

    private void styliserChampLectureSeule(JTextField champ) {
        champ.setFont(new Font("SansSerif", Font.PLAIN, 13));
        champ.setPreferredSize(new Dimension(460, 44));
        champ.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        champ.setForeground(COULEUR_TEXTE);
        champ.setBackground(new Color(30, 30, 32));
        champ.setCaretColor(COULEUR_ACCENT);
        champ.setBorder(new CompoundBorder(
                new LineBorder(new Color(70, 70, 72), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
    }

    private void styliserCombo(JComboBox<String> combo) {
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setEditable(false);
        combo.setOpaque(true);
        combo.setBackground(new Color(30, 30, 32));
        combo.setForeground(COULEUR_TEXTE);
        combo.setFocusable(false);

        combo.setPreferredSize(new Dimension(460, 44));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        combo.setMaximumRowCount(8);
        combo.setLightWeightPopupEnabled(false);

        combo.setBorder(new CompoundBorder(
                new LineBorder(new Color(70, 70, 72), 1, true),
                new EmptyBorder(2, 10, 2, 10)
        ));

        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton("▾");
                button.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                button.setForeground(COULEUR_TEXTE);
                button.setBackground(new Color(30, 30, 32));
                button.setOpaque(false);
                button.setContentAreaFilled(false);
                button.setFocusPainted(false);
                button.setBorderPainted(false);
                return button;
            }
        });

        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                label.setFont(new Font("SansSerif", Font.PLAIN, 13));
                label.setOpaque(true);
                label.setBorder(new EmptyBorder(6, 10, 6, 10));
                label.setText(value == null ? "" : value.toString());

                if (index == -1) {
                    label.setBackground(new Color(30, 30, 32));
                    label.setForeground(COULEUR_TEXTE);
                } else if (isSelected) {
                    label.setBackground(COULEUR_ACCENT);
                    label.setForeground(Color.BLACK);
                } else {
                    label.setBackground(new Color(30, 30, 32));
                    label.setForeground(COULEUR_TEXTE);
                }

                return label;
            }
        });
    }

    private JButton boutonPrincipal(String texte) {
        JButton b = new JButton(texte);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBackground(COULEUR_ACCENT);
        b.setForeground(Color.BLACK);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 20, 10, 20));

        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(COULEUR_ACCENT_SURVOL);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(COULEUR_ACCENT);
            }
        });

        return b;
    }

    private JButton boutonSecondaire(String texte) {
        JButton b = new JButton(texte);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBackground(new Color(35, 35, 38));
        b.setForeground(new Color(210, 210, 210));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new CompoundBorder(
                new LineBorder(new Color(70, 70, 72), 1, true),
                new EmptyBorder(10, 18, 10, 18)
        ));
        return b;
    }
}