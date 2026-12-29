package metier;

public class Proprietaire {
    private String nom;
    private String prenom;
    private String telephone;
        public Proprietaire(String nom, String prenom, String telephone) {
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
    }
    public String getNom() {
        return nom;
    }
    public String getPrenom() {
        return prenom;
    }
    public String getTelephone() {
        return telephone;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}