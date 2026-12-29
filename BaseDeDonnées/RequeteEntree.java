import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RequeteEntree {

    public static void executer(String choix, String immat, String statut,
                                String type, String place, String dateEntree) {
        try (Connection cx = Connexiondb.ouvrir()) {
            PreparedStatement ps;
            ResultSet rs;

            switch (choix) {
                case "enregistrer":
                    ps = cx.prepareStatement(
                            "SELECT 1 FROM ticket WHERE immatriculation = ? AND dateHeureSortie IS NULL");
                    ps.setString(1, immat);
                    if (ps.executeQuery().next()) {
                        System.out.println("Ce véhicule est déjà garé.");
                        return;
                    }
                    cx.setAutoCommit(false); // tout est enregistré, ou rien

                    ps = cx.prepareStatement("UPDATE place SET occupee = 1 "
                            + "WHERE numero = ? AND typeAdmis = ? AND occupee = 0");
                    ps.setString(1, place);
                    ps.setString(2, type);
                    if (ps.executeUpdate() == 0) {
                        System.out.println("Place indisponible pour ce type.");
                        return;
                    }

                    ps = cx.prepareStatement("INSERT OR IGNORE INTO vehicule "
                            + "(immatriculation, typeVehicule) VALUES (?, ?)");
                    ps.setString(1, immat);
                    ps.setString(2, type);
                    ps.executeUpdate();

                    ps = cx.prepareStatement("INSERT INTO ticket "
                            + "(dateHeureEntree, immatriculation, numeroPlace, agent) "
                            + "VALUES (?, ?, ?, 'agent1')");
                    ps.setString(1, dateEntree);
                    ps.setString(2, immat);
                    ps.setString(3, place);
                    ps.executeUpdate();

                    rs = cx.prepareStatement("SELECT last_insert_rowid()").executeQuery();
                    rs.next();
                    int ticket = rs.getInt(1);
                    cx.commit();

                    System.out.println("Ticket n° " + ticket + " - " + immat + " (" + statut
                            + ") - " + type + " - place " + place + " - " + dateEntree);
                    break;

                case "places":
                    String[] types = {"MOTO", "VOITURE", "CAMION"};
                    ps = cx.prepareStatement(
                            "SELECT COUNT(*) FROM place WHERE typeAdmis = ? AND occupee = 0");
                    for (String t : types) {
                        ps.setString(1, t);
                        rs = ps.executeQuery();
                        rs.next();
                        System.out.println(t + " : " + rs.getInt(1) + " places libres sur 100");
                    }
                    break;
            }
        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        String maintenant = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        executer("enregistrer", "22BB5678", "Non abonné", "VOITURE", "V1", maintenant);
        executer("places", "", "", "", "", "");
    }
}