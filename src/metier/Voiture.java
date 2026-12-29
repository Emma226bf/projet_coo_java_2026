package metier;

public class Voiture extends Vehicule {
    public Voiture(String immatriculation, Proprietaire proprietaire) {
        super(immatriculation, proprietaire);
    }

    @Override
    public TypeVehicule getType() {
        return TypeVehicule.VOITURE;
    }
}
