package donnees;

import java.sql.*;
import java.util.ArrayList;
import metier.Place;
import metier.TypeVehicule;

/** Lecture et écriture de la table place. */
public class PlaceDAO {
    public ArrayList<Place> rechercher(String texte) throws SQLException {
        ArrayList<Place> places = new ArrayList<Place>();
        String sql = "SELECT * FROM place WHERE numero LIKE ? OR zone LIKE ? ORDER BY numero";
        try (Connection c = ConnexionBD.getConnexion(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, "%" + texte + "%");
            p.setString(2, "%" + texte + "%");
            ResultSet r = p.executeQuery();
            while (r.next()) {
                places.add(new Place(r.getString("numero"), r.getString("zone"),
                        TypeVehicule.valueOf(r.getString("typeAdmis")), r.getBoolean("occupee")));
            }
        }
        return places;
    }

    /** Renvoie false si le numéro existe déjà. */
    public boolean ajouter(Place place) throws SQLException {
        return executer("INSERT OR IGNORE INTO place(numero, zone, typeAdmis, occupee) VALUES(?,?,?,0)",
                place.getNumero(), place.getZone(), place.getTypeAdmis().name());
    }

    /** Renvoie false si l'on veut changer le type d'une place occupée. */
    public boolean modifier(Place place) throws SQLException {
        String type = place.getTypeAdmis().name();
        return executer("UPDATE place SET zone=?, typeAdmis=? WHERE numero=? AND (occupee=0 OR typeAdmis=?)",
                place.getZone(), type, place.getNumero(), type);
    }

    /** Renvoie false si la place est occupée. */
    public boolean supprimer(String numero) throws SQLException {
        return executer("DELETE FROM place WHERE numero=? AND occupee=0", numero);
    }

    private boolean executer(String sql, String... valeurs) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < valeurs.length; i++) {
                p.setString(i + 1, valeurs[i]);
            }
            return p.executeUpdate() > 0;
        }
    }
}
