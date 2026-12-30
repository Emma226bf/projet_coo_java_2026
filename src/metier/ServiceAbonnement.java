package metier;

import donnees.AbonnementDAO;
import java.sql.SQLException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import metier.SaisieException.Champ;

/** Règles de gestion des abonnés. L'écran passe toujours par cette classe. */
public class ServiceAbonnement {
    // STRICT refuse les dates qui n'existent pas, comme 31/02/2027
    public static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final AbonnementDAO dao = new AbonnementDAO();

    // ---------- Liste et recherche ----------

    public List<Abonnement> lister() throws SQLException {
        return dao.lister();
    }

    public List<Abonnement> filtrer(List<Abonnement> abonnements, String recherche) {
        String texte = simplifier(recherche);
        String plaque = nettoyerImmatriculation(recherche);
        List<Abonnement> resultat = new ArrayList<>();
        for (Abonnement a : abonnements) {
            Proprietaire p = a.getVehicule().getProprietaire();
            String noms = simplifier(p.getNomComplet() + " " + p.getPrenom() + " " + p.getNom());
            boolean memePlaque = !plaque.isEmpty()
                    && a.getVehicule().getImmatriculation().contains(plaque);
            if (noms.contains(texte) || memePlaque) resultat.add(a);
        }
        return resultat;
    }

    // ---------- Ajouter ----------

    public void ajouter(String nom, String prenom, String telephone, String immatriculation,
                        TypeVehicule type, String dateDebut) throws SaisieException, SQLException {
        Proprietaire saisi = verifierProprietaire(nom, prenom, telephone);
        String plaque = verifierImmatriculation(immatriculation);
        if (type == null) {
            throw new SaisieException(Champ.TYPE, "Le champ « Type de véhicule » est obligatoire.");
        }
        int prix = lirePrix(type);
        LocalDate debut = lireDate(dateDebut);
        verifierPeriode(debut);
        LocalDate fin = Abonnement.calculerDateFin(debut);

        // Le téléphone identifie une seule personne
        Proprietaire connu = dao.trouverProprietaire(saisi.getTelephone());
        if (connu != null && !memeNom(connu, saisi)) {
            throw new SaisieException(Champ.TELEPHONE,
                    "Ce téléphone est déjà enregistré au nom de " + connu.getNomComplet() + ".");
        }
        verifierVehicule(plaque, type, saisi);

        for (Abonnement a : dao.listerParVehicule(plaque)) {
            if (a.chevauche(debut, fin)) {
                throw new SaisieException(Champ.IMMATRICULATION, "Ce véhicule a déjà un abonnement du "
                        + a.getDateDebut().format(FORMAT_DATE) + " au "
                        + a.getDateFin().format(FORMAT_DATE) + ". Utilisez « Renouveler ».");
            }
        }
        Proprietaire proprietaire = connu != null ? connu : saisi;
        dao.ajouter(new Abonnement(debut, fin, prix, Vehicule.creer(type, plaque, proprietaire)));
    }

    private void verifierVehicule(String plaque, TypeVehicule type, Proprietaire saisi)
            throws SaisieException, SQLException {
        Vehicule connu = dao.trouverVehicule(plaque);
        if (connu == null) return;
        if (connu.getType() != type) {
            throw new SaisieException(Champ.IMMATRICULATION,
                    "Le véhicule " + plaque + " est déjà enregistré avec un autre type.");
        }
        Proprietaire p = connu.getProprietaire();
        if (p != null && !p.getTelephone().equals(saisi.getTelephone())) {
            throw new SaisieException(Champ.IMMATRICULATION,
                    "Le véhicule " + plaque + " appartient déjà à " + p.getNomComplet() + ".");
        }
    }

    // ---------- Modifier ----------

    public void modifier(Proprietaire ancien, String nom, String prenom, String telephone)
            throws SaisieException, SQLException {
        Proprietaire nouveau = verifierProprietaire(nom, prenom, telephone);
        boolean telephoneChange = !nouveau.getTelephone().equals(ancien.getTelephone());
        if (telephoneChange && dao.trouverProprietaire(nouveau.getTelephone()) != null) {
            throw new SaisieException(Champ.TELEPHONE,
                    "Ce téléphone appartient déjà à un autre propriétaire.");
        }
        dao.modifierProprietaire(ancien.getTelephone(), nouveau);
    }

    // ---------- Renouveler ----------

    /** Prépare la nouvelle période, sans rien enregistrer. */
    public Abonnement preparerRenouvellement(Vehicule vehicule, LocalDate aujourdhui)
            throws SaisieException, SQLException {
        // La liste est triée par date de fin : le dernier abonnement est en premier
        Abonnement dernier = dao.listerParVehicule(vehicule.getImmatriculation()).get(0);
              dernier.renouveler();
        return new Abonnement(dernier.getDateDebut(), dernier.getDateFin(),
                lirePrix(vehicule.getType()), vehicule);
    }

    public void enregistrerRenouvellement(Abonnement nouveau) throws SQLException {
        dao.ajouter(nouveau);
    }

    // ---------- Vérifications ----------

    public int lirePrix(TypeVehicule type) throws SaisieException, SQLException {
        int prix = type == TypeVehicule.CAMION ? 0 : dao.lirePrixAbonnement(type);
        if (prix <= 0) {
            throw new SaisieException(Champ.TYPE,
                    "Aucun abonnement n’est prévu pour ce type de véhicule.");
        }
        return prix;
    }

    public LocalDate lireDate(String texte) throws SaisieException {
        String valeur = obligatoire(Champ.DATE, "Date de début", texte);
        try {
            return LocalDate.parse(valeur, FORMAT_DATE);
        } catch (DateTimeParseException e) {
            throw new SaisieException(Champ.DATE, "Date invalide, format attendu : jj/mm/aaaa.");
        }
    }

    /** Un nouvel abonnement commence entre aujourd'hui et dans un an. */
    private void verifierPeriode(LocalDate debut) throws SaisieException {
        LocalDate aujourdhui = LocalDate.now();
        if (debut.isBefore(aujourdhui)) {
            throw new SaisieException(Champ.DATE, "La date de début est déjà passée.");
        }
        if (debut.isAfter(aujourdhui.plusYears(1))) {
            throw new SaisieException(Champ.DATE, "La date de début est à plus d’un an.");
        }
    }

    /** Lettres, avec espaces, tirets et apostrophes, comme « N'Diaye » ou « Jean-Paul ». */
    private String verifierNom(Champ champ, String libelle, String texte) throws SaisieException {
        String valeur = obligatoire(champ, libelle, texte);
        if (!valeur.matches("\\p{L}[\\p{L}\\p{M} '’-]*")) {
            throw new SaisieException(champ, libelle + " incorrect : lettres uniquement.");
        }
        return valeur;
    }

    private Proprietaire verifierProprietaire(String nom, String prenom, String telephone)
            throws SaisieException {
        String nomPropre = verifierNom(Champ.NOM, "Nom", nom);
        String prenomPropre = verifierNom(Champ.PRENOM, "Prénom", prenom);
        String numero = obligatoire(Champ.TELEPHONE, "Téléphone", telephone)
                .replaceAll("\\s", "").replaceFirst("^(\\+|00)226", "");
        if (!numero.matches("[0-9]{8}")) {
            throw new SaisieException(Champ.TELEPHONE, "Téléphone incorrect : 8 chiffres attendus.");
        }
        return new Proprietaire(nomPropre, prenomPropre, numero);
    }

    private String verifierImmatriculation(String texte) throws SaisieException {
        String plaque = nettoyerImmatriculation(
                obligatoire(Champ.IMMATRICULATION, "Immatriculation", texte));
        if (!plaque.matches("[A-Z0-9]+")) {
            throw new SaisieException(Champ.IMMATRICULATION,
                    "Immatriculation incorrecte : lettres et chiffres uniquement.");
        }
        return plaque;
    }

    private String obligatoire(Champ champ, String libelle, String valeur) throws SaisieException {
        if (valeur == null || valeur.isBlank()) {
            throw new SaisieException(champ, "Le champ « " + libelle + " » est obligatoire.");
        }
        return valeur.trim();
    }

    /** « 11 aa-1234 » devient « 11AA1234 » : un véhicule n'a qu'une seule écriture. */
    public static String nettoyerImmatriculation(String texte) {
        return texte.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }

    private boolean memeNom(Proprietaire a, Proprietaire b) {
        return simplifier(a.getNomComplet()).equals(simplifier(b.getNomComplet()));
    }

    /** Enlève les accents et les majuscules pour comparer deux textes. */
    private static String simplifier(String texte) {
        return Normalizer.normalize(texte.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
