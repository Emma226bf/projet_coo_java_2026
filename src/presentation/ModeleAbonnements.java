package presentation;

import java.time.LocalDate;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import metier.Abonnement;
import metier.Proprietaire;
import metier.ServiceAbonnement;

/** Donne au tableau le contenu de chaque case. */
class ModeleAbonnements extends AbstractTableModel {
    private static final String[] COLONNES = {"Propriétaire", "Téléphone", "Immatriculation",
        "Type", "Début", "Fin", "Montant", "État"};

    private List<Abonnement> abonnements = List.of();

    void setAbonnements(List<Abonnement> abonnements) {
        this.abonnements = abonnements;
        fireTableDataChanged();
    }

    Abonnement getAbonnement(int ligne) { return abonnements.get(ligne); }

    @Override public int getRowCount() { return abonnements.size(); }
    @Override public int getColumnCount() { return COLONNES.length; }
    @Override public String getColumnName(int colonne) { return COLONNES[colonne]; }

    @Override
    public Object getValueAt(int ligne, int colonne) {
        Abonnement a = abonnements.get(ligne);
        Proprietaire p = a.getVehicule().getProprietaire();
        switch (colonne) {
            case 0: return p.getNomComplet();
            case 1: return p.getTelephone();
            case 2: return a.getVehicule().getImmatriculation();
            case 3: return nomType(a);
            case 4: return a.getDateDebut().format(ServiceAbonnement.FORMAT_DATE);
            case 5: return a.getDateFin().format(ServiceAbonnement.FORMAT_DATE);
            case 6: return Style.montant(a.getMontant());
            default: return a.getEtat(LocalDate.now());
        }
    }

    private String nomType(Abonnement a) {
        String nom = a.getVehicule().getType().name();
        return nom.charAt(0) + nom.substring(1).toLowerCase();
    }
}
