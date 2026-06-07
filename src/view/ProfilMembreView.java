package view;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfWriter;
import controller.ControllerException;
import controller.InscriptionController;
import model.Membre;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.List;

public class ProfilMembreView extends JPanel {
    private final JFrame parent;
    private final Membre membre;
    private final InscriptionController insCtrl = new InscriptionController();

    private File fichierPhoto = null;
    private JLabel lblApercu;
    private JLabel lblNomPhoto;

    private static final int PHOTO_W = 100;
    private static final int PHOTO_H = 120;

    public ProfilMembreView(JFrame parent, Membre membre) {
        this.parent = parent;
        this.membre = membre;
        setLayout(new BorderLayout());
        setOpaque(false);

        JScrollPane scroll = new JScrollPane(construireContenu());
        scroll.setBorder(new LineBorder(ViewStyle.BORDURE, 1, true));
        scroll.getViewport().setBackground(ViewStyle.FOND);
        scroll.setBackground(ViewStyle.FOND);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel construireContenu() {
        JPanel contenu = new JPanel();
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.setBackground(ViewStyle.FOND_CARTE);
        contenu.setBorder(new CompoundBorder(
                new LineBorder(new Color(175, 255, 0, 45), 1, true),
                new EmptyBorder(24, 32, 32, 32)
        ));

        contenu.add(construireEntete());
        contenu.add(Box.createVerticalStrut(20));
        separateur(contenu);
        contenu.add(Box.createVerticalStrut(16));

        contenu.add(titre("Informations personnelles"));
        contenu.add(Box.createVerticalStrut(8));
        contenu.add(construireInfos());
        contenu.add(Box.createVerticalStrut(20));
        separateur(contenu);
        contenu.add(Box.createVerticalStrut(16));

        contenu.add(titre("Photo pour la carte membre"));
        contenu.add(Box.createVerticalStrut(10));
        contenu.add(construireZonePhoto());
        contenu.add(Box.createVerticalStrut(20));
        separateur(contenu);
        contenu.add(Box.createVerticalStrut(16));

        contenu.add(construireActions());
        return contenu;
    }

    private JPanel construireEntete() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel avatar = new JLabel("OM");
        avatar.setFont(new Font("SansSerif", Font.BOLD, 24));
        avatar.setForeground(Color.BLACK);
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(ViewStyle.ACCENT);
        avatar.setPreferredSize(new Dimension(64, 64));
        avatar.setBorder(new LineBorder(new Color(175, 255, 0, 140), 1, true));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel nom = new JLabel(membre.getNomComplet());
        nom.setFont(new Font("SansSerif", Font.BOLD, 22));
        nom.setForeground(ViewStyle.TEXTE);

        JLabel login = new JLabel("@" + membre.getLogin());
        login.setFont(new Font("SansSerif", Font.PLAIN, 13));
        login.setForeground(ViewStyle.SOUS_TEXTE);

        info.add(nom);
        info.add(Box.createVerticalStrut(4));
        info.add(login);
        p.add(avatar);
        p.add(info);
        return p;
    }

    private JPanel construireInfos() {
        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 8));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[][] infos = {
                {"Email", membre.getEmail()},
                {"Telephone", membre.getTelephone() != null ? membre.getTelephone() : "-"},
                {"Date de naissance", membre.getDateNaissance() != null ? membre.getDateNaissance().toString() : "-"},
                {"Age", membre.getAge() + " ans"},
                {"Poids", membre.getPoids() > 0 ? membre.getPoids() + " kg" : "-"},
                {"Taille", membre.getTaille() > 0 ? membre.getTaille() + " cm" : "-"},
        };

        for (String[] info : infos) {
            JLabel lbl = new JLabel(info[0]);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            lbl.setForeground(ViewStyle.ACCENT);
            JLabel val = new JLabel(info[1]);
            val.setFont(new Font("SansSerif", Font.PLAIN, 13));
            val.setForeground(ViewStyle.TEXTE);
            grid.add(lbl);
            grid.add(val);
        }
        return grid;
    }

    private JPanel construireZonePhoto() {
        JPanel zone = new JPanel(new BorderLayout(16, 0));
        zone.setOpaque(false);
        zone.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblApercu = new JLabel();
        lblApercu.setPreferredSize(new Dimension(PHOTO_W, PHOTO_H));
        lblApercu.setMinimumSize(new Dimension(PHOTO_W, PHOTO_H));
        lblApercu.setHorizontalAlignment(SwingConstants.CENTER);
        lblApercu.setVerticalAlignment(SwingConstants.CENTER);
        lblApercu.setBorder(BorderFactory.createDashedBorder(ViewStyle.BORDURE, 2, 4));
        lblApercu.setBackground(ViewStyle.CHAMP);
        lblApercu.setForeground(ViewStyle.SOUS_TEXTE);
        lblApercu.setOpaque(true);
        afficherApercu(null);

        JPanel droite = new JPanel();
        droite.setOpaque(false);
        droite.setLayout(new BoxLayout(droite, BoxLayout.Y_AXIS));

        lblNomPhoto = new JLabel("Aucune photo selectionnee");
        lblNomPhoto.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblNomPhoto.setForeground(ViewStyle.SOUS_TEXTE);
        lblNomPhoto.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Formats acceptes : JPG, PNG, GIF");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(ViewStyle.SOUS_TEXTE);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnImporter = ViewStyle.boutonPrincipal("Importer une photo");
        btnImporter.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnImporter.addActionListener(e -> importerPhoto());

        JButton btnSupprimer = ViewStyle.boutonDanger("Supprimer la photo");
        btnSupprimer.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSupprimer.addActionListener(e -> {
            fichierPhoto = null;
            lblNomPhoto.setText("Aucune photo selectionnee");
            lblNomPhoto.setForeground(ViewStyle.SOUS_TEXTE);
            afficherApercu(null);
        });

        droite.add(lblNomPhoto);
        droite.add(Box.createVerticalStrut(4));
        droite.add(hint);
        droite.add(Box.createVerticalStrut(12));
        droite.add(btnImporter);
        droite.add(Box.createVerticalStrut(8));
        droite.add(btnSupprimer);

        zone.add(lblApercu, BorderLayout.WEST);
        zone.add(droite, BorderLayout.CENTER);
        return zone;
    }

    private void importerPhoto() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Selectionner une photo");
        fc.setFileFilter(new FileNameExtensionFilter("Images (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
        if (fc.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
            fichierPhoto = fc.getSelectedFile();
            lblNomPhoto.setText(fichierPhoto.getName());
            lblNomPhoto.setForeground(ViewStyle.TEXTE);
            afficherApercu(fichierPhoto);
        }
    }

    private void afficherApercu(File fichier) {
        if (fichier == null) {
            lblApercu.setIcon(null);
            lblApercu.setText("<html><center>OM<br><small>Pas de photo</small></center></html>");
            return;
        }
        try {
            BufferedImage img = ImageIO.read(fichier);
            if (img == null) {
                lblApercu.setText("Fichier invalide");
                return;
            }
            java.awt.Image scaled = img.getScaledInstance(PHOTO_W, PHOTO_H, java.awt.Image.SCALE_SMOOTH);
            lblApercu.setIcon(new ImageIcon(scaled));
            lblApercu.setText(null);
        } catch (IOException ex) {
            lblApercu.setText("Erreur lecture");
        }
    }

    private JPanel construireActions() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnMdp = ViewStyle.boutonPrincipal("Changer mon mot de passe");
        btnMdp.addActionListener(e -> new ChangePasswordView(membre, false).setVisible(true));

        JButton btnCarte = ViewStyle.bouton("Generer ma carte membre (PDF)",
                new Color(30, 30, 34), new Color(35, 55, 30), ViewStyle.VERT);
        btnCarte.addActionListener(e -> genererCartePDF());

        p.add(btnMdp);
        p.add(btnCarte);
        return p;
    }

    private void genererCartePDF() {
        if (fichierPhoto == null) {
            int rep = JOptionPane.showConfirmDialog(parent,
                    "Aucune photo importee.\n\nLa carte sera generee sans photo.\nVoulez-vous continuer ?",
                    "Photo manquante", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (rep != JOptionPane.YES_OPTION) return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Enregistrer la carte membre");
        fc.setSelectedFile(new File("carte_membre_" + membre.getLogin() + ".pdf"));
        fc.setFileFilter(new FileNameExtensionFilter("PDF (*.pdf)", "pdf"));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File dest = fc.getSelectedFile();
        if (!dest.getName().toLowerCase().endsWith(".pdf")) {
            dest = new File(dest.getAbsolutePath() + ".pdf");
        }

        try {
            String expiration = "-";
            try {
                List<model.Inscription> inscriptions = insCtrl.getMesInscriptions();
                java.util.Optional<model.Inscription> valide = inscriptions.stream()
                        .filter(model.Inscription::estValide)
                        .findFirst();
                if (valide.isPresent()) expiration = valide.get().getDateExpiration().toString();
            } catch (ControllerException ignored) {
            }

            creerPDF(dest, expiration);
            JOptionPane.showMessageDialog(parent,
                    "Carte membre generee avec succes !\n" + dest.getAbsolutePath(),
                    "Succes", JOptionPane.INFORMATION_MESSAGE);

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(dest);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                    "Erreur lors de la generation :\n" + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void creerPDF(File dest, String expiration) throws Exception {
        com.itextpdf.text.Rectangle pageSize = new com.itextpdf.text.Rectangle(419.5f, 297.6f);
        Document doc = new Document(pageSize, 0, 0, 0, 0);
        PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(dest));
        doc.open();

        PdfContentByte cb = writer.getDirectContent();
        float w = pageSize.getWidth();
        float h = pageSize.getHeight();

        cb.setColorFill(new BaseColor(8, 8, 10));
        cb.rectangle(0, 0, w, h);
        cb.fill();
        cb.setColorFill(new BaseColor(175, 255, 0));
        cb.rectangle(0, h - 8, w, 8);
        cb.fill();
        cb.setColorFill(new BaseColor(18, 18, 20));
        cb.roundRectangle(14, 22, w - 28, h - 48, 10);
        cb.fill();

        float photoW = 92;
        float photoH = 108;
        float photoX = 28;
        float photoY = h - 142;

        cb.setColorFill(new BaseColor(30, 30, 32));
        cb.roundRectangle(photoX - 3, photoY - 3, photoW + 6, photoH + 6, 6);
        cb.fill();

        if (fichierPhoto != null) {
            com.itextpdf.text.Image photo = com.itextpdf.text.Image.getInstance(fichierPhoto.getAbsolutePath());
            photo.scaleToFit(photoW, photoH);
            photo.setAbsolutePosition(
                    photoX + (photoW - photo.getScaledWidth()) / 2,
                    photoY + (photoH - photo.getScaledHeight()) / 2);
            cb.addImage(photo);
        }

        BaseFont bfBold = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.WINANSI, false);
        BaseFont bfNorm = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, false);

        cb.beginText();
        cb.setColorFill(new BaseColor(175, 255, 0));
        cb.setFontAndSize(bfBold, 12);
        cb.setTextMatrix(28, h - 24);
        cb.showText("OmaAz FITCONNECT CLUB");

        cb.setColorFill(BaseColor.WHITE);
        cb.setFontAndSize(bfBold, 18);
        cb.setTextMatrix(145, h - 58);
        cb.showText(membre.getNomComplet());

        cb.setColorFill(new BaseColor(190, 190, 190));
        cb.setFontAndSize(bfNorm, 10);
        cb.setTextMatrix(145, h - 76);
        cb.showText("@" + membre.getLogin());

        cb.setColorFill(new BaseColor(175, 255, 0));
        cb.setFontAndSize(bfBold, 8);
        cb.setTextMatrix(145, h - 112);
        cb.showText("EMAIL");
        cb.setColorFill(BaseColor.WHITE);
        cb.setFontAndSize(bfNorm, 9);
        cb.setTextMatrix(205, h - 112);
        cb.showText(membre.getEmail());

        cb.setColorFill(new BaseColor(175, 255, 0));
        cb.setFontAndSize(bfBold, 8);
        cb.setTextMatrix(145, h - 132);
        cb.showText("NAISSANCE");
        cb.setColorFill(BaseColor.WHITE);
        cb.setFontAndSize(bfNorm, 9);
        cb.setTextMatrix(205, h - 132);
        cb.showText(membre.getDateNaissance() != null ? membre.getDateNaissance().toString() : "-");

        cb.setColorFill(new BaseColor(175, 255, 0));
        cb.setFontAndSize(bfBold, 8);
        cb.setTextMatrix(145, h - 152);
        cb.showText("VALIDE");
        cb.setColorFill(BaseColor.WHITE);
        cb.setFontAndSize(bfNorm, 9);
        cb.setTextMatrix(205, h - 152);
        cb.showText(expiration);

        cb.setColorFill(new BaseColor(190, 190, 190));
        cb.setFontAndSize(bfNorm, 8);
        cb.setTextMatrix(28, 16);
        cb.showText("ID : " + String.format("%05d", membre.getId())
                + "   Membre depuis : " + java.time.LocalDate.now().getYear());
        cb.endText();

        doc.close();
    }

    private JLabel titre(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(ViewStyle.ACCENT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void separateur(JPanel p) {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(255, 255, 255, 45));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(sep);
    }
}
