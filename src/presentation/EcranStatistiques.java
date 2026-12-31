package presentation;

import donnees.StatistiquesDAO;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import metier.TypeVehicule;

public class EcranStatistiques extends JPanel {
    private final StatistiquesDAO dao = new StatistiquesDAO();

    // Ce que le responsable choisit
    private final JRadioButton radAujourdhui = new JRadioButton("Aujourd'hui", true);
    private final JRadioButton radMois = new JRadioButton("Mois en cours");
    private final JButton btnActualiser = Style.bouton("Actualiser", true);

    // Ce que l'écran affiche
    private final JLabel lblTaux = Style.label(" ", Style.NORMAL, Style.TEXTE);
    private final JLabel lblAbonnes = Style.label(" ", Style.NORMAL, Style.TEXTE);
    private final JLabel lblRecettes = Style.label(" ", Style.SOUS_TITRE, Style.BLEU);
    private final JLabel lblMessage = Style.label(" ", Style.GRAS, Style.ROUGE);
    private final DefaultTableModel modelePlaces = new DefaultTableModel(
            new String[] {"Type", "Disponibles", "Occupées", "Total"}, 0);
    private final DefaultTableModel modeleJours = new DefaultTableModel(
            new String[] {"Date", "Recettes", "Motos", "Voitures", "Camions"}, 0);

    public EcranStatistiques() {
        setBackground(Style.FOND);
        setLayout(new GridLayout(2, 1, 0, 16));
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        // Un seul bouton rond peut être choisi à la fois
        ButtonGroup groupe = new ButtonGroup();
        groupe.add(radAujourdhui);
        groupe.add(radMois);
        radAujourdhui.setOpaque(false);
        radMois.setOpaque(false);

        JPanel recettes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        recettes.setOpaque(false);
        recettes.add(Style.label("Recettes :", Style.GRAS, Style.TEXTE));
        recettes.add(radAujourdhui);
        recettes.add(radMois);
        recettes.add(lblRecettes);
        recettes.add(btnActualiser);

        JPanel chiffres = new JPanel(new GridLayout(4, 1, 0, 4));
        chiffres.setOpaque(false);
        chiffres.add(lblTaux);
        chiffres.add(lblAbonnes);
        chiffres.add(recettes);
        chiffres.add(lblMessage);

        JPanel haut = new JPanel(new BorderLayout(0, 10));
        haut.setOpaque(false);
        haut.add(Style.label("Statistiques : état des places", Style.TITRE, Style.TEXTE), BorderLayout.NORTH);
        haut.add(creerTableau(modelePlaces), BorderLayout.CENTER);
        haut.add(chiffres, BorderLayout.SOUTH);

        JPanel bas = new JPanel(new BorderLayout(0, 10));
        bas.setOpaque(false);
        bas.add(Style.label("Par jour", Style.TITRE, Style.TEXTE), BorderLayout.NORTH);
        bas.add(creerTableau(modeleJours), BorderLayout.CENTER);

        add(haut);
        add(bas);

        radAujourdhui.addActionListener(e -> actualiser());
        radMois.addActionListener(e -> actualiser());
        btnActualiser.addActionListener(e -> actualiser());
        actualiser();
    }

    private JScrollPane creerTableau(DefaultTableModel modele) {
        JTable tableau = new JTable(modele);
        tableau.setRowHeight(22);
        tableau.setDefaultEditor(Object.class, null);
        return new JScrollPane(tableau);
    }

    // Relit tous les chiffres dans la base
    private void actualiser() {
        try {
            afficherPlaces();
            afficherAbonnes();
            afficherRecettes();
            afficherJours();
            lblMessage.setText(" ");
        } catch (SQLException e) {
            lblMessage.setText("Impossible de lire les statistiques. Réessayez.");
        }
    }

    private void afficherPlaces() throws SQLException {
        modelePlaces.setRowCount(0);
        int totalPlaces = 0;
        int totalOccupees = 0;
        for (TypeVehicule type : TypeVehicule.values()) {
            int total = dao.compterPlaces(type);
            int occupees = dao.compterPlacesOccupees(type);
            modelePlaces.addRow(new Object[] {type, total - occupees, occupees, total});
            totalPlaces = totalPlaces + total;
            totalOccupees = totalOccupees + occupees;
        }
        long taux = 0;
        if (totalPlaces > 0) {
            taux = Math.round(totalOccupees * 100.0 / totalPlaces);
        }
        lblTaux.setText("Taux d'occupation : " + taux + " %");
    }

    private void afficherAbonnes() throws SQLException {
        int motos = dao.compterAbonnes(TypeVehicule.MOTO);
        int voitures = dao.compterAbonnes(TypeVehicule.VOITURE);
                int camions = dao.compterAbonnes(TypeVehicule.CAMION);
        lblAbonnes.setText("Abonnés valides : Moto " + motos + "   Voiture " + voitures
                + "   Camion " + camions + "   Total " + (motos + voitures + camions));
    }

    private void afficherRecettes() throws SQLException {
        String periode = LocalDate.now().toString();
        if (radMois.isSelected()) {
            periode = periode.substring(0, 7);
        }
        lblRecettes.setText(Style.montant(dao.calculerRecettes(periode)));
    }

    private void afficherJours() throws SQLException {
        modeleJours.setRowCount(0);
        for (Object[] ligne : dao.listerParJour()) {
            modeleJours.addRow(ligne);
        }
    }
}