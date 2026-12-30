package presentation;

import javax.swing.JFrame;

// Ouvre l'écran Statistiques tout seul, pour l'essayer
public class TestEcranStatistiques {
    public static void main(String[] args) {
        JFrame fenetre = new JFrame("Test : Statistiques");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setContentPane(new EcranStatistiques());
        fenetre.setSize(900, 700);
        fenetre.setLocationRelativeTo(null);
        fenetre.setVisible(true);
    }
}