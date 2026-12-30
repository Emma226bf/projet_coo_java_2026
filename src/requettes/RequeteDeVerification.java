package requettes;

import donnees.ConnexionBD;
import java.sql.*;

public class RequeteDeVerification {

    public static String verifier(String numero, String motDePasse) {
        try (Connection cx = ConnexionBD.getConnexion()) {
            PreparedStatement ps = cx.prepareStatement(
                "SELECT typeUtilisateur FROM utilisateur WHERE identifiant = ? AND motDePasse = ?");
            ps.setString(1, numero);
            ps.setString(2, motDePasse);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("typeUtilisateur");
            }
        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
        return null;
    }
}