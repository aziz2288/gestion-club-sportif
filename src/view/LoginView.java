package view;

import controller.AuthController;
import controller.ControllerException;
import model.Membre;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LoginView extends JFrame {

    // ── Composants principaux ────────────────────────────────────────────
    private JTextField     champLogin;
    private JPasswordField champMotDePasse;
    private JButton        boutonConnecter;
    private JLabel         labelErreur;
    private JLabel         labelTentatives;

    // ── Contrôleur ───────────────────────────────────────────────────────
    private final AuthController authController;

    // ── Palette thème sombre / vert néon ─────────────────────────────────
    private static final Color COULEUR_FOND            = new Color(8, 8, 10);
    private static final Color COULEUR_FOND_CARTE      = new Color(18, 18, 20);
    private static final Color COULEUR_CARTE_FORM      = new Color(22, 22, 24);
    private static final Color COULEUR_BORDURE         = new Color(80, 220, 0);
    private static final Color COULEUR_ACCENT          = new Color(175, 255, 0);
    private static final Color COULEUR_ACCENT_SURVOL    = new Color(145, 230, 0);
    private static final Color COULEUR_TEXTE            = Color.WHITE;
    private static final Color COULEUR_SOUS_TEXTE       = new Color(190, 190, 190);
    private static final Color COULEUR_ERREUR           = new Color(255, 90, 90);
    private static final Color COULEUR_CHAMP             = new Color(240, 240, 240);

    public LoginView() {
        this.authController = new AuthController();
        initialiserFenetre();
        initialiserComposants();
        configurerEvenements();
    }

    private void initialiserFenetre() {
        setTitle("OmaAz FitConnect Club — Connexion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());
    }

    private void initialiserComposants() {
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

                // lignes décoratives
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(new Color(175, 255, 0, 45));
                g2.drawLine(getWidth() - 210, 50, getWidth() - 40, 10);
                g2.drawLine(getWidth() - 260, 90, getWidth() - 80, 40);
                g2.drawLine(40, getHeight() - 120, 220, getHeight() - 30);
                g2.dispose();
            }
        };

        fond.setBorder(new EmptyBorder(20, 24, 20, 24));

        // ── Header ────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel logoHeader = new JLabel(chargerLogo(130, 48));
        logoHeader.setHorizontalAlignment(SwingConstants.LEFT);

        JPanel headerTexte = new JPanel();
        headerTexte.setOpaque(false);
        headerTexte.setLayout(new BoxLayout(headerTexte, BoxLayout.Y_AXIS));

        JLabel titreHeader = new JLabel("OmaAz FITCONNECT CLUB");
        titreHeader.setFont(new Font("SansSerif", Font.BOLD, 22));
        titreHeader.setForeground(COULEUR_TEXTE);

        JLabel sousTitreHeader = new JLabel("BOUGEZ . CONNECTEZ . PROGRESSEZ");
        sousTitreHeader.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sousTitreHeader.setForeground(COULEUR_SOUS_TEXTE);

        headerTexte.add(titreHeader);
        headerTexte.add(Box.createVerticalStrut(2));
        headerTexte.add(sousTitreHeader);

        header.add(logoHeader, BorderLayout.WEST);
        header.add(headerTexte, BorderLayout.CENTER);

        // ── Zone centrale ────────────────────────────────────────────────
        JPanel centre = new JPanel(new GridLayout(1, 2, 24, 0));
        centre.setOpaque(false);

        JPanel panneauGauche = creerPanneauGauche();
        JPanel panneauDroite = creerPanneauDroite();

        centre.add(panneauGauche);
        centre.add(panneauDroite);

        fond.add(header, BorderLayout.NORTH);
        fond.add(centre, BorderLayout.CENTER);

        add(fond, BorderLayout.CENTER);
    }

    private JPanel creerPanneauGauche() {
        JPanel panneau = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(10, 10, 12),
                        0, getHeight(), new Color(25, 25, 28)
                );
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 34, 34);

                g2.setColor(new Color(175, 255, 0, 35));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 34, 34);
                g2.dispose();
            }
        };
        panneau.setOpaque(false);
        panneau.setBorder(new EmptyBorder(26, 26, 26, 26));

        JPanel contenu = new JPanel();
        contenu.setOpaque(false);
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));

        JLabel logoGrand = new JLabel(chargerLogo(330, 180));
        logoGrand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titre = new JLabel("OmaAz FITCONNECT");
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);
        titre.setFont(new Font("SansSerif", Font.BOLD, 30));
        titre.setForeground(COULEUR_TEXTE);

        JLabel mot = new JLabel("CLUB");
        mot.setAlignmentX(Component.CENTER_ALIGNMENT);
        mot.setFont(new Font("SansSerif", Font.BOLD, 26));
        mot.setForeground(COULEUR_ACCENT);

        JLabel slogan = new JLabel("Bougez • Connectez • Progressez");
        slogan.setAlignmentX(Component.CENTER_ALIGNMENT);
        slogan.setFont(new Font("SansSerif", Font.PLAIN, 15));
        slogan.setForeground(COULEUR_SOUS_TEXTE);

        JLabel description = new JLabel(
                "<html><div style='text-align:center; width:340px;'>"
                        + "Accédez à votre espace personnel, suivez vos activités, "
                        + "et gérez vos informations dans une interface moderne et élégante."
                        + "</div></html>"
        );
        description.setAlignmentX(Component.CENTER_ALIGNMENT);
        description.setFont(new Font("SansSerif", Font.PLAIN, 13));
        description.setForeground(new Color(220, 220, 220));

        JPanel features = new JPanel(new GridLayout(1, 4, 12, 0));
        features.setOpaque(false);
        features.setBorder(new EmptyBorder(24, 0, 0, 0));

        features.add(creerBadge("🏋", "ACTIVITÉS", "DIVERSIFIÉES"));
        features.add(creerBadge("📅", "PLANNING", "FLEXIBLE"));
        features.add(creerBadge("📈", "SUIVI", "PERSONNALISÉ"));
        features.add(creerBadge("🏆", "PERFORMANCE", "OPTIMISÉE"));

        contenu.add(logoGrand);
        contenu.add(Box.createVerticalStrut(18));
        contenu.add(titre);
        contenu.add(mot);
        contenu.add(Box.createVerticalStrut(8));
        contenu.add(slogan);
        contenu.add(Box.createVerticalStrut(18));
        contenu.add(description);
        contenu.add(Box.createVerticalStrut(10));
        contenu.add(features);

        panneau.add(contenu);
        return panneau;
    }

    private JPanel creerBadge(String icone, String ligne1, String ligne2) {
        JPanel badge = new JPanel();
        badge.setOpaque(false);
        badge.setLayout(new BoxLayout(badge, BoxLayout.Y_AXIS));
        badge.setBorder(new CompoundBorder(
                new LineBorder(new Color(175, 255, 0, 160), 1, true),
                new EmptyBorder(12, 8, 12, 8)
        ));

        JLabel lIcone = new JLabel(icone, SwingConstants.CENTER);
        lIcone.setAlignmentX(Component.CENTER_ALIGNMENT);
        lIcone.setFont(new Font("Dialog", Font.PLAIN, 22));
        lIcone.setForeground(COULEUR_TEXTE);

        JLabel l1 = new JLabel(ligne1, SwingConstants.CENTER);
        l1.setAlignmentX(Component.CENTER_ALIGNMENT);
        l1.setFont(new Font("SansSerif", Font.BOLD, 11));
        l1.setForeground(COULEUR_TEXTE);

        JLabel l2 = new JLabel(ligne2, SwingConstants.CENTER);
        l2.setAlignmentX(Component.CENTER_ALIGNMENT);
        l2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        l2.setForeground(COULEUR_ACCENT);

        badge.add(lIcone);
        badge.add(Box.createVerticalStrut(8));
        badge.add(l1);
        badge.add(l2);

        return badge;
    }

    private JPanel creerPanneauDroite() {
        JPanel panneau = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(COULEUR_FOND_CARTE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 34, 34);

                g2.setColor(new Color(175, 255, 0, 55));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 34, 34);
                g2.dispose();
            }
        };
        panneau.setOpaque(false);
        panneau.setBorder(new EmptyBorder(26, 18, 26, 26));

        JPanel carte = new JPanel();
        carte.setOpaque(false);
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("Connexion");
        titre.setFont(new Font("SansSerif", Font.BOLD, 28));
        titre.setForeground(COULEUR_TEXTE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sousTitre = new JLabel("Entrez vos identifiants pour continuer");
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sousTitre.setForeground(COULEUR_SOUS_TEXTE);
        sousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        carte.add(titre);
        carte.add(Box.createVerticalStrut(6));
        carte.add(sousTitre);
        carte.add(Box.createVerticalStrut(24));

        JLabel labelLogin = creerLabel("Identifiant");
        champLogin = creerChampTexte("Entrez votre login...");

        JLabel labelMdp = creerLabel("Mot de passe");
        champMotDePasse = new JPasswordField();
        styliserChamp(champMotDePasse);
        champMotDePasse.setEchoChar('\u2022');
        champMotDePasse.setToolTipText("Entrez votre mot de passe");

        JCheckBox checkVoirMdp = new JCheckBox("Afficher le mot de passe");
        checkVoirMdp.setOpaque(false);
        checkVoirMdp.setFont(new Font("SansSerif", Font.PLAIN, 11));
        checkVoirMdp.setForeground(COULEUR_SOUS_TEXTE);
        checkVoirMdp.setAlignmentX(Component.LEFT_ALIGNMENT);
        checkVoirMdp.addActionListener(e -> {
            if (checkVoirMdp.isSelected()) {
                champMotDePasse.setEchoChar((char) 0);
            } else {
                champMotDePasse.setEchoChar('\u2022');
            }
        });

        labelErreur = new JLabel(" ");
        labelErreur.setFont(new Font("SansSerif", Font.PLAIN, 12));
        labelErreur.setForeground(COULEUR_ERREUR);
        labelErreur.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelErreur.setVisible(false);

        labelTentatives = new JLabel(" ");
        labelTentatives.setFont(new Font("SansSerif", Font.PLAIN, 11));
        labelTentatives.setForeground(new Color(255, 170, 0));
        labelTentatives.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelTentatives.setVisible(false);

        boutonConnecter = new JButton("Se connecter");
        boutonConnecter.setFont(new Font("SansSerif", Font.BOLD, 14));
        boutonConnecter.setBackground(COULEUR_ACCENT);
        boutonConnecter.setForeground(Color.BLACK);
        boutonConnecter.setFocusPainted(false);
        boutonConnecter.setBorderPainted(false);
        boutonConnecter.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boutonConnecter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        boutonConnecter.setAlignmentX(Component.LEFT_ALIGNMENT);
        boutonConnecter.setBorder(new EmptyBorder(12, 16, 12, 16));
        boutonConnecter.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                boutonConnecter.setBackground(COULEUR_ACCENT_SURVOL);
            }
            public void mouseExited(MouseEvent e) {
                boutonConnecter.setBackground(COULEUR_ACCENT);
            }
        });

        JLabel basPage = new JLabel("Accès sécurisé réservé aux membres autorisés");
        basPage.setFont(new Font("SansSerif", Font.PLAIN, 11));
        basPage.setForeground(COULEUR_SOUS_TEXTE);
        basPage.setAlignmentX(Component.LEFT_ALIGNMENT);

        carte.add(labelLogin);
        carte.add(Box.createVerticalStrut(6));
        carte.add(champLogin);
        carte.add(Box.createVerticalStrut(16));
        carte.add(labelMdp);
        carte.add(Box.createVerticalStrut(6));
        carte.add(champMotDePasse);
        carte.add(Box.createVerticalStrut(8));
        carte.add(checkVoirMdp);
        carte.add(Box.createVerticalStrut(12));
        carte.add(labelErreur);
        carte.add(labelTentatives);
        carte.add(Box.createVerticalStrut(16));
        carte.add(boutonConnecter);
        carte.add(Box.createVerticalStrut(18));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 45));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        carte.add(sep);
        carte.add(Box.createVerticalStrut(10));
        carte.add(basPage);

        panneau.add(carte);
        return panneau;
    }

    private void configurerEvenements() {
        boutonConnecter.addActionListener(e -> tenterConnexion());

        ActionListener ecouteurEntree = e -> tenterConnexion();
        champLogin.addActionListener(ecouteurEntree);
        champMotDePasse.addActionListener(ecouteurEntree);

        javax.swing.event.DocumentListener effaceurErreur =
                new javax.swing.event.DocumentListener() {
                    public void insertUpdate(javax.swing.event.DocumentEvent e)  { cacherErreur(); }
                    public void removeUpdate(javax.swing.event.DocumentEvent e)  { cacherErreur(); }
                    public void changedUpdate(javax.swing.event.DocumentEvent e) { cacherErreur(); }
                };

        champLogin.getDocument().addDocumentListener(effaceurErreur);
        champMotDePasse.getDocument().addDocumentListener(effaceurErreur);
    }

    private void tenterConnexion() {
        String login = champLogin.getText().trim();
        String mdp   = new String(champMotDePasse.getPassword());

        if (login.isEmpty()) {
            afficherErreur("Veuillez saisir votre identifiant.");
            champLogin.requestFocus();
            return;
        }
        if (mdp.isEmpty()) {
            afficherErreur("Veuillez saisir votre mot de passe.");
            champMotDePasse.requestFocus();
            return;
        }

        boutonConnecter.setEnabled(false);
        boutonConnecter.setText("Connexion...");

        try {
            Membre membre = authController.seConnecter(login, mdp);

            if (authController.estPremierAcces()) {
                new ChangePasswordView(membre, true).setVisible(true);
                dispose();
                return;
            }

            if (authController.estAdmin()) {
                new AdminDashboardView().setVisible(true);
            } else {
                new MemberDashboardView(membre).setVisible(true);
            }
            dispose();

        } catch (ControllerException e) {
            afficherErreur(e.getMessage());
            champMotDePasse.setText("");
            champMotDePasse.requestFocus();

        } finally {
            boutonConnecter.setEnabled(true);
            boutonConnecter.setText("Se connecter");
        }
    }

    private void afficherErreur(String message) {
        labelErreur.setText("⚠ " + message);
        labelErreur.setVisible(true);
        pack();
    }

    private void cacherErreur() {
        labelErreur.setVisible(false);
    }

    private JLabel creerLabel(String texte) {
        JLabel label = new JLabel(texte);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(COULEUR_TEXTE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField creerChampTexte(String placeholder) {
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
        champ.setPreferredSize(new Dimension(320, 44));
        champ.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        champ.setAlignmentX(Component.LEFT_ALIGNMENT);
        champ.setForeground(COULEUR_CHAMP);
        champ.setCaretColor(COULEUR_ACCENT);
        champ.setBackground(new Color(30, 30, 32));
        champ.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(70, 70, 72), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));

        champ.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                champ.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(COULEUR_ACCENT, 2, true),
                        new EmptyBorder(7, 11, 7, 11)
                ));
            }
            public void focusLost(FocusEvent e) {
                champ.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(70, 70, 72), 1, true),
                        new EmptyBorder(8, 12, 8, 12)
                ));
            }
        });
    }

    	private ImageIcon chargerLogo(int largeur, int hauteur) {

        java.net.URL imageURL = getClass().getResource("/resources/logoomaz.png");

        if (imageURL == null) {
            System.out.println("Logo introuvable !");
            return null;
        }

        ImageIcon icone = new ImageIcon(imageURL);

        Image image = icone.getImage().getScaledInstance(
                largeur,
                hauteur,
                Image.SCALE_SMOOTH
        );

        return new ImageIcon(image);
    }

    // Petit fallback si l'image n'est pas trouvée
    private static class BufferedImagePlaceholder extends JPanel {
        ImageIcon toIcon(int w, int h, String txt) {
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                    w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB
            );
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(20, 20, 22));
            g2.fillRoundRect(0, 0, w, h, 20, 20);
            g2.setColor(new Color(175, 255, 0));
            g2.setFont(new Font("SansSerif", Font.BOLD, 18));
            FontMetrics fm = g2.getFontMetrics();
            int x = (w - fm.stringWidth(txt)) / 2;
            int y = (h + fm.getAscent()) / 2 - 4;
            g2.drawString(txt, Math.max(10, x), y);
            g2.dispose();
            return new ImageIcon(img);
        }
    }
}