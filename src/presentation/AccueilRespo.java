package presentation;
import java.awt.*;
import javax.swing.*;

public class AccueilRespo extends JPanel {

    public AccueilRespo() {
        setLayout(new BorderLayout());

        JTabbedPane onglets = new JTabbedPane(SwingConstants.BOTTOM);
        // À réactiver quand EcranStats et EcranHistorique existeront
        // onglets.addTab("Stats", new EcranStats.page());
        // onglets.addTab("Historique", new EcranHistorique.page());
        onglets.addTab("Places", new EcranPlaces());
        onglets.addTab("Tarifs", new EcranTarifs());

        add(onglets, BorderLayout.CENTER);
    }


}