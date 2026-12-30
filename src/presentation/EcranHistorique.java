package presentation;

import donnees.HistoriqueDAO;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import metier.ServiceAbonnement;
import metier.Ticket;

public class EcranHistorique extends JPanel {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final HistoriqueDAO dao = new HistoriqueDAO();

    // Ce que l'agent remplit
    private final JTextField txtImmatriculation = new JTextField(15);
    private final JButton btnRechercher = Style.bouton("Rechercher", true);

    // Ce que l'écran affiche
    private final JLabel lblMessage = Style.label(" ", Style.GRAS, Style.ROUGE);
    private final String[] colonnes = {"Ticket", "Type", "Place", "Entrée", "Sortie", "Montant"};
    private final DefaultTableModel modele = new DefaultTableModel(colonnes, 0);
    private final JTable tableau = new JTable(modele);

    public EcranHistorique() {
        setBackground(Style.FOND);
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel recherche = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        recherche.setOpaque(false);
        recherche.add(Style.label("Immatriculation", Style.GRAS, Style.TEXTE));
        recherche.add(txtImmatriculation);
        recherche.add(btnRechercher);

        JPanel haut = new JPanel(new GridLayout(3, 1, 0, 8));
        haut.setOpaque(false);
        haut.add(Style.label("Historique d'un véhicule", Style.TITRE, Style.TEXTE));
        haut.add(recherche);
        haut.add(lblMessage);

        tableau.setRowHeight(28);
        tableau.setDefaultEditor(Object.class, null);

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(tableau), BorderLayout.CENTER);

        btnRechercher.addActionListener(e -> rechercher());
        txtImmatriculation.addActionListener(e -> rechercher());
    }

    // Lit la case, demande les tickets au DAO et les affiche
    private void rechercher() {
        modele.setRowCount(0);
        lblMessage.setText(" ");
        String immatriculation = ServiceAbonnement.nettoyerImmatriculation(txtImmatriculation.getText());
        if (immatriculation.isEmpty()) {
            lblMessage.setText("Saisissez une immatriculation.");
            return;
        }
        try {
            List<Ticket> tickets = dao.rechercher(immatriculation);
            if (tickets.isEmpty()) {
                lblMessage.setText("Aucun stationnement trouvé.");
            }
            for (Ticket ticket : tickets) {
                ajouterLigne(ticket);
            }
        } catch (SQLException e) {
            lblMessage.setText("Impossible de lire l'historique. Réessayez.");
        }
    }

    // Ajoute un ticket dans le tableau
    private void ajouterLigne(Ticket ticket) {
        String sortie = "En cours";
        String montant = "";
        if (!ticket.estEnCours()) {
            sortie = ticket.getDateHeureSortie().format(FORMAT);
            montant = Style.montant(ticket.getMontant());
        }
        modele.addRow(new Object[] {ticket.getNumero(), ticket.getVehicule().getType(),
                ticket.getPlace().getNumero(), ticket.getDateHeureEntree().format(FORMAT), sortie, montant});
    }
}