package view;

import controller.*;
import model.Activite;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Panel statistiques — inséré dans AdminDashboardView.
 */
public class StatisticsView extends JPanel {

    private final JFrame parent;
    private final ActiviteController actCtrl = new ActiviteController();
    private final MembreController mbCtrl = new MembreController();
    private final InscriptionController insCtrl = new InscriptionController();

    // ── Palette thème sombre / vert néon ─────────────────────────────────
    private static final Color COULEUR_FOND = new Color(8, 8, 10);
    private static final Color COULEUR_FOND_CARTE = new Color(18, 18, 20);
    private static final Color COULEUR_ACCENT = new Color(175, 255, 0);
    private static final Color COULEUR_TEXTE = Color.WHITE;
    private static final Color COULEUR_SOUS_TEXTE = new Color(190, 190, 190);

    private static final Color COULEUR_TABLE_HEADER = new Color(24, 24, 27);
    private static final Color COULEUR_TABLE_LIGNE = new Color(20, 20, 22);
    private static final Color COULEUR_TABLE_LIGNE_ALT = new Color(28, 28, 31);
    private static final Color COULEUR_TABLE_SELECTION = new Color(40, 70, 10);

    private static final Color C_BLEU = new Color(41, 128, 185);
    private static final Color C_VERT = new Color(120, 255, 120);
    private static final Color C_ORANGE = new Color(255, 180, 70);
    private static final Color C_VIOLET = new Color(155, 89, 182);
    private static final Color C_ROUGE = new Color(255, 90, 90);

    public StatisticsView(JFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        charger();
    }

    private void charger() {
        removeAll();

        try {
            int nbMembres = mbCtrl.compterMembres();
            int nbActivites = actCtrl.compterActivites();

            List<Object[]> populaires = actCtrl.getActivitesPopulaires(5);
            List<Object[]> actifs = insCtrl.getMembresActifs(5);

            JPanel haut = construireEntete(nbMembres, nbActivites);
            add(haut, BorderLayout.NORTH);

            JPanel centre = new JPanel(new GridLayout(1, 2, 16, 0));
            centre.setOpaque(false);

            centre.add(construireTableauSection(
                    new String[]{"Activité", "Inscriptions"},
                    populaires.stream()
                            .map(r -> new Object[]{r[1], r[2]})
                            .toArray(Object[][]::new)
            ));

            centre.add(construireTableauSection(
                    new String[]{"Membre", "Login", "Inscriptions"},
                    actifs.stream()
                            .map(r -> new Object[]{r[2] + " " + r[3], r[1], r[4]})
                            .toArray(Object[][]::new)
            ));

            add(centre, BorderLayout.CENTER);

        } catch (ControllerException e) {
            JPanel erreur = new JPanel(new GridBagLayout());
            erreur.setOpaque(false);

            JLabel lbl = new JLabel("⚠ Erreur : " + e.getMessage());
            lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
            lbl.setForeground(C_ROUGE);

            erreur.add(lbl);
            add(erreur, BorderLayout.CENTER);
        }

        revalidate();
        repaint();
    }

    private JPanel construireEntete(int nbMembres, int nbActivites) {
        JPanel bloc = new JPanel(new BorderLayout(0, 14));
        bloc.setOpaque(false);
        bloc.setBorder(new EmptyBorder(0, 0, 4, 0));

        JPanel cartes = new JPanel(new GridLayout(1, 3, 12, 0));
        cartes.setOpaque(false);

        cartes.add(kpi("👥 Membres", String.valueOf(nbMembres), C_BLEU));
        cartes.add(kpi("🏃 Activités", String.valueOf(nbActivites), C_VERT));
        cartes.add(kpi("🏆 Top activité", obtenirTopActivite(), C_VIOLET));

        bloc.add(cartes, BorderLayout.CENTER);
        return bloc;
    }

    private String obtenirTopActivite() {
        try {
            List<Object[]> populaires = actCtrl.getActivitesPopulaires(1);
            return populaires.isEmpty() ? "—" : String.valueOf(populaires.get(0)[1]);
        } catch (ControllerException e) {
            return "—";
        }
    }

    private JPanel kpi(String titre, String valeur, Color couleur) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(COULEUR_FOND_CARTE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);

                g2.setColor(new Color(couleur.getRed(), couleur.getGreen(), couleur.getBlue(), 180));
                g2.fillRoundRect(0, 0, getWidth(), 5, 24, 24);

                g2.setColor(new Color(255, 255, 255, 18));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);

                g2.dispose();
            }
        };

        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel lblTitre = new JLabel(titre);
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTitre.setForeground(COULEUR_SOUS_TEXTE);
        lblTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblValeur = new JLabel(valeur);
        lblValeur.setFont(new Font("SansSerif", Font.BOLD, valeur.length() > 10 ? 16 : 28));
        lblValeur.setForeground(couleur);
        lblValeur.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(Box.createVerticalStrut(6));
        card.add(lblTitre);
        card.add(Box.createVerticalStrut(8));
        card.add(lblValeur);

        return card;
    }

    private JPanel construireTableauSection(String[] colonnes, Object[][] donnees) {
        JPanel section = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(COULEUR_FOND_CARTE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);

                g2.setColor(new Color(175, 255, 0, 40));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);

                g2.dispose();
            }
        };

        section.setOpaque(false);
        section.setBorder(new EmptyBorder(14, 14, 14, 14));

        DefaultTableModel modele = new DefaultTableModel(donnees, colonnes) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable table = new JTable(modele);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(35, 35, 38));
        table.setBackground(COULEUR_TABLE_LIGNE);
        table.setForeground(COULEUR_TEXTE);
        table.setSelectionBackground(COULEUR_TABLE_SELECTION);
        table.setSelectionForeground(Color.WHITE);
        table.setBorder(null);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 36));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setOpaque(true);
                setBackground(COULEUR_TABLE_HEADER);
                setForeground(COULEUR_TEXTE);
                setFont(new Font("SansSerif", Font.BOLD, 11));
                setHorizontalAlignment(CENTER);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(45, 45, 48)),
                        new EmptyBorder(8, 8, 8, 8)
                ));
                return this;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {

                super.getTableCellRendererComponent(t, v, sel, foc, row, col);

                if (sel) {
                    setBackground(COULEUR_TABLE_SELECTION);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(row % 2 == 0 ? COULEUR_TABLE_LIGNE : COULEUR_TABLE_LIGNE_ALT);
                    setForeground(COULEUR_TEXTE);
                }

                setFont(new Font("SansSerif", Font.PLAIN, 13));
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

                if (col == t.getColumnCount() - 1) {
                    setFont(getFont().deriveFont(Font.BOLD));
                    if (v instanceof Number) {
                        int n = ((Number) v).intValue();
                        setForeground(n > 0 ? C_BLEU : C_ORANGE);
                    } else {
                        setForeground(C_BLEU);
                    }
                }

                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new CompoundBorder(
                new LineBorder(new Color(70, 70, 72), 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        scroll.getViewport().setBackground(COULEUR_FOND_CARTE);
        scroll.setBackground(COULEUR_FOND_CARTE);
        scroll.setOpaque(false);

        if (donnees.length == 0) {
            JLabel vide = new JLabel("Aucune donnée disponible.", SwingConstants.CENTER);
            vide.setForeground(COULEUR_SOUS_TEXTE);
            vide.setFont(new Font("SansSerif", Font.ITALIC, 12));
            section.add(vide, BorderLayout.CENTER);
        } else {
            section.add(scroll, BorderLayout.CENTER);
        }

        return section;
    }
}