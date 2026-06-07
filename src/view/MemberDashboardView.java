package view;

import controller.AuthController;
import controller.NotificationController;
import model.Membre;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MemberDashboardView extends JFrame {
    private static final Color COULEUR_FOND_SIDEBAR = new Color(14, 14, 16);
    private static final Color COULEUR_MENU_HOVER = new Color(28, 28, 32);
    private static final Color COULEUR_MENU_ACTIF = new Color(40, 70, 10);
    private static final Color COULEUR_ACCENT = new Color(175, 255, 0);

    private ClocheButton clocheMembre;
    private final NotificationController notifCtrl = new NotificationController();

    private final Membre membre;
    private JPanel contenu;
    private JLabel labelPage;
    private JButton boutonActif;

    public MemberDashboardView(Membre membre) {
        this.membre = membre;
        setTitle("OmaAz FitConnect Club - Espace Membre");
        setSize(1300, 760);
        setMinimumSize(new Dimension(1200, 720));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

        add(construireSidebar(), BorderLayout.WEST);
        add(construireZone(), BorderLayout.CENTER);
        ouvrirVue("Activites");
    }

    private JPanel construireSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(10, 10, 12), 0, getHeight(), new Color(20, 20, 22));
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

        JPanel blocLogo = new JPanel();
        blocLogo.setOpaque(false);
        blocLogo.setLayout(new BoxLayout(blocLogo, BoxLayout.Y_AXIS));
        blocLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titre = new JLabel("OmaAz FITCONNECT");
        titre.setFont(new Font("SansSerif", Font.BOLD, 20));
        titre.setForeground(ViewStyle.TEXTE);

        JLabel sousTitre = new JLabel("ESPACE MEMBRE");
        sousTitre.setFont(new Font("SansSerif", Font.BOLD, 11));
        sousTitre.setForeground(ViewStyle.ACCENT);

        JLabel slogan = new JLabel("BOUGEZ . CONNECTEZ . PROGRESSEZ");
        slogan.setFont(new Font("SansSerif", Font.PLAIN, 10));
        slogan.setForeground(ViewStyle.SOUS_TEXTE);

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

        String[][] menus = {
                {"🏃", "Activites"},
                {"📋", "Mes inscriptions"},
                {"👤", "Mon profil"}
        };
        for (String[] item : menus) {
            sidebar.add(creerBoutonMenu(item[0], item[1]));
            sidebar.add(Box.createVerticalStrut(8));
        }

        sidebar.add(Box.createVerticalGlue());

        JPanel blocUser = new JPanel();
        blocUser.setOpaque(false);
        blocUser.setLayout(new BoxLayout(blocUser, BoxLayout.Y_AXIS));
        blocUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSection = new JLabel("SESSION ACTIVE");
        lblSection.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblSection.setForeground(ViewStyle.ACCENT);

        JLabel lblUser = new JLabel("👤 " + membre.getNomComplet());
        lblUser.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblUser.setForeground(ViewStyle.SOUS_TEXTE);

        blocUser.add(lblSection);
        blocUser.add(Box.createVerticalStrut(6));
        blocUser.add(lblUser);

        sidebar.add(blocUser);
        sidebar.add(Box.createVerticalStrut(14));
        sidebar.add(creerBoutonDeconnexion());
        return sidebar;
    }

    private JPanel construireZone() {
        JPanel zone = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, new Color(5, 5, 7), 0, getHeight(), new Color(18, 18, 20));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };

        JPanel topBar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(ViewStyle.FOND_CARTE);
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

        labelPage = new JLabel("Activites disponibles");
        labelPage.setFont(new Font("SansSerif", Font.BOLD, 26));
        labelPage.setForeground(ViewStyle.TEXTE);

        JLabel sousTitre = new JLabel("Votre espace sportif personnel");
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sousTitre.setForeground(ViewStyle.SOUS_TEXTE);

        gauche.add(labelPage);
        gauche.add(Box.createVerticalStrut(6));
        gauche.add(sousTitre);

        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        droite.setOpaque(false);
        
        clocheMembre = new ClocheButton(this, notifCtrl);

        clocheMembre.setText("🔔");
        clocheMembre.setFont(new Font("SansSerif", Font.PLAIN, 22));
        clocheMembre.setForeground(COULEUR_ACCENT);
        clocheMembre.setBackground(new Color(30, 30, 32));
        clocheMembre.setOpaque(true);
        clocheMembre.setContentAreaFilled(true);
        clocheMembre.setFocusPainted(false);
        clocheMembre.setBorder(new CompoundBorder(
             new LineBorder(new Color(175, 255, 0, 120), 1, true),
             new EmptyBorder(8, 12, 8, 12)
	    ));
        clocheMembre.setPreferredSize(new Dimension(54, 54));
        clocheMembre.setMaximumSize(new Dimension(54, 54));
	
	    droite.add(clocheMembre);

        topBar.add(gauche, BorderLayout.WEST);
        topBar.add(droite, BorderLayout.EAST);

        contenu = new JPanel(new BorderLayout());
        contenu.setOpaque(false);
        contenu.setBorder(new EmptyBorder(24, 24, 24, 24));

        zone.add(topBar, BorderLayout.NORTH);
        zone.add(contenu, BorderLayout.CENTER);
        return zone;
    }

    private void ouvrirVue(String section) {
        contenu.removeAll();
        JPanel vue;
        String titre;
        switch (section) {
            case "Activites":
                vue = new AvailableActivitiesView(this, membre);
                titre = "Activites disponibles";
                break;
            case "Mes inscriptions":
                vue = new MyEnrollmentsView(this, membre);
                titre = "Mes inscriptions";
                break;
            case "Mon profil":
                vue = new ProfilMembreView(this, membre);
                titre = "Mon profil";
                break;
            default:
                vue = new JPanel();
                titre = section;
        }
        vue.setOpaque(false);
        labelPage.setText(titre);
        contenu.add(vue, BorderLayout.CENTER);
        contenu.revalidate();
        contenu.repaint();
    }

    private JButton creerBoutonMenu(String icone, String texte) {
        JButton btn = new JButton(icone + "   " + texte);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setForeground(ViewStyle.TEXTE);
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
            public void mouseEntered(MouseEvent e) {
                if (btn != boutonActif) btn.setBackground(COULEUR_MENU_HOVER);
            }

            public void mouseExited(MouseEvent e) {
                if (btn != boutonActif) btn.setBackground(COULEUR_FOND_SIDEBAR);
            }
        });
        btn.addActionListener(e -> {
            if (boutonActif != null) {
                boutonActif.setBackground(COULEUR_FOND_SIDEBAR);
                boutonActif.setBorder(new CompoundBorder(
                        new LineBorder(new Color(255, 255, 255, 0), 1, true),
                        new EmptyBorder(14, 18, 14, 18)
                ));
                boutonActif.setFont(boutonActif.getFont().deriveFont(Font.PLAIN));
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
        if (texte.equals("Activites")) {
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
        JButton btn = new JButton("⎋  Deconnexion");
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
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(45, 22, 22));
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(28, 18, 18));
            }
        });
        btn.addActionListener(e -> {
            int rep = JOptionPane.showConfirmDialog(this, "Voulez-vous vous deconnecter ?",
                    "Deconnexion", JOptionPane.YES_NO_OPTION);
            if (rep == JOptionPane.YES_OPTION) {
                new AuthController().seDeconnecter();
                new LoginView().setVisible(true);
                dispose();
            }
        });
        return btn;
    }
}
