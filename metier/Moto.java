package metier;

public class Moto extends Vehicule {

    public Moto(String immatriculation) {
        super(immatriculation);
    }

    @Override
    public TypeVehicule getType() {
        return TypeVehicule.MOTO;
    }
}