package presentation;
import java.awt.*;
import javax.swing.*;

public class AccueilRespo extends JPanel {

    public AccueilRespo() {
        setLayout(new BorderLayout());

        JTabbedPane onglets = new JTabbedPane(SwingConstants.BOTTOM);
        onglets.addTab("Stats", new EcranStatistiques());
        onglets.addTab("Historique", new EcranHistorique());
        onglets.addTab("Places", new EcranPlaces());
        onglets.addTab("Tarifs", new EcranTarifs());

        add(onglets, BorderLayout.CENTER);
    }


}
