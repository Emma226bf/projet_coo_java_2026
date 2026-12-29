package metier;

public class Moto extends Vehicule {
    public Moto(String immatriculation, Proprietaire proprietaire) {
        super(immatriculation, proprietaire);
    }

    @Override
    public TypeVehicule getType() {
        return TypeVehicule.MOTO;
    }
}
