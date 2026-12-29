package presentation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import metier.Abonnement;
import metier.Proprietaire;
import metier.SaisieException;
import metier.SaisieException.Champ;
import metier.ServiceAbonnement;
import metier.TypeVehicule;

/** Formulaire affiché sous la liste : ajout, ou modification si un abonnement est fourni. */
class FormulaireAbonnement extends JPanel {
    private final EcranAbonnes ecran;
    private final ServiceAbonnement service;
    private final Abonnement aModifier; // null pour un ajout
    private final JTextField nom = new JTextField();
    private final JTextField prenom = new JTextField();
    private final JTextField telephone = new JTextField();
    private final JTextField immatriculation = new JTextField();
    private final JTextField dateDebut = new JTextField();
    private final JComboBox<TypeVehicule> type = new JComboBox<>(TypeVehicule.values());
    private final JLabel dateFin = Style.label(" ", Style.GRAS, Style.TEXTE);
    private final JLabel montant = Style.label(" ", Style.GRAS, Style.TEXTE);
    private final Map<Champ, JComponent> champs = new EnumMap<>(Champ.class);
    private final Map<Champ, JLabel> erreurs = new EnumMap<>(Champ.class);

    FormulaireAbonnement(EcranAbonnes ecran, ServiceAbonnement service, Abonnement aModifier) {
        super(new BorderLayout(0, 10));
        this.ecran = ecran;
        this.service = service;
        this.aModifier = aModifier;
        setOpaque(false);
        construire();
        if (aModifier == null) {
            preparerAjout();
        } else {
            remplir(aModifier);
        }
    }

    // ---------- Construction ----------

    private void construire() {
        JPanel grille = new JPanel(new GridLayout(2, 3, 14, 0));
        grille.setOpaque(false);
        grille.add(creerChamp(Champ.NOM, "Nom", nom));
        grille.add(creerChamp(Champ.PRENOM, "Prénom", prenom));
        grille.add(creerChamp(Champ.TELEPHONE, "Téléphone", telephone));
        grille.add(creerChamp(Champ.IMMATRICULATION, "Immatriculation", immatriculation));
        grille.add(creerChamp(Champ.TYPE, "Type de véhicule", type));
        grille.add(creerChamp(Champ.DATE, "Date de début", dateDebut));

        // Même grille que les champs, pour garder les colonnes alignées
        JPanel bas = new JPanel(new GridLayout(1, 3, 14, 0));
        bas.setOpaque(false);
        bas.add(Style.info("Date de fin", dateFin));
        bas.add(Style.info("Montant", montant));
        JPanel boutons = new JPanel(new BorderLayout());
        boutons.setOpaque(false);
        boutons.add(Style.boutons(ecran::fermerPanneau, "Enregistrer", this::enregistrer),
                BorderLayout.SOUTH);
        bas.add(boutons);

        String titre = aModifier == null ? "Ajouter un abonnement" : "Modifier un abonné";
        add(Style.label(titre, Style.SOUS_TITRE, Style.TEXTE), BorderLayout.NORTH);
        add(grille, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        // La touche Entrée enregistre, comme le bouton
        for (JTextField champ : new JTextField[] {nom, prenom, telephone, immatriculation, dateDebut}) {
            champ.addActionListener(e -> enregistrer());
        }
    }

    /** Place le curseur dans le premier champ. */
    void commencerSaisie() {
        nom.requestFocusInWindow();
    }

    private JPanel creerChamp(Champ champ, String libelle, JComponent saisie) {
        saisie.setFont(Style.NORMAL);
        saisie.setPreferredSize(new Dimension(250, 36));
        saisie.setBackground(Color.WHITE);
        JLabel erreur = Style.label(" ", Style.NORMAL.deriveFont(12f), Style.ROUGE);
        erreur.setVerticalAlignment(JLabel.TOP);
        erreur.setPreferredSize(new Dimension(250, 34)); // place pour deux lignes
        JLabel titre = Style.label(libelle, Style.GRAS, Style.TEXTE);
        titre.setLabelFor(saisie);
        champs.put(champ, saisie);
        erreurs.put(champ, erreur);
        colorer(saisie, Style.BORDURE);

        JPanel bloc = new JPanel(new BorderLayout(0, 4));
        bloc.setOpaque(false);
        bloc.add(titre, BorderLayout.NORTH);
        bloc.add(saisie, BorderLayout.CENTER);
        bloc.add(erreur, BorderLayout.SOUTH);
        return bloc;
    }

    // ---------- Remplissage ----------

    private void preparerAjout() {
        type.setSelectedItem(null);
        dateDebut.setText(LocalDate.now().format(ServiceAbonnement.FORMAT_DATE));
        type.addActionListener(e -> calculer());
        dateDebut.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { calculer(); }
            @Override public void removeUpdate(DocumentEvent e) { calculer(); }
            @Override public void changedUpdate(DocumentEvent e) { calculer(); }
        });
        calculer();
    }

    private void remplir(Abonnement a) {
        Proprietaire p = a.getVehicule().getProprietaire();
        nom.setText(p.getNom());
        prenom.setText(p.getPrenom());
        telephone.setText(p.getTelephone());
        immatriculation.setText(a.getVehicule().getImmatriculation());
        type.setSelectedItem(a.getVehicule().getType());
        dateDebut.setText(a.getDateDebut().format(ServiceAbonnement.FORMAT_DATE));
        dateFin.setText(a.getDateFin().format(ServiceAbonnement.FORMAT_DATE));
        montant.setText(Style.montant(a.getMontant()));
        for (JComponent bloque : new JComponent[] {immatriculation, type, dateDebut}) {
            bloque.setEnabled(false);
            bloque.setBackground(Style.GRIS);
        }
        immatriculation.setDisabledTextColor(Style.TEXTE_GRIS);
        dateDebut.setDisabledTextColor(Style.TEXTE_GRIS);
    }

    /** Affiche la date de fin et le montant dès que la saisie le permet. */
    private void calculer() {
        effacerErreur(Champ.TYPE);
        effacerErreur(Champ.DATE);
        dateFin.setText(" ");
        montant.setText(" ");
        try {
            LocalDate debut = service.lireDate(dateDebut.getText());
            dateFin.setText(Abonnement.calculerDateFin(debut).format(ServiceAbonnement.FORMAT_DATE));
        } catch (SaisieException e) {
            // Date en cours de frappe : l'erreur s'affichera au clic sur « Enregistrer »
        }
        if (type.getSelectedItem() == null) return;
        try {
            montant.setText(Style.montant(service.lirePrix((TypeVehicule) type.getSelectedItem())));
        } catch (SaisieException e) {
            afficherErreur(e);
        } catch (SQLException e) {
            ecran.signalerEchec(e);
        }
    }

    // ---------- Enregistrement ----------

    private void enregistrer() {
        for (Champ champ : Champ.values()) effacerErreur(champ);
        try {
            if (aModifier == null) {
                service.ajouter(nom.getText(), prenom.getText(), telephone.getText(),
                        immatriculation.getText(), (TypeVehicule) type.getSelectedItem(),
                        dateDebut.getText());
            } else {
                service.modifier(aModifier.getVehicule().getProprietaire(),
                        nom.getText(), prenom.getText(), telephone.getText());
            }
            ecran.terminer(aModifier == null
                    ? "Abonnement enregistré." : "Modification enregistrée.");
        } catch (SaisieException e) {
            afficherErreur(e); // le formulaire reste ouvert, rien n'est perdu
            champs.get(e.getChamp()).requestFocusInWindow();
        } catch (SQLException e) {
            ecran.signalerEchec(e);
        }
    }

    private void afficherErreur(SaisieException e) {
        // <html> permet au message de passer à la ligne ; le nom affiché vient de la
        // saisie, donc on neutralise le caractère <
        erreurs.get(e.getChamp()).setText(
                "<html>" + e.getMessage().replace("&", "&amp;").replace("<", "&lt;") + "</html>");
        colorer(champs.get(e.getChamp()), Style.ROUGE);
    }

    private void effacerErreur(Champ champ) {
        erreurs.get(champ).setText(" ");
        colorer(champs.get(champ), Style.BORDURE);
    }

    private void colorer(JComponent saisie, Color couleur) {
        saisie.setBorder(saisie instanceof JComboBox
                ? BorderFactory.createLineBorder(couleur) : Style.bordure(couleur));
    }
}
