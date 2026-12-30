package presentation;

import donnees.PlaceDAO;
import metier.Place;
import metier.TypeVehicule;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class EcranPlaces extends JPanel implements ActionListener {
    private final DefaultTableModel modele =
            new DefaultTableModel(new String[]{"N°", "Zone", "Type admis", "État"}, 0);
    private final PlaceDAO dao = new PlaceDAO();
    private final JTable table = new JTable(modele);
    private final JTextField recherche = new JTextField(15);
    private final JTextField numero = new JTextField(10);
    private final JTextField zone = new JTextField(10);
    private final JComboBox<TypeVehicule> type = new JComboBox<>(TypeVehicule.values());

    private final JButton chercher = Style.bouton("Rechercher", true);
    private final JButton ajouter = Style.bouton("Ajouter", true);
    private final JButton modifier = Style.bouton("Modifier", false);
    private final JButton supprimer = Style.bouton("Supprimer", false);
    private final JButton annuler = Style.bouton("Annuler", false);

    public EcranPlaces() {
        super(new BorderLayout(10, 10));
        setBackground(Style.FOND);
        supprimer.setForeground(Style.ROUGE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel haut = new JPanel();
        haut.add(new JLabel("Recherche (n° ou zone) :"));
        haut.add(recherche);
        chercher.addActionListener(this);
        recherche.addActionListener(this);
        haut.add(chercher);

        JPanel champs = new JPanel();
        champs.add(new JLabel("Numéro :"));
        champs.add(numero);
        champs.add(new JLabel("Zone :"));
        champs.add(zone);
        champs.add(new JLabel("Type admis :"));
        champs.add(type);

        ajouter.addActionListener(this);
        modifier.addActionListener(this);
        supprimer.addActionListener(this);
        annuler.addActionListener(this);
        JPanel boutons = new JPanel();
        for (JButton b : new JButton[]{ajouter, modifier, supprimer, annuler}) boutons.add(b);

        JPanel bas = new JPanel(new GridLayout(2, 1));
        bas.add(champs);
        bas.add(boutons);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.setDefaultEditor(Object.class, null); // tableau non modifiable
        table.addMouseListener(new ClicTableau());

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        charger();
    }

    // Appelée à chaque clic sur un bouton
    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == ajouter) {
            ajouter();
        } else if (source == modifier) {
            modifier();
        } else if (source == supprimer) {
            supprimer();
        } else if (source == annuler) {
            vider();
        } else {
            charger();
        }
    }

    // Recopie la ligne cliquée dans le formulaire
    private class ClicTableau extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            int ligne = table.getSelectedRow();
            if (ligne < 0) return;
            numero.setText(modele.getValueAt(ligne, 0).toString());
            zone.setText(modele.getValueAt(ligne, 1).toString());
            type.setSelectedItem(modele.getValueAt(ligne, 2));
            numero.setEditable(false);
        }
    }

    private void charger() {
        modele.setRowCount(0);
        try {
            for (Place place : dao.rechercher(recherche.getText().trim())) {
                String etat = place.estLibre() ? "Libre" : "Occupée";
                modele.addRow(new Object[]{place.getNumero(), place.getZone(), place.getTypeAdmis(), etat});
            }
        } catch (SQLException ex) {
            message(ex.getMessage());
        }
    }

    private boolean champsRemplis() {
        if (numero.getText().isBlank() || zone.getText().isBlank()) {
            message("Remplissez le numéro et la zone.");
            return false;
        }
        return true;
    }

    // Crée un objet Place à partir du formulaire
    private Place lireFormulaire() {
        return new Place(numero.getText().trim().toUpperCase(), zone.getText().trim(),
                (TypeVehicule) type.getSelectedItem(), false);
    }

    private void ajouter() {
        if (!champsRemplis()) return;
        if (!numero.isEditable()) {
            message("Cliquez sur Annuler avant d'ajouter.");
            return;
        }
        try {
            terminer(dao.ajouter(lireFormulaire()), "Ce numéro existe déjà.");
        } catch (SQLException ex) {
            message(ex.getMessage());
        }
    }

    private void modifier() {
        if (table.getSelectedRow() < 0) {
            message("Sélectionnez une place.");
            return;
        }
        if (!champsRemplis()) return;
        try {
            terminer(dao.modifier(lireFormulaire()), "Impossible de changer le type d'une place occupée.");
        } catch (SQLException ex) {
            message(ex.getMessage());
        }
    }

    private void supprimer() {
        if (table.getSelectedRow() < 0) {
            message("Sélectionnez une place.");
            return;
        }
        int choix = JOptionPane.showConfirmDialog(this, "Supprimer la place " + numero.getText() + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) return;
        try {
            terminer(dao.supprimer(numero.getText()), "Une place occupée ne peut pas être supprimée.");
        } catch (SQLException ex) {
            // La base refuse aussi de supprimer une place qui a déjà des tickets
            message("Suppression impossible : cette place a peut-être un historique de tickets.");
        }
    }

    private void terminer(boolean reussi, String refus) {
        if (reussi) {
            vider();
            charger();
        } else {
            message(refus);
        }
    }

    private void vider() {
        table.clearSelection();
        numero.setText("");
        zone.setText("");
        numero.setEditable(true);
    }

    private void message(String m) { JOptionPane.showMessageDialog(this, m); }
}
