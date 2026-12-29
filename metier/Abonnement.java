package metier;

import java.time.LocalDate;

public class Abonnement {
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private int montant;
    private Vehicule vehicule;

    // constructeur et getters 

    public Abonnement(LocalDate dateDebut, LocalDate dateFin, int montant, Vehicule vehicule){
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.montant = montant;
        this.vehicule = vehicule;
    }
    public LocalDate getDateDebut(){
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }
    
    public int getMontant(){
        return montant;
    }
    public Vehicule getVehicule(){
        return vehicule;
    }
    // méthodes 

        public boolean estValide(LocalDate date) {
        return !date.isBefore(dateDebut) && !date.isAfter(dateFin);
    }
    public void renouveler() {
        LocalDate aujourdhui = LocalDate.now();
        dateDebut = estValide(aujourdhui) ? dateFin.plusDays(1) : aujourdhui;
        dateFin = dateDebut.plusMonths(1);
    }
}