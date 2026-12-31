package metier;
// ibrahim

public class Agent extends Utilisateur {

    public Agent(String identifiant, String motDePasse) {
        super(identifiant, motDePasse);
    }

    @Override
    public String getRole() {
        return "AGENT";
    }
}