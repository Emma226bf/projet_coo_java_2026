package metier;
// ibrahim

public class Tarif {
    private TypeVehicule typeVehicule;
    private int prixHeure;
    private int prixAbonnement;

    // constructeur et accesseurs
        public Tarif(TypeVehicule typeVehicule, int prixHeure, int prixAbonnement) {
        this.typeVehicule = typeVehicule;
        this.prixHeure = prixHeure;
        this.prixAbonnement = prixAbonnement;
    }
    public TypeVehicule getTypeVehicule() {
        return typeVehicule;
    }
    public int getPrixHeure() {
        return prixHeure;
    }
    public int getPrixAbonnement() {
        return prixAbonnement;
    }
    public void modifierPrix(int prixHeure, int prixAbonnement) {
        this.prixHeure = prixHeure;
        this.prixAbonnement = prixAbonnement;
    }
}