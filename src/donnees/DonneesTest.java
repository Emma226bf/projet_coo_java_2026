// Ibrahim
package donnees;

import java.sql.*;

public class DonneesTest {
    public static void main(String[] args) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion(); Statement st = c.createStatement()) {
            st.executeUpdate("INSERT OR IGNORE INTO tarif VALUES ('MOTO', 100, 10000), ('VOITURE', 200, 25000), ('CAMION', 400, 0)");
            st.executeUpdate("INSERT OR IGNORE INTO place VALUES ('M01', 'M', 'MOTO', 0), ('M02', 'M', 'MOTO', 0), ('V01', 'V', 'VOITURE', 0), ('V02', 'V', 'VOITURE', 0), ('C01', 'C', 'CAMION', 0)");
            st.executeUpdate("INSERT OR IGNORE INTO utilisateur VALUES ('agent1', '1234', 'AGENT'), ('chef1', '1234', 'RESPONSABLE')");
            System.out.println("Donnees de test ajoutees");
        }
    }
}