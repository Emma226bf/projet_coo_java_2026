package presentation;
import java.awt.*;
import javax.swing.*;

public class AccueilRespo extends JPanel {

    public AccueilRespo() {
        setLayout(new BorderLayout());

        JTabbedPane onglets = new JTabbedPane(SwingConstants.BOTTOM);
        onglets.addTab("Stats", new EcranStats.page());
        onglets.addTab("Historique", new EcranHistorique.page());
        onglets.addTab("Tarifs", new EcranTarifs.page());

        add(onglets, BorderLayout.CENTER);
    }


}