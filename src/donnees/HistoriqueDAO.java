package donnees;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import metier.*;

public class HistoriqueDAO {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Donne tous les passages d'un véhicule, du plus récent au plus ancien
    public List<Ticket> rechercher(String immatriculation) throws SQLException {
        List<Ticket> tickets = new ArrayList<>();

        String sql = "SELECT ticket.numero, dateHeureEntree, dateHeureSortie, montant, "
                + "ticket.immatriculation, typeVehicule, numeroPlace, zone, agent "
                + "FROM ticket "
                + "JOIN vehicule ON vehicule.immatriculation = ticket.immatriculation "
                + "JOIN place ON place.numero = ticket.numeroPlace "
                + "WHERE ticket.immatriculation = ? "
                + "ORDER BY dateHeureEntree DESC";

        try (Connection connexion = ConnexionBD.getConnexion();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, immatriculation);
            ResultSet resultat = requete.executeQuery();
            while (resultat.next()) {
                tickets.add(creerTicket(resultat));
            }
        }
        return tickets;
    }

    // Transforme une ligne de la base en objet Ticket
    private Ticket creerTicket(ResultSet resultat) throws SQLException {
        TypeVehicule type = TypeVehicule.valueOf(resultat.getString("typeVehicule"));
        Vehicule vehicule = Vehicule.creer(type, resultat.getString("immatriculation"), null);
        Place place = new Place(resultat.getString("numeroPlace"), resultat.getString("zone"), type, false);
        Agent agent = new Agent(resultat.getString("agent"), "");
        LocalDateTime entree = LocalDateTime.parse(resultat.getString("dateHeureEntree"), FORMAT);
        Ticket ticket = new Ticket(resultat.getInt("numero"), entree, vehicule, place, agent);

        String sortie = resultat.getString("dateHeureSortie");
        if (sortie != null) {
            ticket.setDateHeureSortie(LocalDateTime.parse(sortie, FORMAT));
            ticket.setMontant(resultat.getInt("montant"));
        }
        return ticket;
    }
}