import java.sql.*;

public class RequeteStatistiques {

    public static void executer(String choix) {
        try (Connection cx = Connexiondb.ouvrir()) {
            String sql;
            PreparedStatement ps;
            ResultSet rs;

            // recettes : tickets payés + abonnements
            String recettes = "SELECT COALESCE(SUM(montant), 0) FROM ("
                    + "SELECT date(dateHeureSortie) AS jour, montant FROM ticket "
                    + "UNION ALL SELECT dateDebut, montant FROM abonnement) ";

            switch (choix) {
                case "places":
                    sql = "SELECT typeAdmis, COUNT(*) AS total, SUM(occupee) AS occupees "
                        + "FROM place GROUP BY typeAdmis";
                    ps = cx.prepareStatement(sql);
                    rs = ps.executeQuery();
                    int total = 0;
                    int occupees = 0;
                    while (rs.next()) {
                        int t = rs.getInt("total");
                        int o = rs.getInt("occupees");
                        System.out.println(rs.getString("typeAdmis")
                                + " - disponibles : " + (t - o) + ", occupées : " + o
                                + ", total : " + t
                                + ", occupation : " + Math.round(o * 100.0 / t) + " %");
                        total += t;
                        occupees += o;
                    }
                    if (total > 0) {
                        System.out.println("GLOBAL - disponibles : " + (total - occupees)
                                + ", occupées : " + occupees + ", total : " + total
                                + ", occupation : " + Math.round(occupees * 100.0 / total) + " %");
                    }
                    break;

                case "abonnes":
                    sql = "SELECT v.typeVehicule, COUNT(DISTINCT a.immatriculation) AS nombre "
                        + "FROM abonnement a "
                        + "JOIN vehicule v ON v.immatriculation = a.immatriculation "
                        + "WHERE date('now','localtime') BETWEEN a.dateDebut AND a.dateFin "
                        + "GROUP BY v.typeVehicule";
                    ps = cx.prepareStatement(sql);
                    rs = ps.executeQuery();
                    int totalAbonnes = 0;
                    while (rs.next()) {
                        System.out.println(rs.getString("typeVehicule")
                                + " : " + rs.getInt("nombre"));
                        totalAbonnes += rs.getInt("nombre");
                    }
                    System.out.println("Total : " + totalAbonnes);
                    break;

                case "jour":
                    sql = recettes + "WHERE jour = date('now','localtime')";
                    ps = cx.prepareStatement(sql);
                    rs = ps.executeQuery();
                    rs.next();
                    System.out.println("Aujourd'hui : " + rs.getInt(1) + " FCFA");
                    break;

                case "mois":
                    sql = recettes
                        + "WHERE substr(jour, 1, 7) = strftime('%Y-%m','now','localtime')";
                    ps = cx.prepareStatement(sql);
                    rs = ps.executeQuery();
                    rs.next();
                    System.out.println("Mois en cours : " + rs.getInt(1) + " FCFA");
                    break;
            }
        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        executer("places");
        executer("abonnes");
        executer("jour");
        executer("mois");
    }
}