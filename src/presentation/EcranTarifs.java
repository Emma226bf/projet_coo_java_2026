package presentation;

import donnees.TarifDAO;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import metier.Tarif;
import metier.TypeVehicule;

public class EcranTarifs extends JPanel implements ActionListener {
    private final TarifDAO dao = new TarifDAO();
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Engin", "Horaire (FCFA/h)", "Abonnement/mois"}, 0);
    private final JTable table = new JTable(modele);
    private final JComboBox<TypeVehicule> type = new JComboBox<>(TypeVehicule.values());
    private final JRadioButton horaire = new JRadioButton("Horaire", true);
    private final JRadioButton abonnement = new JRadioButton("Abonnement");
    private final JTextField nouveauPrix = new JTextField();
    private final JButton mettreAJour = Style.bouton("Mettre à jour", true);
    private final JButton annuler = Style.bouton("Annuler", false);

    public EcranTarifs() {
        super(new BorderLayout(10, 20));
        setBackground(Style.FOND);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Partie 1 : les tarifs actuels
        table.setDefaultEditor(Object.class, null); // tableau non modifiable
        table.setRowHeight(26);
        JScrollPane defilement = new JScrollPane(table);
        defilement.setPreferredSize(new Dimension(500, 110));
        JPanel haut = new JPanel(new BorderLayout(0, 8));
        haut.setOpaque(false);
        haut.add(Style.label("TARIFS ACTUELS", Style.SOUS_TITRE, Style.TEXTE), BorderLayout.NORTH);
        haut.add(defilement, BorderLayout.CENTER);

        // Partie 2 : la mise à jour d'un tarif
        ButtonGroup groupe = new ButtonGroup(); // une seule case cochée à la fois
        groupe.add(horaire);
        groupe.add(abonnement);
        horaire.setOpaque(false);
        abonnement.setOpaque(false);
        JPanel categorie = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        categorie.setOpaque(false);
        categorie.add(horaire);
        categorie.add(abonnement);

        JPanel champs = new JPanel(new GridLayout(3, 2, 10, 10));
        champs.setOpaque(false);
        champs.add(new JLabel("Type de véhicule :"));
        champs.add(type);
        champs.add(new JLabel("Catégorie :"));
        champs.add(categorie);
        champs.add(new JLabel("Nouveau prix :"));
        champs.add(nouveauPrix);

        mettreAJour.addActionListener(this);
        annuler.addActionListener(this);
        JPanel boutons = new JPanel();
        boutons.setOpaque(false);
        boutons.add(mettreAJour);
        boutons.add(annuler);

        JPanel bas = new JPanel(new BorderLayout(0, 10));
        bas.setOpaque(false);
        bas.add(Style.label("MISE À JOUR D'UN TARIF", Style.SOUS_TITRE, Style.TEXTE), BorderLayout.NORTH);
        bas.add(champs, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.SOUTH);

        add(haut, BorderLayout.NORTH);
        JPanel centre = new JPanel(new BorderLayout());
        centre.setOpaque(false);
        centre.add(bas, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        charger();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == mettreAJour) {
            mettreAJour();
        } else {
            vider();
        }
    }

    // Remplit le tableau avec les tarifs de la base
    private void charger() {
        modele.setRowCount(0);
        try {
            for (TypeVehicule t : TypeVehicule.values()) {
                Tarif tarif = dao.lire(t);
                if (tarif != null) {
                    modele.addRow(new Object[]{t, tarif.getPrixHeure(), tarif.getPrixAbonnement()});
                }
            }
        } catch (SQLException ex) {
            message(ex.getMessage());
        }
    }

    private void mettreAJour() {
        int prix;
        try {
            prix = Integer.parseInt(nouveauPrix.getText().trim());
        } catch (NumberFormatException ex) { // lettres ou case vide
            prix = 0;
        }
        if (prix <= 0) {
            message("Le prix doit être un nombre entier supérieur à zéro.");
            return;
        }
        try {
            TypeVehicule choisi = (TypeVehicule) type.getSelectedItem();
            Tarif tarif = dao.lire(choisi);
            if (tarif == null) {
                tarif = new Tarif(choisi, 0, 0);
            }
            // On change seulement le prix de la catégorie cochée
            if (horaire.isSelected()) {
                tarif.modifierPrix(prix, tarif.getPrixAbonnement());
            } else {
                tarif.modifierPrix(tarif.getPrixHeure(), prix);
            }
            dao.enregistrer(tarif);
            vider();
            charger();
            message("Tarif mis à jour.");
        } catch (SQLException ex) {
            message(ex.getMessage());
        }
    }

    private void vider() {
        type.setSelectedIndex(0);
        horaire.setSelected(true);
        nouveauPrix.setText("");
    }

    private void message(String m) {
        JOptionPane.showMessageDialog(this, m);
    }
}
