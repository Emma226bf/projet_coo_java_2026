package presentation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import metier.Abonnement;
import metier.SaisieException;
import metier.ServiceAbonnement;

/** Écran « Abonnés » : tout se fait ici, le formulaire s'ouvre sous la liste. */
public class EcranAbonnes extends JPanel {
    private static final int[] LARGEURS = {170, 95, 125, 80, 95, 95, 110, 75};
    private static final int COLONNE_MONTANT = 6;

    private final ServiceAbonnement service = new ServiceAbonnement();
    private final ModeleAbonnements modele = new ModeleAbonnements();
    private final JTable table = creerTable();
    private final JTextField recherche = new JTextField();
    private final JLabel compteur = Style.label(" ", Style.NORMAL, Style.TEXTE_GRIS);
    private final JLabel message = Style.label(" ", Style.GRAS, Style.VERT);
    private final JPanel zone = new JPanel(new BorderLayout()); // reçoit le formulaire
    private final JButton ajouter = Style.bouton("Ajouter", true);
    private final JButton modifier = Style.bouton("Modifier", false);
    private final JButton renouveler = Style.bouton("Renouveler", false);
    private List<Abonnement> tous = List.of();

    public EcranAbonnes() {
        super(new BorderLayout(0, 16));
        setBackground(Style.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        add(creerHaut(), BorderLayout.NORTH);
        JScrollPane defilement = new JScrollPane(table);
        defilement.setBorder(BorderFactory.createLineBorder(Style.BORDURE));
        defilement.getViewport().setBackground(Color.WHITE);
        add(defilement, BorderLayout.CENTER);
        add(creerBas(), BorderLayout.SOUTH);
        brancherActions();
        actualiser();
    }

    // ---------- Construction ----------

    private JPanel creerHaut() {
        JPanel titre = new JPanel(new BorderLayout());
        titre.setOpaque(false);
        titre.add(Style.label("Abonnés", Style.TITRE, Style.TEXTE), BorderLayout.WEST);
        titre.add(ajouter, BorderLayout.EAST);

        recherche.setFont(Style.NORMAL);
        recherche.setBorder(Style.bordure(Style.BORDURE));
        recherche.setPreferredSize(new Dimension(360, 38));
        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        ligne.setOpaque(false);
        ligne.add(recherche);

        JLabel aide = Style.label("Rechercher par nom ou immatriculation", Style.GRAS, Style.TEXTE);
        aide.setLabelFor(recherche);

        JPanel haut = new JPanel();
        haut.setOpaque(false);
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[] {titre, aide, ligne}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
        }
        haut.add(titre);
        haut.add(Box.createVerticalStrut(14));
        haut.add(aide);
        haut.add(Box.createVerticalStrut(6));
        haut.add(ligne);
        return haut;
    }

    private JPanel creerBas() {
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        boutons.setOpaque(false);
        boutons.add(modifier);
        boutons.add(Box.createHorizontalStrut(12));
        boutons.add(renouveler);
        JPanel bas = new JPanel(new BorderLayout());
        bas.setOpaque(false);
        JPanel textes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 9));
        textes.setOpaque(false);
        textes.add(compteur);
        textes.add(Box.createHorizontalStrut(20));
        textes.add(message);
        bas.add(textes, BorderLayout.WEST);
        bas.add(boutons, BorderLayout.EAST);
        zone.setOpaque(false);
        zone.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        zone.setVisible(false);
        bas.add(zone, BorderLayout.SOUTH);
        return bas;
    }

    private JTable creerTable() {
        JTable t = new JTable(modele) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) dessinerListeVide((Graphics2D) g, getWidth(), getHeight());
            }
        };
        t.setFont(Style.NORMAL);
        t.setForeground(Style.TEXTE);
        t.setRowHeight(36);
        t.setFillsViewportHeight(true);
        t.setShowVerticalLines(false);
        t.setGridColor(Style.GRIS);
        t.setSelectionBackground(new Color(0xD6E4F5));
        t.setSelectionForeground(Style.TEXTE);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0, 36));
        for (int i = 0; i < LARGEURS.length; i++) {
            int alignement = i == COLONNE_MONTANT ? SwingConstants.RIGHT : SwingConstants.LEFT;
            t.getColumnModel().getColumn(i).setPreferredWidth(LARGEURS[i]);
            t.getColumnModel().getColumn(i).setHeaderRenderer(new Cellule(alignement, true));
            t.getColumnModel().getColumn(i).setCellRenderer(new Cellule(alignement, false));
        }
        return t;
    }

    /** Une case du tableau ou de son en-tête, avec une marge à gauche et à droite. */
    private static class Cellule extends DefaultTableCellRenderer {
        private final boolean entete;

        Cellule(int alignement, boolean entete) {
            this.entete = entete;
            setHorizontalAlignment(alignement);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valeur, boolean choisi,
                                                       boolean focus, int ligne, int colonne) {
            super.getTableCellRendererComponent(t, valeur, choisi, false, ligne, colonne);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
            if (entete) {
                setFont(Style.GRAS);
                setBackground(Style.GRIS);
                setForeground(Style.TEXTE);
            }
            return this;
        }
    }

    private void dessinerListeVide(Graphics2D g, int largeur, int hauteur) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        boolean rechercheVide = recherche.getText().isBlank();
        String titre = rechercheVide ? "Aucun abonnement enregistré" : "Aucun abonné trouvé";
        String aide = rechercheVide ? "Cliquez sur « Ajouter » pour créer le premier."
                : "Vérifiez le nom ou l’immatriculation, ou videz la recherche.";
        g.setFont(Style.GRAS);
        g.setColor(Style.TEXTE);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(titre, (largeur - fm.stringWidth(titre)) / 2, hauteur / 2 - 8);
        g.setFont(Style.NORMAL);
        g.setColor(Style.TEXTE_GRIS);
        fm = g.getFontMetrics();
        g.drawString(aide, (largeur - fm.stringWidth(aide)) / 2, hauteur / 2 + 16);
    }

    // ---------- Actions ----------

    private void brancherActions() {
        recherche.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { afficher(); }
            @Override public void removeUpdate(DocumentEvent e) { afficher(); }
            @Override public void changedUpdate(DocumentEvent e) { afficher(); }
        });
        table.getSelectionModel().addListSelectionListener(e -> activerBoutons());
        ajouter.addActionListener(e -> ouvrirFormulaire(null));
        modifier.addActionListener(e -> ouvrirFormulaire(selection()));
        renouveler.addActionListener(e -> ouvrirRenouvellement());
    }

    /** Relit la base. À appeler aussi quand le menu affiche cet écran. */
    public final void actualiser() {
        try {
            tous = service.lister();
            afficher();
        } catch (SQLException e) {
            e.printStackTrace(); // détail pour le développeur
            afficherMessage("Impossible de lire les abonnements.", Style.ROUGE);
        }
    }

    private void afficher() {
        List<Abonnement> visibles = service.filtrer(tous, recherche.getText());
        modele.setAbonnements(visibles);
        compteur.setText(visibles.size() + (visibles.size() > 1 ? " abonnements" : " abonnement"));
        activerBoutons();
    }

    /** Tant qu'un formulaire est ouvert, la liste est bloquée : on ne change pas d'abonné. */
    private void activerBoutons() {
        boolean libre = !zone.isVisible();
        boolean choisi = libre && table.getSelectedRow() >= 0;
        table.setEnabled(libre);
        recherche.setEnabled(libre);
        ajouter.setEnabled(libre);
        modifier.setEnabled(choisi);
        renouveler.setEnabled(choisi);
    }

    private Abonnement selection() {
        return modele.getAbonnement(table.getSelectedRow());
    }

    // ---------- Formulaire sous la liste ----------

    private void ouvrirFormulaire(Abonnement aModifier) {
        FormulaireAbonnement formulaire = new FormulaireAbonnement(this, service, aModifier);
        ouvrirPanneau(formulaire);
        formulaire.commencerSaisie();
    }

    private void ouvrirRenouvellement() {
        Abonnement choisi = selection();
        try {
            Abonnement nouveau =
                    service.preparerRenouvellement(choisi.getVehicule(), LocalDate.now());
            ouvrirPanneau(new PanneauRenouvellement(this, service, choisi, nouveau));
        } catch (SaisieException e) {
            afficherMessage(e.getMessage(), Style.ROUGE);
        } catch (SQLException e) {
            signalerEchec(e);
        }
    }

    private void ouvrirPanneau(JPanel panneau) {
        afficherMessage(" ", Style.VERT);
        zone.removeAll();
        zone.add(panneau);
        zone.setVisible(true);
        activerBoutons();
        revalidate();
        repaint();
        // La liste rétrécit : on garde la ligne choisie visible
        SwingUtilities.invokeLater(() ->
                table.scrollRectToVisible(table.getCellRect(table.getSelectedRow(), 0, true)));
    }

    /** Referme le formulaire sans rien enregistrer. */
    void fermerPanneau() {
        zone.removeAll();
        zone.setVisible(false);
        activerBoutons();
        afficherMessage(" ", Style.VERT);
        revalidate();
        repaint();
    }

    /** Appelée après un enregistrement réussi. */
    void terminer(String confirmation) {
        fermerPanneau();
        afficherMessage(confirmation, Style.VERT);
        actualiser();
    }

    /** Le formulaire reste ouvert pour pouvoir réessayer. */
    void signalerEchec(SQLException e) {
        e.printStackTrace(); // détail pour le développeur
        afficherMessage("L’opération a échoué. Aucune donnée n’a été enregistrée.", Style.ROUGE);
    }

    private void afficherMessage(String texte, Color couleur) {
        message.setText(texte);
        message.setForeground(couleur);
    }
}
