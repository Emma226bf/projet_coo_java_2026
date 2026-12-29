import java.sql.*;

public class RequeteTarif {

    public static void executer(String choix) {
        try (Connection cx = Connexiondb.ouvrir()) {
            String sql;
            PreparedStatement ps;

            switch (choix) {
                case "ajouter":
                    sql = "INSERT INTO tarif (typeVehicule, prixHeure, prixAbonnement) VALUES ('VOITURE', 200, 6000)";
                    ps = cx.prepareStatement(sql);
                    ps.executeUpdate();
                    System.out.println("Tarif ajouté !");
                    break;

                case "lister":
                    sql = "SELECT * FROM tarif";
                    ps = cx.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        System.out.println(rs.getString("typeVehicule")
                                + " : " + rs.getInt("prixHeure") + " FCFA/h, "
                                + rs.getInt("prixAbonnement") + " FCFA/mois");
                    }
                    break;

                case "modifier":
                    sql = "UPDATE tarif SET prixHeure = 250, prixAbonnement = 7000 WHERE typeVehicule = 'VOITURE'";
                    ps = cx.prepareStatement(sql);
                    ps.executeUpdate();
                    System.out.println("Tarif modifié !");
                    break;
            }
        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        executer("modifier"); // ou "ajouter", ou "lister"
    }
}