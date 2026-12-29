package metier;

public class Camion extends Vehicule {
    public Camion(String immatriculation, Proprietaire proprietaire) {
        super(immatriculation, proprietaire);
    }

    @Override
    public TypeVehicule getType() {
        return TypeVehicule.CAMION;
    }
}
