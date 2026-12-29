package donnees;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


public final class ConnexionBD {
    private static final String FICHIER = "BaseDeDonnées/parkingdb.db";

    private ConnexionBD() { }

    public static Connection getConnexion() throws SQLException {
        // Sans ce contrôle, SQLite créerait une base vide au mauvais endroit
        if (!new File(FICHIER).exists()) {
            throw new SQLException("Base introuvable : " + new File(FICHIER).getAbsolutePath());
        }
        Connection connexion = DriverManager.getConnection("jdbc:sqlite:" + FICHIER);
        try (Statement st = connexion.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON"); // SQLite ne vérifie pas les liens sans cela
        } catch (SQLException e) {
            connexion.close();
            throw e;
        }
        return connexion;
    }
}
