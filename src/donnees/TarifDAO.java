package donnees;

import java.sql.*;
import metier.Tarif;
import metier.TypeVehicule;

/** Lecture et écriture de la table tarif. */
public class TarifDAO {
    public Tarif lire(TypeVehicule type) throws SQLException {
        String sql = "SELECT prixHeure, prixAbonnement FROM tarif WHERE typeVehicule=?";
        try (Connection c = ConnexionBD.getConnexion(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, type.name());
            ResultSet r = p.executeQuery();
            if (r.next()) {
                return new Tarif(type, r.getInt("prixHeure"), r.getInt("prixAbonnement"));
            }
        }
        return null;
    }

    public void enregistrer(Tarif tarif) throws SQLException {
        String sql = "INSERT OR REPLACE INTO tarif(typeVehicule, prixHeure, prixAbonnement) VALUES(?,?,?)";
        try (Connection c = ConnexionBD.getConnexion(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, tarif.getTypeVehicule().name());
            p.setInt(2, tarif.getPrixHeure());
            p.setInt(3, tarif.getPrixAbonnement());
            p.executeUpdate();
        }
    }
}
