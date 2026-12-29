package metier;

public class Camion extends Vehicule {

    public Camion(String immatriculation) {
        super(immatriculation);
    }

    @Override
    public TypeVehicule getType() {
        return TypeVehicule.CAMION;
    }
}