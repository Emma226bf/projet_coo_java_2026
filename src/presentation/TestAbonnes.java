package presentation;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** PROVISOIRE : ouvre l'écran seul, en attendant la fenêtre principale du membre 1. */
public class TestAbonnes {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame fenetre = new JFrame("Gestion de parking");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setContentPane(new EcranAbonnes());
            fenetre.setSize(1000, 700);
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        });
    }
}
