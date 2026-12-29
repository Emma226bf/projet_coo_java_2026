package presentation;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.JLabel;
import javax.swing.JPanel;
import metier.Abonnement;
import metier.ServiceAbonnement;

/** Montre la nouvelle période et le montant, sous la liste, puis attend la confirmation. */
class PanneauRenouvellement extends JPanel {
    private final EcranAbonnes ecran;
    private final ServiceAbonnement service;
    private final Abonnement nouveau;

    PanneauRenouvellement(EcranAbonnes ecran, ServiceAbonnement service,
                          Abonnement actuel, Abonnement nouveau) {
        super(new BorderLayout(0, 12));
        this.ecran = ecran;
        this.service = service;
        this.nouveau = nouveau;
        setOpaque(false);

        String titre = "Renouveler l’abonnement de "
                + actuel.getVehicule().getProprietaire().getNomComplet()
                + " (" + actuel.getVehicule().getImmatriculation() + ")";
        add(Style.label(titre, Style.SOUS_TITRE, Style.TEXTE), BorderLayout.NORTH);

        JPanel resume = new JPanel(new GridLayout(1, 3, 14, 0));
        resume.setOpaque(false);
        resume.add(Style.info("Période actuelle", valeur(texte(actuel))));
        resume.add(Style.info("Nouvelle période", valeur(texte(nouveau))));
        resume.add(Style.info("Montant", valeur(Style.montant(nouveau.getMontant()))));
        add(resume, BorderLayout.CENTER);
        add(Style.boutons(ecran::fermerPanneau, "Confirmer", this::enregistrer),
                BorderLayout.SOUTH);
    }

    private void enregistrer() {
        try {
            service.enregistrerRenouvellement(nouveau);
            ecran.terminer("Abonnement renouvelé.");
        } catch (SQLException e) {
            ecran.signalerEchec(e);
        }
    }

    private JLabel valeur(String texte) {
        return Style.label(texte, Style.GRAS, Style.TEXTE);
    }

    private String texte(Abonnement a) {
        return a.getDateDebut().format(ServiceAbonnement.FORMAT_DATE) + " au "
                + a.getDateFin().format(ServiceAbonnement.FORMAT_DATE);
    }
}
