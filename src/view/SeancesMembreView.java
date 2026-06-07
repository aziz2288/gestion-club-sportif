package view;

import controller.ControllerException;
import controller.ParticipationController;
import controller.SeanceController;
import model.Activite;
import model.Membre;
import model.Participation;
import model.Seance;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class SeancesMembreView extends JDialog {
    private final Activite activite;
    private final Membre membre;
    private final SeanceController seanceCtrl = new SeanceController();
    private final ParticipationController partCtrl = new ParticipationController();

    private JTable table;
    private DefaultTableModel modele;
    private List<Seance> seances;
    private Set<Integer> seancesParticipant;

    private static final String[] COLS = {
            "Date", "Jour", "Debut", "Fin", "Salle", "Capacite", "Places restantes", "Ma participation"
    };

    public SeancesMembreView(JFrame parent, Activite activite, Membre membre) {
        super(parent, "Seances - " + activite.getNom(), true);
        this.activite = activite;
        this.membre = membre;
        setSize(920, 560);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        initialiserUI();
        chargerDonnees();
    }

    private void initialiserUI() {
        JPanel fond = ViewStyle.fondPanel();
        JPanel carte = ViewStyle.cartePanel();
        carte.add(construireEntete(), BorderLayout.NORTH);
        carte.add(construireTable(), BorderLayout.CENTER);
        carte.add(construirePied(), BorderLayout.SOUTH);
        fond.add(carte, BorderLayout.CENTER);
        add(fond, BorderLayout.CENTER);
    }

    private JPanel construireEntete() {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel titre = new JLabel(activite.getNom());
        titre.setFont(new Font("SansSerif", Font.BOLD, 26));
        titre.setForeground(ViewStyle.TEXTE);

        JLabel desc = new JLabel(activite.getDescription() != null ? activite.getDescription() : "");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 13));
        desc.setForeground(ViewStyle.SOUS_TEXTE);

        JLabel mem = new JLabel(membre.getNomComplet());
        mem.setFont(new Font("SansSerif", Font.PLAIN, 12));
        mem.setForeground(ViewStyle.SOUS_TEXTE);
        mem.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel gauche = new JPanel();
        gauche.setOpaque(false);
        gauche.setLayout(new BoxLayout(gauche, BoxLayout.Y_AXIS));
        gauche.add(titre);
        gauche.add(Box.createVerticalStrut(4));
        gauche.add(desc);

        p.add(gauche, BorderLayout.CENTER);
        p.add(mem, BorderLayout.EAST);
        return p;
    }

    private JScrollPane construireTable() {
        modele = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(modele);
        ViewStyle.styliserTable(table);

        int[] w = {95, 85, 70, 70, 110, 80, 125, 130};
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
                    if (col == 6 && v instanceof Integer) {
                        int places = (Integer) v;
                        setFont(getFont().deriveFont(Font.BOLD));
                        if (places == 0) {
                            setForeground(ViewStyle.ROUGE);
                            setText("Complet");
                        } else if (places <= 5) {
                            setForeground(ViewStyle.ORANGE);
                        } else {
                            setForeground(ViewStyle.VERT);
                        }
                    }
                    if (col == 7) {
                        setFont(getFont().deriveFont(Font.BOLD));
                        switch (String.valueOf(v)) {
                            case "Inscrit":
                                setForeground(ViewStyle.VERT);
                                break;
                            case "Complet":
                                setForeground(ViewStyle.ROUGE);
                                break;
                            case "Passee":
                                setForeground(ViewStyle.GRIS);
                                break;
                            default:
                                setForeground(ViewStyle.GRIS);
                        }
                    }
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(CENTER);
                return this;
            }
        });

        return ViewStyle.scrollTable(table);
    }

    private JPanel construirePied() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(14, 0, 0, 0));

        p.add(legendeLabel("Inscrit", ViewStyle.VERT));
        p.add(legendeLabel("Non inscrit", ViewStyle.GRIS));
        p.add(legendeLabel("Complet", ViewStyle.ROUGE));
        p.add(Box.createHorizontalStrut(18));

        JButton btnParticiper = ViewStyle.boutonPrincipal("+ Participer");
        btnParticiper.addActionListener(e -> onParticiper());
        JButton btnAnnuler = ViewStyle.boutonDanger("Annuler ma participation");
        btnAnnuler.addActionListener(e -> onAnnulerParticipation());
        JButton fermer = ViewStyle.boutonSecondaire("Fermer");
        fermer.addActionListener(e -> dispose());

        p.add(btnParticiper);
        p.add(btnAnnuler);
        p.add(fermer);
        return p;
    }

    private JLabel legendeLabel(String txt, Color c) {
        JLabel l = new JLabel("● " + txt);
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(c);
        return l;
    }

    public void chargerDonnees() {
        try {
            seances = seanceCtrl.obtenirSeancesParActivite(activite.getId());
            List<Participation> mesParticipations = partCtrl.getMesParticipations();
            seancesParticipant = mesParticipations.stream()
                    .map(Participation::getSeanceId)
                    .collect(Collectors.toSet());

            modele.setRowCount(0);
            LocalDate aujourdhui = LocalDate.now();

            for (Seance s : seances) {
                boolean passee = s.getDate().isBefore(aujourdhui);
                boolean participe = seancesParticipant.contains(s.getId());
                int placesRest = partCtrl.getPlacesRestantes(s.getId());

                String jour = switch (s.getDate().getDayOfWeek()) {
                    case MONDAY -> "Lundi";
                    case TUESDAY -> "Mardi";
                    case WEDNESDAY -> "Mercredi";
                    case THURSDAY -> "Jeudi";
                    case FRIDAY -> "Vendredi";
                    case SATURDAY -> "Samedi";
                    case SUNDAY -> "Dimanche";
                    default -> "";
                };

                String participation;
                if (passee) participation = "Passee";
                else if (participe) participation = "Inscrit";
                else if (placesRest == 0) participation = "Complet";
                else participation = "Disponible";

                modele.addRow(new Object[]{
                        s.getDate().toString(),
                        jour,
                        s.getTempsDebut().toString(),
                        s.getTempsFin().toString(),
                        s.getSalle().getLibelle(),
                        s.getCapacite(),
                        placesRest,
                        participation
                });
            }
        } catch (ControllerException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onParticiper() {
        Seance s = getSeanceSelection();
        if (s == null) {
            info("Selectionnez une seance.");
            return;
        }
        if (s.getDate().isBefore(LocalDate.now())) {
            info("Cette seance est deja passee.");
            return;
        }
        if (seancesParticipant.contains(s.getId())) {
            info("Vous participez deja a cette seance.");
            return;
        }

        int rep = JOptionPane.showConfirmDialog(this,
                "Confirmer votre participation a la seance du "
                        + s.getDate() + " (" + s.getSalle().getLibelle() + ") ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (rep != JOptionPane.YES_OPTION) return;

        try {
            partCtrl.participer(s.getId());
            JOptionPane.showMessageDialog(this,
                    "Participation enregistree pour le " + s.getDate() + ".",
                    "Succes", JOptionPane.INFORMATION_MESSAGE);
            chargerDonnees();
        } catch (ControllerException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onAnnulerParticipation() {
        Seance s = getSeanceSelection();
        if (s == null) {
            info("Selectionnez une seance.");
            return;
        }
        if (!seancesParticipant.contains(s.getId())) {
            info("Vous ne participez pas a cette seance.");
            return;
        }

        int rep = JOptionPane.showConfirmDialog(this,
                "Annuler votre participation a la seance du " + s.getDate() + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (rep != JOptionPane.YES_OPTION) return;

        try {
            partCtrl.annulerParticipation(s.getId());
            JOptionPane.showMessageDialog(this, "Participation annulee.", "Succes",
                    JOptionPane.INFORMATION_MESSAGE);
            chargerDonnees();
        } catch (ControllerException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Seance getSeanceSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || seances == null) return null;
        return row < seances.size() ? seances.get(row) : null;
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}
