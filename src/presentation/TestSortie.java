package presentation;
//ibrahim
import javax.swing.*;

public class TestSortie {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame fenetre = new JFrame("Gestion de parking");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setContentPane(new EcranSortie());
            fenetre.setSize(700, 600);
            fenetre.setVisible(true);
        });
    }
}
