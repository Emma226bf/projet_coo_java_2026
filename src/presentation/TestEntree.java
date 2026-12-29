package presentation;
// ibrahim
import javax.swing.*;
import metier.Agent;

public class TestEntree {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame fenetre = new JFrame("Gestion de parking");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setContentPane(new EcranEntree(new Agent("agent1", "1234")));
            fenetre.setSize(700, 500);
            fenetre.setVisible(true);
        });
    }
}
