package metier;
// ibrahim

public abstract class Utilisateur {
    private String identifiant;
    private String motDePasse;

    // constructeur et getIdentifiant() 
    public Utilisateur(String identifiant, String motDePasse){
        this.identifiant = identifiant;
        this.motDePasse = motDePasse;
    }
    public String getIdentifiant(){
        return identifiant;
    }

    public boolean verifierMotDePasse(String saisie) {
        return motDePasse.equals(saisie);
    }
    public abstract String getRole();
}