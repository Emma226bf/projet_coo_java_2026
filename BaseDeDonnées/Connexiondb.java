;
import java.io.File;
import java.sql.*;

public class Connexiondb {


    public static void main(String [] args) {
        String chemin = "parkingdb.db";
        File fichier = new File(chemin);
        if (!fichier.exists()) {
            System.out.println("Le fichier de base de données n'existe pas.");
            return;
        }
        try(Connection cx = DriverManager.getConnection("jdbc:sqlite:" + chemin)) {
            System.out.println("Connexion à la base de données réussie !");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static Connection ouvrir() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:parkingdb.db");
    }
}
