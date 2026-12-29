package presentation;
// ibrahim

import donnees.TicketDAO;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import metier.*;

public class EcranSortie extends JPanel {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // 1. Ce que l'agent remplit
    private final JTextField txtRecherche = new JTextField(20);
    private final JButton btnRechercher = Style.bouton("Rechercher", true);
    private final JButton btnValider = Style.bouton("Valider la sortie", true);
    private final JButton btnAnnuler = Style.bouton("Annuler", false);

    // 2. Ce que le programme affiche
    private final JLabel lblVehicule = Style.label("…", Style.NORMAL, Style.TEXTE);
    private final JLabel lblPlace = Style.label("…", Style.NORMAL, Style.TEXTE);
    private final JLabel lblDateEntree = Style.label("…", Style.NORMAL, Style.TEXTE);
    private final JLabel lblDateSortie = Style.label("…", Style.NORMAL, Style.TEXTE);
    private final JLabel lblDuree = Style.label("…", Style.NORMAL, Style.TEXTE);
    private final JLabel lblStatut = Style.label("…", Style.NORMAL, Style.TEXTE);
    private final JLabel lblMontant = Style.label("…", Style.TITRE, Style.BLEU);
    private final JLabel lblMessage = Style.label(" ", Style.GRAS, Style.ROUGE);

    // 3. Ce dont l'écran a besoin pour travailler
    private final TicketDAO dao = new TicketDAO();
    private Ticket ticket; // le ticket trouvé, ou null

    public EcranSortie() {
        setBackground(Style.FOND);
        setLayout(new FlowLayout(FlowLayout.LEFT, 24, 20));
        add(creerFormulaire());

        btnRechercher.addActionListener(e -> rechercher());
        txtRecherche.addActionListener(e -> rechercher()); // touche Entrée
        btnValider.addActionListener(e -> valider());
        btnAnnuler.addActionListener(e -> {
            txtRecherche.setText("");
            viderResultat();
            afficherMessage(" ", Style.ROUGE);
        });
        viderResultat();
    }

    // Place les éléments dans la fenêtre, de haut en bas
    private JPanel creerFormulaire() {
        JPanel recherche = new JPanel(new BorderLayout(12, 6));
        recherche.setOpaque(false);
        recherche.add(Style.label("N° ticket ou immatriculation", Style.GRAS, Style.TEXTE), BorderLayout.NORTH);
        recherche.add(txtRecherche, BorderLayout.CENTER);
        recherche.add(btnRechercher, BorderLayout.EAST);

        JPanel infos = new JPanel(new GridLayout(0, 2, 12, 12));
        infos.setOpaque(false);
        ajouterLigne(infos, "Véhicule", lblVehicule);
        ajouterLigne(infos, "Place", lblPlace);
        ajouterLigne(infos, "Entrée", lblDateEntree);
        ajouterLigne(infos, "Sortie", lblDateSortie);
        ajouterLigne(infos, "Durée à payer", lblDuree);
        ajouterLigne(infos, "Statut", lblStatut);
        ajouterLigne(infos, "Montant à payer", lblMontant);

        JPanel bas = new JPanel(new GridLayout(0, 2, 12, 12));
        bas.setOpaque(false);
        bas.add(btnValider);
        bas.add(btnAnnuler);

        JPanel tout = new JPanel();
        tout.setOpaque(false);
        tout.setLayout(new BoxLayout(tout, BoxLayout.Y_AXIS));
        JComponent[] blocs = {Style.label("Sortie d'un véhicule", Style.TITRE, Style.TEXTE), recherche, infos, bas, lblMessage};
        for (JComponent bloc : blocs) {
            bloc.setAlignmentX(LEFT_ALIGNMENT);
            tout.add(bloc);
            tout.add(Box.createVerticalStrut(18));
        }
        return tout;
    }

    private void ajouterLigne(JPanel panneau, String titre, JLabel valeur) {
        panneau.add(Style.label(titre, Style.GRAS, Style.TEXTE));
        panneau.add(valeur);
    }

    // Cherche le ticket, calcule le montant et affiche tout
    private void rechercher() {
        viderResultat();
        String recherche = ServiceAbonnement.nettoyerImmatriculation(txtRecherche.getText());
        if (recherche.isEmpty()) {
            afficherMessage("Saisissez un numéro de ticket ou une immatriculation.", Style.ROUGE);
            return;
        }
        try {
            Ticket trouve = dao.chercherTicketEnCours(recherche);
            if (trouve == null) {
                afficherMessage("Aucun véhicule garé trouvé.", Style.ROUGE);
                return;
            }
            Vehicule vehicule = trouve.getVehicule();
            Tarif tarif = dao.lireTarif(vehicule.getType());
            if (tarif == null) {
                afficherMessage("Aucun tarif enregistré pour ce type de véhicule.", Style.ROUGE);
                return;
            }
            LocalDateTime sortie = LocalDateTime.now();
            boolean abonne = dao.estAbonne(vehicule.getImmatriculation(), sortie.toLocalDate());
            trouve.setDateHeureSortie(sortie);
            trouve.setMontant(trouve.calculerMontant(tarif, abonne));
            ticket = trouve;

            lblVehicule.setText(vehicule.getImmatriculation() + " (" + vehicule.getType() + ")");
            lblPlace.setText(ticket.getPlace().getNumero());
            lblDateEntree.setText(ticket.getDateHeureEntree().format(FORMAT));
            lblDateSortie.setText(sortie.format(FORMAT));
            lblDuree.setText(ticket.calculerDureeHeures() + " h");
            lblStatut.setText(abonne ? "Abonné" : "Non abonné");
            lblMontant.setText(Style.montant(ticket.getMontant()));
            btnValider.setEnabled(true);
            afficherMessage(" ", Style.ROUGE);
        } catch (SQLException e) {
            afficherMessage("Impossible de lire le ticket. Réessayez.", Style.ROUGE);
        }
    }

    // Enregistre la sortie et libère la place
    private void valider() {
        try {
            dao.enregistrerSortie(ticket);
            String confirmation = "Sortie enregistrée. Place " + ticket.getPlace().getNumero()
                    + " libérée. Montant : " + Style.montant(ticket.getMontant());
            txtRecherche.setText("");
            viderResultat();
            afficherMessage(confirmation, Style.VERT);
        } catch (SQLException e) {
            afficherMessage("La sortie n'a pas été enregistrée. Réessayez.", Style.ROUGE);
        }
    }

    private void viderResultat() {
        ticket = null;
        btnValider.setEnabled(false);
        for (JLabel label : new JLabel[] {lblVehicule, lblPlace, lblDateEntree, lblDateSortie, lblDuree, lblStatut, lblMontant}) {
            label.setText("…");
        }
    }

    private void afficherMessage(String texte, Color couleur) {
        lblMessage.setText(texte);
        lblMessage.setForeground(couleur);
    }
}
