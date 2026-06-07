package view;

import controller.ControllerException;
import controller.NotificationController;

import javax.swing.*;
import java.awt.*;

public class ClocheButton extends JButton {
    private final JFrame                 parent;
    private final NotificationController  ctrl;
    private       int                      nonLus = 0;

    private static final Color C_BADGE   = new Color(231, 76, 60);
    private static final Color C_BADGE_T = Color.WHITE;

    public ClocheButton(JFrame parent, NotificationController ctrl) {
        this.parent = parent;
        this.ctrl   = ctrl;

        setFont(new Font("Dialog", Font.PLAIN, 18));
        setText("🔔");
        setToolTipText("Notifications");
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(42, 42));

        // Ouvrir NotificationView au clic
        addActionListener(e -> {
            NotificationView vue = new NotificationView(
                parent, ctrl, this::rafraichir);
            vue.setVisible(true);
        });

        rafraichir();
    }

    /**
     * Recharge le compteur de non-lus et redessine le badge.
     * Appelé après fermeture de NotificationView
     * et lors de l'initialisation du dashboard.
     */
    public void rafraichir() {
        try {
            nonLus = ctrl.compterNonLus();
        } catch (ControllerException ignored) {
            nonLus = 0;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (nonLus <= 0) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);

        String txt = nonLus > 99 ? "99+" : String.valueOf(nonLus);
        Font   f   = new Font("SansSerif", Font.BOLD, 9);
        g2.setFont(f);
        FontMetrics fm = g2.getFontMetrics();

        // Dimensions du badge (minimum 16x16)
        int tw  = fm.stringWidth(txt);
        int bw  = Math.max(16, tw + 6);
        int bh  = 16;

        // Position : coin supérieur droit de la cloche
        int bx  = getWidth()  - bw - 2;
        int by  = 2;

        // Fond rouge
        g2.setColor(C_BADGE);
        g2.fillRoundRect(bx, by, bw, bh, bh, bh);

        // Texte blanc centré
        g2.setColor(C_BADGE_T);
        int tx = bx + (bw - tw) / 2;
        int ty = by + (bh + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(txt, tx, ty);
        g2.dispose();
    }
}
