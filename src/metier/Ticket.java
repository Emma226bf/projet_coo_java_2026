package metier;
// ibrahim

import java.time.Duration;
import java.time.LocalDateTime;

public class Ticket {
    private int numero;
    private LocalDateTime dateHeureEntree;
    private LocalDateTime dateHeureSortie;
    private int montant;
    private Vehicule vehicule;
    public void setDateHeureSortie(LocalDateTime dateHeureSortie) {
        this.dateHeureSortie = dateHeureSortie;
    }
    public void setMontant(int montant) {
        this.montant = montant;
    }
    private Place place;
    private Agent agent;
    public int getNumero() {
        return numero;
    }
    public LocalDateTime getDateHeureEntree() {
        return dateHeureEntree;
    }
    public LocalDateTime getDateHeureSortie() {
        return dateHeureSortie;
    }
    public int getMontant() {
        return montant;
    }
    public Vehicule getVehicule() {
        return vehicule;
    }
    public Place getPlace() {
        return place;
    }
    public Agent getAgent() {
        return agent;
    }

        public boolean estEnCours() {
        return dateHeureSortie == null;
    }
    public int calculerDureeHeures() {
        LocalDateTime fin = estEnCours() ? LocalDateTime.now() : dateHeureSortie;
        long minutes = Duration.between(dateHeureEntree, fin).toMinutes();
        return (int) Math.max(1, Math.ceil(minutes / 60.0));
    }
    public int calculerMontant(Tarif tarif, boolean abonne) {
        if (abonne) return 0;
        return calculerDureeHeures() * tarif.getPrixHeure();
    }

    // Constructeurs
        public Ticket(int numero, LocalDateTime dateHeureEntree, Vehicule vehicule, Place place, Agent agent) {
        this.numero = numero;
        this.dateHeureEntree = dateHeureEntree;
        this.vehicule = vehicule;
        this.place = place;
        this.agent = agent;
    }

}