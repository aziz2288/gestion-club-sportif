package view;

import controller.*;
import util.SessionManager;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class AdminDashboardView extends JFrame {

    // ── Palette thème sombre / vert néon ─────────────────────────────────
    private static final Color COULEUR_FOND = new Color(8, 8, 10);
    private static final Color COULEUR_FOND_SIDEBAR = new Color(14, 14, 16);
    private static final Color COULEUR_FOND_CARTE = new Color(18, 18, 20);
    private static final Color COULEUR_CARTE_FORM = new Color(22, 22, 24);

    private static final Color COULEUR_ACCENT = new Color(175, 255, 0);
    private static final Color COULEUR_ACCENT_SURVOL = new Color(145, 230, 0);

    private static final Color COULEUR_TEXTE = Color.WHITE;
    private static final Color COULEUR_SOUS_TEXTE = new Color(185, 185, 185);

    private static final Color COULEUR_MENU_HOVER = new Color(28, 28, 32);
    private static final Color COULEUR_MENU_ACTIF = new Color(40, 70, 10);

    private ClocheButton clocheAdmin;
    private final NotificationController notifCtrl = new NotificationController();

    private JPanel contenu;
    private JLabel labelPage;
    private JButton boutonActif;

    public AdminDashboardView() {

        setTitle("OmaAz FitConnect Club — Administration");
        setSize(1300, 760);
        setMinimumSize(new Dimension(1200, 720));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

        add(construireSidebar(), BorderLayout.WEST);
        add(construireZonePrincipale(), BorderLayout.CENTER);

        ouvrirVue("Membres");
    }

    private JPanel construireSidebar() {

        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(10, 10, 12),
                        0, getHeight(), new Color(20, 20, 22)
                );

                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(175, 255, 0, 30));
                g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());

                g2.dispose();
            }
        };

        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(new EmptyBorder(24, 18, 18, 18));

        // ── Logo / Header ───────────────────────────────────────────────
        JPanel blocLogo = new JPanel();
        blocLogo.setOpaque(false);
        blocLogo.setLayout(new BoxLayout(blocLogo, BoxLayout.Y_AXIS));
        blocLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titre = new JLabel("OmaAz FITCONNECT");
        titre.setFont(new Font("SansSerif", Font.BOLD, 20));
        titre.setForeground(COULEUR_TEXTE);

        JLabel sousTitre = new JLabel("ADMINISTRATION");
        sousTitre.setFont(new Font("SansSerif", Font.BOLD, 11));
        sousTitre.setForeground(COULEUR_ACCENT);

        JLabel slogan = new JLabel("BOUGEZ • CONNECTEZ • PROGRESSEZ");
        slogan.setFont(new Font("SansSerif", Font.PLAIN, 10));
        slogan.setForeground(COULEUR_SOUS_TEXTE);

        blocLogo.add(titre);
        blocLogo.add(Box.createVerticalStrut(2));
        blocLogo.add(sousTitre);
        blocLogo.add(Box.createVerticalStrut(6));
        blocLogo.add(slogan);

        sidebar.add(blocLogo);
        sidebar.add(Box.createVerticalStrut(24));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 35));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(18));

        // ── Navigation ──────────────────────────────────────────────────
        String[][] menus = {
                {"👥", "Membres"},
                {"🏃", "Activités"},
                {"📋", "Inscriptions"},
                {"📊", "Statistiques"}
        };

        for (String[] item : menus) {
            sidebar.add(creerBoutonMenu(item[0], item[1]));
            sidebar.add(Box.createVerticalStrut(8));
        }

        sidebar.add(Box.createVerticalGlue());

        // ── Utilisateur ────────────────────────────────────────────────
        JPanel blocUser = new JPanel();
        blocUser.setOpaque(false);
        blocUser.setLayout(new BoxLayout(blocUser, BoxLayout.Y_AXIS));
        blocUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSection = new JLabel("SESSION ACTIVE");
        lblSection.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblSection.setForeground(COULEUR_ACCENT);

        String nomAdmin = SessionManager.getInstance()
                .getMembreCourant()
                .getNomComplet();

        JLabel lblUser = new JLabel("👤 " + nomAdmin);
        lblUser.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblUser.setForeground(COULEUR_SOUS_TEXTE);

        blocUser.add(lblSection);
        blocUser.add(Box.createVerticalStrut(6));
        blocUser.add(lblUser);

        sidebar.add(blocUser);
        sidebar.add(Box.createVerticalStrut(14));

        sidebar.add(creerBoutonDeconnexion());

        return sidebar;
    }

    private JPanel construireZonePrincipale() {

        JPanel zone = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(5, 5, 7),
                        0, getHeight(), new Color(18, 18, 20)
                );

                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.dispose();
            }
        };

        // ── Top Bar ─────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setColor(COULEUR_FOND_CARTE);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(175, 255, 0, 35));
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);

                g2.dispose();
            }
        };

        topBar.setBorder(new EmptyBorder(24, 28, 24, 28));
        topBar.setPreferredSize(new Dimension(0, 110));
        topBar.setOpaque(false);

        JPanel gauche = new JPanel();
        gauche.setOpaque(false);
        gauche.setLayout(new BoxLayout(gauche, BoxLayout.Y_AXIS));

        labelPage = new JLabel("Membres");
        labelPage.setFont(new Font("SansSerif", Font.BOLD, 26));
        labelPage.setForeground(COULEUR_TEXTE);

        JLabel sousTitre = new JLabel(
                "Gestion centralisée de la plateforme sportive"
        );
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sousTitre.setForeground(COULEUR_SOUS_TEXTE);

        gauche.add(labelPage);
        gauche.add(Box.createVerticalStrut(6));
        gauche.add(sousTitre);

        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        droite.setOpaque(false);
        clocheAdmin = new ClocheButton(this, notifCtrl);

	    clocheAdmin.setText("🔔");
	    clocheAdmin.setFont(new Font("SansSerif", Font.PLAIN, 22));
	    clocheAdmin.setForeground(COULEUR_ACCENT);
	    clocheAdmin.setBackground(new Color(30, 30, 32));
	    clocheAdmin.setOpaque(true);
        clocheAdmin.setContentAreaFilled(true);
        clocheAdmin.setFocusPainted(false);
        clocheAdmin.setBorder(new CompoundBorder(
             new LineBorder(new Color(175, 255, 0, 120), 1, true),
             new EmptyBorder(8, 12, 8, 12)
	    ));
	    clocheAdmin.setPreferredSize(new Dimension(54, 54));
	    clocheAdmin.setMaximumSize(new Dimension(54, 54));
	
	    droite.add(clocheAdmin);

        topBar.add(gauche, BorderLayout.WEST);
        topBar.add(droite, BorderLayout.EAST);

        // ── Contenu ─────────────────────────────────────────────────────
        contenu = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setColor(COULEUR_FOND);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.dispose();
            }
        };

        contenu.setOpaque(false);
        contenu.setBorder(new EmptyBorder(24, 24, 24, 24));

        zone.add(topBar, BorderLayout.NORTH);
        zone.add(contenu, BorderLayout.CENTER);

        return zone;
    }

    /**
     * Remplace le contenu central par la vue correspondant au nom de section.
     */
    private void ouvrirVue(String section) {

        labelPage.setText(section);

        contenu.removeAll();

        JPanel vue;

        switch (section) {

            case "Membres":
                vue = new MemberListView(this);
                break;

            case "Activités":
                vue = new ActivityListView(this);
                break;

            case "Inscriptions":
                vue = new EnrollmentListView(this);
                break;

            case "Statistiques":
                vue = new StatisticsView(this);
                break;

            default:
                vue = new JPanel();
        }

        vue.setOpaque(false);

        contenu.add(vue, BorderLayout.CENTER);

        contenu.revalidate();
        contenu.repaint();
    }

    private JButton creerBoutonMenu(String icone, String texte) {

        JButton btn = new JButton(icone + "   " + texte);

        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setForeground(COULEUR_TEXTE);

        btn.setBackground(COULEUR_FOND_SIDEBAR);

        btn.setBorderPainted(false);
        btn.setFocusPainted(false);

        btn.setHorizontalAlignment(SwingConstants.LEFT);

        btn.setBorder(new CompoundBorder(
                new LineBorder(new Color(255, 255, 255, 0), 1, true),
                new EmptyBorder(14, 18, 14, 18)
        ));

        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (btn != boutonActif) {
                    btn.setBackground(COULEUR_MENU_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                if (btn != boutonActif) {
                    btn.setBackground(COULEUR_FOND_SIDEBAR);
                }
            }
        });

        btn.addActionListener(e -> {

            if (boutonActif != null) {

                boutonActif.setBackground(COULEUR_FOND_SIDEBAR);

                boutonActif.setBorder(new CompoundBorder(
                        new LineBorder(new Color(255, 255, 255, 0), 1, true),
                        new EmptyBorder(14, 18, 14, 18)
                ));

                boutonActif.setFont(
                        boutonActif.getFont().deriveFont(Font.PLAIN)
                );
            }

            btn.setBackground(COULEUR_MENU_ACTIF);

            btn.setBorder(new CompoundBorder(
                    new LineBorder(new Color(175, 255, 0, 140), 1, true),
                    new EmptyBorder(14, 18, 14, 18)
            ));

            btn.setFont(btn.getFont().deriveFont(Font.BOLD));

            boutonActif = btn;

            ouvrirVue(texte);
        });

        // bouton actif par défaut
        if (texte.equals("Membres")) {

            btn.setBackground(COULEUR_MENU_ACTIF);

            btn.setBorder(new CompoundBorder(
                    new LineBorder(new Color(175, 255, 0, 140), 1, true),
                    new EmptyBorder(14, 18, 14, 18)
            ));

            btn.setFont(btn.getFont().deriveFont(Font.BOLD));

            boutonActif = btn;
        }

        return btn;
    }

    private JButton creerBoutonDeconnexion() {

        JButton btn = new JButton("⎋  Déconnexion");

        btn.setFont(new Font("SansSerif", Font.BOLD, 12));

        btn.setForeground(new Color(255, 120, 120));

        btn.setBackground(new Color(28, 18, 18));

        btn.setFocusPainted(false);
        btn.setBorderPainted(false);

        btn.setHorizontalAlignment(SwingConstants.LEFT);

        btn.setBorder(new CompoundBorder(
                new LineBorder(new Color(255, 120, 120, 70), 1, true),
                new EmptyBorder(12, 18, 12, 18)
        ));

        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(45, 22, 22));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(28, 18, 18));
            }
        });

        btn.addActionListener(e -> {

            int rep = JOptionPane.showConfirmDialog(
                    this,
                    "Voulez-vous vous déconnecter ?",
                    "Déconnexion",
                    JOptionPane.YES_NO_OPTION
            );

            if (rep == JOptionPane.YES_OPTION) {

                new AuthController().seDeconnecter();

                new LoginView().setVisible(true);

                dispose();
            }
        });

        return btn;
    }
}