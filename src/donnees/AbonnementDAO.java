package donnees;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import metier.Abonnement;
import metier.Proprietaire;
import metier.TypeVehicule;
import metier.Vehicule;

/** Lit et écrit les tables proprietaire, vehicule et abonnement. */
public class AbonnementDAO {
    private static final String SELECT_ABONNEMENT =
            "SELECT a.dateDebut, a.dateFin, a.montant, v.immatriculation, v.typeVehicule, "
            + "p.telephone, p.nom, p.prenom "
            + "FROM abonnement a "
            + "JOIN vehicule v ON v.immatriculation = a.immatriculation "
            + "JOIN proprietaire p ON p.telephone = v.telephone ";


    public List<Abonnement> lister() throws SQLException {
        return lireAbonnements(SELECT_ABONNEMENT + "ORDER BY p.nom, p.prenom, a.dateFin DESC");
    }

    public List<Abonnement> listerParVehicule(String immatriculation) throws SQLException {
        return lireAbonnements(
                SELECT_ABONNEMENT + "WHERE v.immatriculation = ? ORDER BY a.dateFin DESC",
                immatriculation);
    }

    private List<Abonnement> lireAbonnements(String sql, Object... valeurs) throws SQLException {
        List<Abonnement> resultat = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = preparer(c, sql, valeurs);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultat.add(new Abonnement(
                        LocalDate.parse(rs.getString("dateDebut")),
                        LocalDate.parse(rs.getString("dateFin")),
                        rs.getInt("montant"),
                        lireVehicule(rs)));
            }
        }
        return resultat;
    }

    public Proprietaire trouverProprietaire(String telephone) throws SQLException {
        String sql = "SELECT telephone, nom, prenom FROM proprietaire WHERE telephone = ?";
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = preparer(c, sql, telephone);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? lireProprietaire(rs) : null;
        }
    }

    public Vehicule trouverVehicule(String immatriculation) throws SQLException {
        // un véhicule entré au parking peut ne pas avoir de propriétaire
        String sql = "SELECT v.immatriculation, v.typeVehicule, p.telephone, p.nom, p.prenom "
                + "FROM vehicule v LEFT JOIN proprietaire p ON p.telephone = v.telephone "
                + "WHERE v.immatriculation = ?";
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = preparer(c, sql, immatriculation);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? lireVehicule(rs) : null;
        }
    }

    public int lirePrixAbonnement(TypeVehicule type) throws SQLException {
        String sql = "SELECT prixAbonnement FROM tarif WHERE typeVehicule = ?";
        try (Connection c = ConnexionBD.getConnexion();
             PreparedStatement ps = preparer(c, sql, type.name());
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt("prixAbonnement") : 0;
        }
    }

    private Vehicule lireVehicule(ResultSet rs) throws SQLException {
        return Vehicule.creer(TypeVehicule.valueOf(rs.getString("typeVehicule")),
                rs.getString("immatriculation"), lireProprietaire(rs));
    }

    private Proprietaire lireProprietaire(ResultSet rs) throws SQLException {
        String telephone = rs.getString("telephone");
        return telephone == null ? null
                : new Proprietaire(rs.getString("nom"), rs.getString("prenom"), telephone);
    }


    /** Enregistre le propriétaire et le véhicule s'ils sont nouveaux, puis l'abonnement */
    public void ajouter(Abonnement a) throws SQLException {
        Vehicule v = a.getVehicule();
        Proprietaire p = v.getProprietaire();
        dansUneTransaction(c -> {
            executer(c, "INSERT INTO proprietaire (telephone, nom, prenom) VALUES (?, ?, ?) "
                    + "ON CONFLICT (telephone) DO NOTHING",
                    p.getTelephone(), p.getNom(), p.getPrenom());
            executer(c, "INSERT INTO vehicule (immatriculation, typeVehicule, telephone) "
                    + "VALUES (?, ?, ?) "
                    + "ON CONFLICT (immatriculation) DO UPDATE SET telephone = excluded.telephone",
                    v.getImmatriculation(), v.getType().name(), p.getTelephone());
            executer(c, "INSERT INTO abonnement (dateDebut, dateFin, montant, immatriculation) "
                    + "VALUES (?, ?, ?, ?)",
                    a.getDateDebut().toString(), a.getDateFin().toString(),
                    a.getMontant(), v.getImmatriculation());
        });
    }

    public void modifierProprietaire(String ancienTelephone, Proprietaire p) throws SQLException {
        dansUneTransaction(c -> {
            if (ancienTelephone.equals(p.getTelephone())) {
                executer(c, "UPDATE proprietaire SET nom = ?, prenom = ? WHERE telephone = ?",
                        p.getNom(), p.getPrenom(), ancienTelephone);
                return;
            }
            // Le téléphone est la clé primaire : on crée la nouvelle ligne,
            // on y relie les véhicules, puis on supprime l'ancienne.
            executer(c, "INSERT INTO proprietaire (telephone, nom, prenom) VALUES (?, ?, ?)",
                    p.getTelephone(), p.getNom(), p.getPrenom());
            executer(c, "UPDATE vehicule SET telephone = ? WHERE telephone = ?",
                    p.getTelephone(), ancienTelephone);
            executer(c, "DELETE FROM proprietaire WHERE telephone = ?", ancienTelephone);
        });
    }

    

    private interface Operation {
        void executer(Connection c) throws SQLException;
    }

    /** Tout est enregistré, ou rien du tout en cas d'erreur. */
    private void dansUneTransaction(Operation operation) throws SQLException {
        try (Connection c = ConnexionBD.getConnexion()) {
            c.setAutoCommit(false);
            try {
                operation.executer(c);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private void executer(Connection c, String sql, Object... valeurs) throws SQLException {
        try (PreparedStatement ps = preparer(c, sql, valeurs)) {
            ps.executeUpdate();
        }
    }

    private PreparedStatement preparer(Connection c, String sql, Object... valeurs)
            throws SQLException {
        PreparedStatement ps = c.prepareStatement(sql);
        for (int i = 0; i < valeurs.length; i++) {
            ps.setObject(i + 1, valeurs[i]);
        }
        return ps;
    }
}
