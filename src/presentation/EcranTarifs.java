package presentation;

import donnees.TarifDAO;
import metier.Tarif;
import metier.TypeVehicule;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.*;

public class EcranTarifs extends JPanel implements ActionListener {
    private final TarifDAO dao = new TarifDAO();
    private final TypeVehicule[] types = TypeVehicule.values();
    private final JTextField[][] prix = new JTextField[types.length][2];

    private final JButton enregistrer = Style.bouton("Enregistrer", true);
    private final JButton annuler = Style.bouton("Annuler", false);

    private final JRadioButton horaire = new JRadioButton("Horaire", true);
    private final JRadioButton abonnement = new JRadioButton("Abonnement");

    public EcranTarifs() {
        super(new BorderLayout(10, 10));
        setBackground(Style.FOND);
        JPanel grille = new JPanel(new GridLayout(types.length + 1, 3, 10, 10));
        grille.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        for (String titre : new String[]{"Type", "Prix par heure (FCFA)", "Abonnement/mois (FCFA)"})
            grille.add(new JLabel(titre));
        for (int i = 0; i < types.length; i++) {
            grille.add(new JLabel(types[i].name()));
            for (int j = 0; j < 2; j++) grille.add(prix[i][j] = new JTextField());
        }
        enregistrer.addActionListener(this);
        annuler.addActionListener(this);
        JPanel boutons = new JPanel();
        boutons.add(enregistrer);
        boutons.add(annuler);
        ButtonGroup groupe = new ButtonGroup(); // une seule case cochée à la fois
        groupe.add(horaire);
        groupe.add(abonnement);
        horaire.addActionListener(this);
        abonnement.addActionListener(this);
        JPanel categorie = new JPanel();
        categorie.add(new JLabel("Catégorie à modifier :"));
        categorie.add(horaire);
        categorie.add(abonnement);

        add(categorie, BorderLayout.NORTH);
        add(grille, BorderLayout.CENTER);
        add(boutons, BorderLayout.SOUTH);
        charger();
        activerColonne();
    }

    // Seule la colonne de la catégorie cochée est modifiable
    private void activerColonne() {
        for (int i = 0; i < types.length; i++) {
            prix[i][0].setEnabled(horaire.isSelected());
            prix[i][1].setEnabled(abonnement.isSelected());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == enregistrer) {
            enregistrer();
        } else {
            charger(); // annule les saisies non enregistrées
            activerColonne();
        }
    }

    private void charger() {
        try {
            for (int i = 0; i < types.length; i++) {
                Tarif tarif = dao.lire(types[i]);
                if (tarif != null) {
                    prix[i][0].setText(String.valueOf(tarif.getPrixHeure()));
                    prix[i][1].setText(String.valueOf(tarif.getPrixAbonnement()));
                }
            }
        } catch (SQLException ex) {
            message(ex.getMessage());
        }
    }

    private void enregistrer() {
        Tarif[] tarifs = new Tarif[types.length];
        try {
            for (int i = 0; i < types.length; i++) {
                int heure = Integer.parseInt(prix[i][0].getText().trim());
                int abonnement = Integer.parseInt(prix[i][1].getText().trim());
                if (heure <= 0 || abonnement <= 0) {
                    throw new NumberFormatException();
                }
                tarifs[i] = new Tarif(types[i], heure, abonnement);
            }
        } catch (NumberFormatException ex) { // lettres, case vide ou prix <= 0
            message("Chaque prix doit être un nombre entier supérieur à zéro.");
            return;
        }
        try {
            for (Tarif tarif : tarifs) {
                dao.enregistrer(tarif);
            }
            message("Tarifs enregistrés.");
        } catch (SQLException ex) {
            message(ex.getMessage());
        }
    }

    private void message(String m) { JOptionPane.showMessageDialog(this, m); }
}
