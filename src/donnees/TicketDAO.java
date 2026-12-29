package donnees;
// ibrahim

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import metier.*;

public class TicketDAO {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Donne les places libres pour un type de véhicule
    public List<Place> listerPlacesLibres(TypeVehicule type) throws SQLException {
        List<Place> places = new ArrayList<>();
        String sql = "SELECT numero, zone FROM place WHERE typeAdmis = ? AND occupee = 0 ORDER BY numero";
        try (Connection c = ConnexionBD.getConnexion(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, type.name());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                places.add(new Place(rs.getString("numero"), rs.getString("zone"), type, false));
            }
        }
        return places;
    }

    // Dit si le véhicule est encore dans le parking
    public boolean estDejaGare(String immatriculation) throws SQLException {
        String sql = "SELECT numero FROM ticket WHERE immatriculation = ? AND dateHeureSortie IS NULL";
        try (Connection c = ConnexionBD.getConnexion(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, immatriculation);
            return ps.executeQuery().next();
        }
    }

    // Dit si le véhicule a un abonnement valide à cette date
    public boolean estAbonne(String immatriculation, LocalDate date) throws SQLException {
        String sql = "SELECT id FROM abonnement WHERE immatriculation = ? AND ? BETWEEN dateDebut AND dateFin";
        try (Connection c = ConnexionBD.getConnexion(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, immatriculation);
            ps.setString(2, date.toString());
            return ps.executeQuery().next();
        }
    }

    // Donne le type déjà enregistré pour ce véhicule, ou null s'il est nouveau
    public TypeVehicule lireType(String immatriculation) throws SQLException {
        String sql = "SELECT typeVehicule FROM vehicule WHERE immatriculation = ?";
        try (Connection c = ConnexionBD.getConnexion(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, immatriculation);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? TypeVehicule.valueOf(rs.getString("typeVehicule")) : null;
        }
    }

    // Crée le ticket, occupe la place et renvoie le numéro du ticket
    public int enregistrerEntree(Vehicule vehicule, Place place, Agent agent) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion()) {
            c.setAutoCommit(false);
            executer(c, "INSERT OR IGNORE INTO vehicule (immatriculation, typeVehicule) VALUES (?, ?)",
                    vehicule.getImmatriculation(), vehicule.getType().name());
            executer(c, "INSERT INTO ticket (dateHeureEntree, immatriculation, numeroPlace, agent) VALUES (?, ?, ?, ?)",
                    LocalDateTime.now().format(FORMAT), vehicule.getImmatriculation(), place.getNumero(), agent.getIdentifiant());
            int numero = c.createStatement().executeQuery("SELECT last_insert_rowid()").getInt(1);
            executer(c, "UPDATE place SET occupee = 1 WHERE numero = ?", place.getNumero());
            c.commit();
            return numero;
        }
    }

    // Cherche un véhicule encore garé, par numéro de ticket ou par immatriculation
    public Ticket chercherTicketEnCours(String recherche) throws SQLException {
        String sql = "SELECT * FROM ticket "
                + "JOIN vehicule ON vehicule.immatriculation = ticket.immatriculation "
                + "JOIN place ON place.numero = ticket.numeroPlace "
                + "WHERE dateHeureSortie IS NULL AND (CAST(ticket.numero AS TEXT) = ? OR ticket.immatriculation = ?)";
        try (Connection c = ConnexionBD.getConnexion(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, recherche);
            ps.setString(2, recherche);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;
            TypeVehicule type = TypeVehicule.valueOf(rs.getString("typeVehicule"));
            Vehicule vehicule = Vehicule.creer(type, rs.getString("immatriculation"), null);
            Place place = new Place(rs.getString("numeroPlace"), rs.getString("zone"), type, true);
            LocalDateTime entree = LocalDateTime.parse(rs.getString("dateHeureEntree"), FORMAT);
            return new Ticket(rs.getInt("numero"), entree, vehicule, place, new Agent(rs.getString("agent"), ""));
        }
    }

    // Donne les prix pour un type de véhicule, ou null s'ils n'existent pas
    public Tarif lireTarif(TypeVehicule type) throws SQLException {
        String sql = "SELECT prixHeure, prixAbonnement FROM tarif WHERE typeVehicule = ?";
        try (Connection c = ConnexionBD.getConnexion(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, type.name());
            ResultSet rs = ps.executeQuery();
            return rs.next() ? new Tarif(type, rs.getInt("prixHeure"), rs.getInt("prixAbonnement")) : null;
        }
    }

    // Termine le ticket et libère la place
    public void enregistrerSortie(Ticket ticket) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion()) {
            c.setAutoCommit(false);
            executer(c, "UPDATE ticket SET dateHeureSortie = ?, montant = ? WHERE numero = ? AND dateHeureSortie IS NULL",
                    ticket.getDateHeureSortie().format(FORMAT), String.valueOf(ticket.getMontant()), String.valueOf(ticket.getNumero()));
            executer(c, "UPDATE place SET occupee = 0 WHERE numero = ?", ticket.getPlace().getNumero());
            c.commit();
        }
    }

    // Remplit les ? de la requête, puis la lance
    private void executer(Connection c, String sql, String... valeurs) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < valeurs.length; i++) {
                ps.setString(i + 1, valeurs[i]);
            }
            ps.executeUpdate();
        }
    }
}