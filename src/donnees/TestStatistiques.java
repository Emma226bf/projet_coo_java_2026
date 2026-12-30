package donnees;

import java.sql.*;
import metier.TypeVehicule;

// Ajoute quelques données d'essai, puis teste StatistiquesDAO
public class TestStatistiques {
    public static void main(String[] args) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion(); Statement st = c.createStatement()) {
            st.executeUpdate("INSERT OR IGNORE INTO proprietaire VALUES ('70000000', 'Sawadogo', 'Awa')");
            st.executeUpdate("INSERT OR IGNORE INTO vehicule VALUES ('11AA1234', 'MOTO', '70000000')");
            st.executeUpdate("INSERT OR IGNORE INTO abonnement VALUES (901, '2026-12-30', '2027-01-30', 10000, '11AA1234')");
            st.executeUpdate("INSERT OR IGNORE INTO vehicule VALUES ('33CC9012', 'CAMION', NULL)");
            st.executeUpdate("INSERT OR IGNORE INTO ticket VALUES (903, '2026-12-30 14:00:00', '2026-12-30 15:30:00', 800, '33CC9012', 'C01', 'agent1')");
        }

        StatistiquesDAO dao = new StatistiquesDAO();
        System.out.println("Places voiture : " + dao.compterPlaces(TypeVehicule.VOITURE)
                + ", occupées : " + dao.compterPlacesOccupees(TypeVehicule.VOITURE));
        System.out.println("Abonnés moto : " + dao.compterAbonnes(TypeVehicule.MOTO));
        System.out.println("Recettes du 30 décembre : " + dao.calculerRecettes("2026-12-30"));
        System.out.println("Recettes de décembre : " + dao.calculerRecettes("2026-12"));
        for (Object[] ligne : dao.listerParJour()) {
            System.out.println(ligne[0] + " | " + ligne[1] + " FCFA | motos " + ligne[2]
                    + " | voitures " + ligne[3] + " | camions " + ligne[4]);
        }
    }
}