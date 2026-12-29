import java.sql.*;

public class RequeteHistorique {

    public static void executer(String choix, String immat) {
        try (Connection cx = Connexiondb.ouvrir()) {
            String sql;
            PreparedStatement ps;
            ResultSet rs;

            switch (choix) {
                case "recettes":
                    // tickets payés à la sortie + abonnements
                    sql = "SELECT jour, SUM(montant) AS total FROM ("
                        + "SELECT date(dateHeureSortie) AS jour, montant FROM ticket "
                        + "WHERE dateHeureSortie IS NOT NULL "
                        + "UNION ALL "
                        + "SELECT dateDebut, montant FROM abonnement"
                        + ") GROUP BY jour ORDER BY jour DESC";
                    ps = cx.prepareStatement(sql);
                    rs = ps.executeQuery();
                    while (rs.next()) {
                        System.out.println(rs.getString("jour") + " : "
                                + rs.getInt("total") + " FCFA");
                    }
                    break;

                case "vehicules":
                    sql = "SELECT date(t.dateHeureEntree) AS jour, "
                        + "SUM(v.typeVehicule = 'MOTO') AS motos, "
                        + "SUM(v.typeVehicule = 'VOITURE') AS voitures, "
                        + "SUM(v.typeVehicule = 'CAMION') AS camions "
                        + "FROM ticket t "
                        + "JOIN vehicule v ON v.immatriculation = t.immatriculation "
                        + "GROUP BY jour ORDER BY jour DESC";
                    ps = cx.prepareStatement(sql);
                    rs = ps.executeQuery();
                    while (rs.next()) {
                        System.out.println(rs.getString("jour")
                                + " - Motos : " + rs.getInt("motos")
                                + ", Voitures : " + rs.getInt("voitures")
                                + ", Camions : " + rs.getInt("camions"));
                    }
                    break;

                case "rechercher":
                    sql = "SELECT t.numero, v.typeVehicule, t.numeroPlace, "
                        + "t.dateHeureEntree, t.dateHeureSortie, t.montant "
                        + "FROM ticket t "
                        + "JOIN vehicule v ON v.immatriculation = t.immatriculation "
                        + "WHERE t.immatriculation = ? "
                        + "ORDER BY t.dateHeureEntree DESC";
                    ps = cx.prepareStatement(sql);
                    ps.setString(1, immat);
                    rs = ps.executeQuery();
                    boolean trouve = false;
                    while (rs.next()) {
                        trouve = true;
                        String sortie = rs.getString("dateHeureSortie");
                        System.out.println("Ticket " + rs.getInt("numero")
                                + " | " + rs.getString("typeVehicule")
                                + " | place " + rs.getString("numeroPlace")
                                + " | entrée " + rs.getString("dateHeureEntree")
                                + " | " + (sortie == null
                                    ? "encore garé"
                                    : "sortie " + sortie + " | "
                                        + rs.getInt("montant") + " FCFA"));
                    }
                    if (!trouve) {
                        System.out.println("Aucun stationnement trouvé.");
                    }
                    break;
            }
        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        executer("recettes", "");
        executer("vehicules", "");
        executer("rechercher", "22BB5678");
    }
}