package metier;

/** Saisie refusée : le message s'affiche sous le champ concerné. */
public class SaisieException extends Exception {
    public enum Champ { NOM, PRENOM, TELEPHONE, IMMATRICULATION, TYPE, DATE }

    private final Champ champ;

    public SaisieException(Champ champ, String message) {
        super(message);
        this.champ = champ;
    }

    public Champ getChamp() { return champ; }
}
