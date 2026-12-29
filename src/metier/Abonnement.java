package metier;

import java.time.LocalDate;

public class Abonnement {
    private  LocalDate dateDebut;
    private  LocalDate dateFin;
    private final int montant;
    private final Vehicule vehicule;

    public Abonnement(LocalDate dateDebut, LocalDate dateFin, int montant, Vehicule vehicule) {
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.montant = montant;
        this.vehicule = vehicule;
    }

    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public int getMontant() { return montant; }
    public Vehicule getVehicule() { return vehicule; }

    /** Un abonnement dure un mois. */
    public static LocalDate calculerDateFin(LocalDate debut) {
        return debut.plusMonths(1);
    }

    /** Valide du jour de début au jour de fin, tous deux compris. */
    public boolean estValide(LocalDate date) {
        return !date.isBefore(dateDebut) && !date.isAfter(dateFin);
    }

    /** Vrai si les deux périodes ont au moins un jour en commun. */
    public boolean chevauche(LocalDate debut, LocalDate fin) {
        return !dateDebut.isAfter(fin) && !dateFin.isBefore(debut);
    }

    public String getEtat(LocalDate date) {
        if (estValide(date)) return "Valide";
        return date.isBefore(dateDebut) ? "À venir" : "Expiré";
    }

       /** Passe à la période suivante : le lendemain de la fin, ou aujourd'hui si c'est expiré. */
    public void renouveler() {
        LocalDate aujourdhui = LocalDate.now();
        dateDebut = dateFin.isBefore(aujourdhui) ? aujourdhui : dateFin.plusDays(1);
        dateFin = calculerDateFin(dateDebut);
    }
    }

