package metier;

public abstract class Vehicule {
    private String immatriculation;

    public Vehicule(String immatriculation) {
        this.immatriculation = immatriculation;
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    public abstract TypeVehicule getType();
}