package donnees;

import java.sql.*;
import java.util.List;
import metier.Ticket;

// Ajoute des tickets d'essai, puis teste HistoriqueDAO
public class TestHistorique {
    public static void main(String[] args) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion(); Statement st = c.createStatement()) {
            st.executeUpdate("INSERT OR IGNORE INTO vehicule VALUES ('22BB5678', 'VOITURE', NULL)");
            st.executeUpdate("INSERT OR IGNORE INTO ticket VALUES (901, '2026-12-28 08:30:00', '2026-12-28 10:10:00', 400, '22BB5678', 'V01', 'agent1')");
            st.executeUpdate("INSERT OR IGNORE INTO ticket VALUES (902, '2026-12-30 09:00:00', NULL, NULL, '22BB5678', 'V02', 'agent1')");
            st.executeUpdate("UPDATE place SET occupee = 1 WHERE numero = 'V02'");
        }

        HistoriqueDAO dao = new HistoriqueDAO();
        List<Ticket> tickets = dao.rechercher("22BB5678");
        System.out.println("Nombre de passages : " + tickets.size());
        for (Ticket t : tickets) {
            System.out.println("Ticket " + t.getNumero() + ", place " + t.getPlace().getNumero()
                    + ", en cours : " + t.estEnCours() + ", montant : " + t.getMontant());
        }
    }
}