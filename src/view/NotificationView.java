package view;

import controller.ControllerException;
import controller.NotificationController;
import model.Notification;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class NotificationView extends JDialog {
    private final NotificationController ctrl;
    private final Runnable onFermer;

    private JPanel listPanel;
    private JLabel lblCompteur;
    private List<Notification> notifications;

    public NotificationView(JFrame parent, NotificationController ctrl, Runnable onFermer) {
        super(parent, "Notifications", true);
        this.ctrl = ctrl;
        this.onFermer = onFermer;

        setSize(520, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        initialiserUI();
        charger();

        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (onFermer != null) onFermer.run();
            }
        });
    }

    private void initialiserUI() {
        JPanel fond = ViewStyle.fondPanel();
        JPanel carte = ViewStyle.cartePanel();
        carte.add(construireEntete(), BorderLayout.NORTH);
        carte.add(construireListe(), BorderLayout.CENTER);
        carte.add(construirePied(), BorderLayout.SOUTH);
        fond.add(carte, BorderLayout.CENTER);
        add(fond, BorderLayout.CENTER);
    }

    private JPanel construireEntete() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel gauche = new JPanel();
        gauche.setOpaque(false);
        gauche.setLayout(new BoxLayout(gauche, BoxLayout.Y_AXIS));

        JLabel titre = new JLabel("Notifications");
        titre.setFont(new Font("SansSerif", Font.BOLD, 26));
        titre.setForeground(ViewStyle.TEXTE);

        lblCompteur = new JLabel();
        lblCompteur.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCompteur.setForeground(ViewStyle.SOUS_TEXTE);

        gauche.add(titre);
        gauche.add(Box.createVerticalStrut(4));
        gauche.add(lblCompteur);

        JButton btnToutLire = ViewStyle.boutonSecondaire("Tout marquer lu");
        btnToutLire.addActionListener(e -> {
            try {
                ctrl.toutMarquerLu();
                charger();
            } catch (ControllerException ex) {
                erreur(ex.getMessage());
            }
        });

        p.add(gauche, BorderLayout.CENTER);
        p.add(btnToutLire, BorderLayout.EAST);
        return p;
    }

    private JScrollPane construireListe() {
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(ViewStyle.FOND);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(new LineBorder(ViewStyle.BORDURE, 1, true));
        scroll.getViewport().setBackground(ViewStyle.FOND);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel construirePied() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(14, 0, 0, 0));

        JButton btnSuppLues = ViewStyle.boutonDanger("Supprimer les lues");
        btnSuppLues.addActionListener(e -> {
            try {
                ctrl.supprimerLues();
                charger();
            } catch (ControllerException ex) {
                erreur(ex.getMessage());
            }
        });

        JButton btnFermer = ViewStyle.boutonSecondaire("Fermer");
        btnFermer.addActionListener(e -> {
            if (onFermer != null) onFermer.run();
            dispose();
        });

        p.add(btnSuppLues);
        p.add(btnFermer);
        return p;
    }

    private void charger() {
        try {
            notifications = ctrl.getMesNotifications();
            listPanel.removeAll();

            long nonLus = notifications.stream().filter(n -> !n.isLu()).count();
            lblCompteur.setText(nonLus > 0 ? nonLus + " non lue(s)" : "Tout est lu");
            lblCompteur.setForeground(nonLus > 0 ? ViewStyle.ROUGE : ViewStyle.VERT);

            if (notifications.isEmpty()) {
                listPanel.add(construireVide());
            } else {
                for (Notification n : notifications) {
                    listPanel.add(construireItem(n));
                    listPanel.add(Box.createVerticalStrut(8));
                }
                listPanel.add(Box.createVerticalGlue());
            }

            listPanel.revalidate();
            listPanel.repaint();
        } catch (ControllerException e) {
            erreur(e.getMessage());
        }
    }

    private JPanel construireItem(Notification notif) {
        JPanel card = new JPanel(new BorderLayout(10, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(notif.isLu() ? ViewStyle.FOND_CARTE : new Color(28, 36, 20));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        Color couleurType = notif.getType() != null ? notif.getType().getCouleur() : ViewStyle.GRIS;
        card.setBorder(new CompoundBorder(
                new MatteBorder(0, 4, 0, 0, couleurType),
                new EmptyBorder(10, 14, 10, 12)
        ));

        JPanel centre = new JPanel();
        centre.setOpaque(false);
        centre.setLayout(new BoxLayout(centre, BoxLayout.Y_AXIS));

        JLabel lblType = new JLabel(notif.getType() != null ? notif.getType().getLibelle() : "Notification");
        lblType.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblType.setForeground(couleurType);
        lblType.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblMsg = new JLabel("<html><body style='width:300px'>" + escapeHtml(notif.getMessage()) + "</body></html>");
        lblMsg.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblMsg.setForeground(ViewStyle.TEXTE);
        lblMsg.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDate = new JLabel(notif.getDateFormatee());
        lblDate.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblDate.setForeground(ViewStyle.SOUS_TEXTE);
        lblDate.setAlignmentX(Component.LEFT_ALIGNMENT);

        centre.add(lblType);
        centre.add(Box.createVerticalStrut(3));
        centre.add(lblMsg);
        centre.add(Box.createVerticalStrut(4));
        centre.add(lblDate);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);

        if (!notif.isLu()) {
            JButton btnLu = miniBtn("OK", ViewStyle.VERT, "Marquer comme lu");
            btnLu.addActionListener(e -> {
                try {
                    ctrl.marquerLu(notif.getId());
                    charger();
                } catch (ControllerException ex) {
                    erreur(ex.getMessage());
                }
            });
            actions.add(btnLu);
        }

        JButton btnDel = miniBtn("X", ViewStyle.ROUGE, "Supprimer");
        btnDel.addActionListener(e -> {
            try {
                ctrl.supprimer(notif.getId());
                charger();
            } catch (ControllerException ex) {
                erreur(ex.getMessage());
            }
        });
        actions.add(btnDel);

        card.add(centre, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JPanel construireVide() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(ViewStyle.FOND);
        p.setPreferredSize(new Dimension(480, 300));
        JLabel l = new JLabel("<html><center><b>Aucune notification</b><br>"
                + "<small>Vous etes a jour.</small></center></html>");
        l.setFont(new Font("SansSerif", Font.PLAIN, 14));
        l.setForeground(ViewStyle.SOUS_TEXTE);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(l, BorderLayout.CENTER);
        return p;
    }

    private JButton miniBtn(String texte, Color couleur, String tooltip) {
        JButton b = new JButton(texte);
        b.setFont(new Font("SansSerif", Font.BOLD, 10));
        b.setForeground(couleur);
        b.setBackground(new Color(30, 30, 34));
        b.setFocusPainted(false);
        b.setBorder(new LineBorder(couleur, 1, true));
        b.setToolTipText(tooltip);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(34, 28));
        return b;
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private void erreur(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
