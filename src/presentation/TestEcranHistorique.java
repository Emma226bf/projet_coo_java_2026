package presentation;

import javax.swing.JFrame;

// Ouvre l'écran Historique tout seul, pour l'essayer
public class TestEcranHistorique {
    public static void main(String[] args) {
        JFrame fenetre = new JFrame("Test : Historique");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setContentPane(new EcranHistorique());
        fenetre.setSize(900, 500);
        fenetre.setLocationRelativeTo(null);
        fenetre.setVisible(true);
    }
}