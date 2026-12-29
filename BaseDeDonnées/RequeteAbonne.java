import java.sql.*;

public class RequeteAbonne {

    public static void executer(String choix) {
        try (Connection cx = Connexiondb.ouvrir()) {
            String sql;
            PreparedStatement ps;

            switch (choix) {
                case "ajouter":
                    sql = "INSERT INTO abonnement (dateFin, montant, immatriculation) VALUES('2027-01-28', 1000000, '11AA1234')";
                    ps = cx.prepareStatement(sql);
                    ps.executeUpdate();
                    System.out.println("Abonné ajouté !");
                    break;

                case "lister":
                    sql = "SELECT * FROM abonnement";
                    ps = cx.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        System.out.println(rs.getString("immatriculation")
                                + " - " + rs.getString("dateFin"));
                    }
                    break;

                case "supprimer":
                    sql = "DELETE FROM abonnement WHERE immatriculation = '11AA1234'";
                    ps = cx.prepareStatement(sql);
                    ps.executeUpdate();
                    System.out.println("Abonné supprimé !");
                    break;
            }
        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        executer("lister"); // ou "ajouter", ou "supprimer"
    }
}