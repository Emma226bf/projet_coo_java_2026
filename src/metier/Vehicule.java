package metier;

public abstract class Vehicule {
    private final String immatriculation;
    private final Proprietaire proprietaire; // null si le propriétaire est inconnu

    protected Vehicule(String immatriculation, Proprietaire proprietaire) {
        this.immatriculation = immatriculation;
        this.proprietaire = proprietaire;
    }

    public String getImmatriculation() { return immatriculation; }
    public Proprietaire getProprietaire() { return proprietaire; }

    public abstract TypeVehicule getType();

    /** Crée la bonne classe fille selon le type. */
    public static Vehicule creer(TypeVehicule type, String immatriculation, Proprietaire proprietaire) {
        switch (type) {
            case MOTO:    return new Moto(immatriculation, proprietaire);
            case VOITURE: return new Voiture(immatriculation, proprietaire);
            default:      return new Camion(immatriculation, proprietaire);
        }
    }
}
