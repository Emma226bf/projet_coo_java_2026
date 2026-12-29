import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class RequeteSortie {

    public static void executer(String choix, String saisie) {
        try (Connection cx = Connexiondb.ouvrir()) {

            // recherche du véhicule encore garé (utile aux trois choix)
            String sql = "SELECT t.numero, t.immatriculation, t.numeroPlace, t.dateHeureEntree, "
                    + "v.typeVehicule, f.prixHeure, "
                    + "EXISTS (SELECT 1 FROM abonnement a WHERE a.immatriculation = t.immatriculation "
                    + "AND date(t.dateHeureEntree) BETWEEN a.dateDebut AND a.dateFin) AS abonne "
                    + "FROM ticket t "
                    + "JOIN vehicule v ON v.immatriculation = t.immatriculation "
                    + "LEFT JOIN tarif f ON f.typeVehicule = v.typeVehicule "
                    + "WHERE (t.immatriculation = ? OR CAST(t.numero AS TEXT) = ?) "
                    + "AND t.dateHeureSortie IS NULL";
            PreparedStatement ps = cx.prepareStatement(sql);
            ps.setString(1, saisie);
            ps.setString(2, saisie);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                System.out.println("Aucun véhicule garé trouvé.");
                return;
            }

            int ticket = rs.getInt("numero");
            String immat = rs.getString("immatriculation");
            String place = rs.getString("numeroPlace");
            String type = rs.getString("typeVehicule");
            boolean abonne = rs.getBoolean("abonne");
            int prixHeure = rs.getInt("prixHeure");
            boolean sansTarif = rs.wasNull();

            DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime entree = LocalDateTime.parse(rs.getString("dateHeureEntree"), f);
            LocalDateTime sortie = LocalDateTime.now();
            rs.close();

            // toute heure commencée est due, avec 1 h au minimum
            long minutes = Duration.between(entree, sortie).toMinutes();
            long heures = Math.max(1, (minutes + 59) / 60);
            long montant = abonne ? 0 : heures * prixHeure;

            if (!choix.equals("rechercher") && !abonne && sansTarif) {
                System.out.println("Aucun tarif enregistré pour " + type);
                return;
            }

            switch (choix) {
                case "rechercher":
                    System.out.println("Trouvé : ticket " + ticket + ", " + immat + ", place " + place);
                    break;

                case "calculer":
                    System.out.println("Ticket : " + ticket);
                    System.out.println("Type : " + type);
                    System.out.println("Statut : " + (abonne ? "Abonné" : "Non abonné"));
                    System.out.println("Entrée : " + entree.format(f));
                    System.out.println("Sortie : " + sortie.format(f));
                    System.out.println("Durée facturée : " + heures + " h");
                    System.out.println("Montant : " + montant + " FCFA");
                    break;

                case "valider":
                    ps = cx.prepareStatement(
                            "UPDATE ticket SET dateHeureSortie = ?, montant = ? WHERE numero = ?");
                    ps.setString(1, sortie.format(f));
                    ps.setLong(2, montant);
                    ps.setInt(3, ticket);
                    ps.executeUpdate();

                    ps = cx.prepareStatement("UPDATE place SET occupee = 0 WHERE numero = ?");
                    ps.setString(1, place);
                    ps.executeUpdate();

                    System.out.println("Sortie validée. À payer : " + montant + " FCFA");
                    break;
            }
        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        executer("calculer", "11AA1234");
    }
}