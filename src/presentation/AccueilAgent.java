package presentation;

import java.awt.*;
import javax.swing.*;
import metier.Agent;

public class AccueilAgent extends JPanel {

    public AccueilAgent(Agent agent) {
        setLayout(new BorderLayout());

        JTabbedPane onglets = new JTabbedPane(SwingConstants.BOTTOM);
        onglets.addTab("Entrée", new EcranEntree(agent));
        onglets.addTab("Sortie", new EcranSortie());
        onglets.addTab("Abonnement", new EcranAbonnes());

        add(onglets, BorderLayout.CENTER);
    }
}