package donnees;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import metier.TypeVehicule;

public class StatistiquesDAO {

    // Compte toutes les places d'un type
    public int compterPlaces(TypeVehicule type) throws SQLException {
        return compter("SELECT COUNT(*) FROM place WHERE typeAdmis = ?", type.name());
    }

    // Compte seulement les places occupées d'un type
    public int compterPlacesOccupees(TypeVehicule type) throws SQLException {
        return compter("SELECT COUNT(*) FROM place WHERE typeAdmis = ? AND occupee = 1", type.name());
    }

    // Compte les véhicules qui ont un abonnement valide aujourd'hui
    public int compterAbonnes(TypeVehicule type) throws SQLException {
        return compter("SELECT COUNT(DISTINCT abonnement.immatriculation) FROM abonnement "
                + "JOIN vehicule ON vehicule.immatriculation = abonnement.immatriculation "
                + "WHERE typeVehicule = ? AND date('now', 'localtime') BETWEEN dateDebut AND dateFin", type.name());
    }

    // Additionne les recettes d'un jour ("2026-12-30") ou d'un mois ("2026-12")
    public int calculerRecettes(String periode) throws SQLException {
        return compter("SELECT SUM(montant) FROM ("
                + "SELECT date(dateHeureSortie) AS jour, montant FROM ticket "
                + "UNION ALL "
                + "SELECT dateDebut, montant FROM abonnement) "
                + "WHERE jour LIKE ?", periode + "%");
    }

    // Donne une ligne par jour : date, recettes, motos, voitures, camions
    public List<Object[]> listerParJour() throws SQLException {
        List<Object[]> lignes = new ArrayList<>();
        String sql = "SELECT jour, SUM(recette) AS recettes, SUM(moto) AS motos, "
                + "SUM(voiture) AS voitures, SUM(camion) AS camions FROM ("
                + "SELECT date(dateHeureSortie) AS jour, montant AS recette, 0 AS moto, 0 AS voiture, 0 AS camion "
                + "FROM ticket WHERE dateHeureSortie IS NOT NULL "
                + "UNION ALL "
                + "SELECT dateDebut, montant, 0, 0, 0 FROM abonnement "
                + "UNION ALL "
                + "SELECT date(dateHeureEntree), 0, typeVehicule = 'MOTO', typeVehicule = 'VOITURE', typeVehicule = 'CAMION' "
                + "FROM ticket JOIN vehicule ON vehicule.immatriculation = ticket.immatriculation) "
                + "GROUP BY jour ORDER BY jour DESC";
        try (Connection connexion = ConnexionBD.getConnexion();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            ResultSet resultat = requete.executeQuery();
            while (resultat.next()) {
                lignes.add(new Object[] {resultat.getString("jour"), resultat.getInt("recettes"),
                        resultat.getInt("motos"), resultat.getInt("voitures"), resultat.getInt("camions")});
            }
        }
        return lignes;
    }

    // Pose une question dont la réponse est un seul nombre
    private int compter(String sql, String valeur) throws SQLException {
        try (Connection connexion = ConnexionBD.getConnexion();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, valeur);
            ResultSet resultat = requete.executeQuery();
            resultat.next();
            return resultat.getInt(1);
        }
    }
}