package metier;
// ibrahim

public class Responsable extends Utilisateur {

    public Responsable(String identifiant, String motDePasse) {
        super(identifiant, motDePasse);
    }

    @Override
    public String getRole() {
        return "RESPONSABLE";
    }
}