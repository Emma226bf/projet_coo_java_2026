package metier;
// ibrahim

public class Place {
    private String numero;
    private String zone;
    private TypeVehicule typeAdmis;
    private boolean occupee;
    public Place(String numero, String zone, TypeVehicule typeAdmis, boolean occupee) {
        this.numero = numero;
        this.zone = zone;
        this.typeAdmis = typeAdmis;
        this.occupee = occupee;
    }
    public String getNumero() {
        return numero;
    }
    public String getZone() {
        return zone;
    }
    public TypeVehicule getTypeAdmis() {
        return typeAdmis;
    }
    public boolean isOccupee() {
        return occupee;
    }
    
    public boolean estLibre() {
        return !occupee;
    }
    public boolean accepte(Vehicule vehicule) {
        return vehicule.getType() == typeAdmis;
    }
    public void occuper() {
        occupee = true;
    }
    public void liberer() {
        occupee = false;
    }

}