package presentation;
import metier.Agent;
import java.awt.*;
import javax.swing.*;
import requettes.RequeteDeVerification;

public class Accueil {

    public static void main(String[] args) {
        JFrame fenetre = new JFrame("Parking");

        // le panneau de connexion et ses champs
        JPanel connexion = new JPanel(new GridLayout(5, 1, 5, 5));
        JTextField champNumero = new JTextField();
        JPasswordField champMotDePasse = new JPasswordField();
        JButton bouton = new JButton("Se connecter");

        connexion.add(new JLabel("Numéro"));
        connexion.add(champNumero);
        connexion.add(new JLabel("Mot de passe"));
        connexion.add(champMotDePasse);
        connexion.add(bouton);

        bouton.addActionListener(e -> {
            // les valeurs récupérées
            String numero = champNumero.getText().trim();
            String motDePasse = new String(champMotDePasse.getPassword());

            // la requête
            String role = RequeteDeVerification.verifier(numero, motDePasse);

            if (role == null) {
                JOptionPane.showMessageDialog(fenetre, "Numéro ou mot de passe incorrect.");
                return;
            }

            if (role.equals("RESPONSABLE")) {
                fenetre.setContentPane(accueilResponsable());
            } else {
                fenetre.setContentPane(accueilAgent(new Agent(numero, motDePasse)));
            }
            fenetre.revalidate();
        });

        fenetre.add(connexion);
        fenetre.setSize(500, 350);
        fenetre.setLocationRelativeTo(null);
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setVisible(true);
    }

    private static JPanel accueilResponsable() {
        return new AccueilRespo();
    }

    private static JPanel accueilAgent(Agent agent) {
        return new AccueilAgent(agent);
    }
}