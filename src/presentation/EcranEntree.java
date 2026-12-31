package presentation;
// ibrahim

import donnees.TicketDAO;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import metier.*;

public class EcranEntree extends JPanel {
    // 1. Ce que l'agent remplit
    private final JTextField txtImmatriculation = new JTextField(20);
    private final JComboBox<TypeVehicule> cmbType = new JComboBox<>(TypeVehicule.values());
    private final JComboBox<String> cmbPlace = new JComboBox<>();
    private final JButton btnEnregistrer = Style.bouton("Enregistrer l'entrée", true);

    // 2. Ce que le programme affiche
    private final JLabel lblStatut = Style.label("…", Style.NORMAL, Style.TEXTE);
    private final JLabel lblMessage = Style.label(" ", Style.GRAS, Style.ROUGE);
    private final JLabel lblNumeroTicket = Style.label("Ticket n° …", Style.SOUS_TITRE, Style.TEXTE);
    private final JLabel lblDateEntree = Style.label("Entrée : …", Style.NORMAL, Style.TEXTE);

    // 3. Ce dont l'écran a besoin pour travailler
    private final TicketDAO dao = new TicketDAO();
    private final Agent agent;
    private List<Place> placesLibres = List.of();

    public EcranEntree(Agent agent) {
        this.agent = agent;
        setBackground(Style.FOND);
        setLayout(new FlowLayout(FlowLayout.LEFT, 24, 20));
        add(creerFormulaire());

        cmbType.addActionListener(e -> chargerPlaces());
        btnEnregistrer.addActionListener(e -> enregistrer());
        txtImmatriculation.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                afficherMessage(" ", Style.ROUGE); // efface l'ancien message
            }

            @Override
            public void focusLost(FocusEvent e) {
                afficherStatut();
            }
        });
        // Recharge les places quand l'onglet s'ouvre : une sortie a pu en libérer une
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                chargerPlaces();
            }
        });
        chargerPlaces();
    }

    // Place les éléments dans la fenêtre, de haut en bas
    private JPanel creerFormulaire() {
        JPanel lignes = new JPanel(new GridLayout(0, 2, 12, 12));
        lignes.setOpaque(false);
        lignes.add(Style.label("Immatriculation", Style.GRAS, Style.TEXTE));
        lignes.add(txtImmatriculation);
        lignes.add(Style.label("Type", Style.GRAS, Style.TEXTE));
        lignes.add(cmbType);
        lignes.add(Style.label("N° de place", Style.GRAS, Style.TEXTE));
        lignes.add(cmbPlace);
        lignes.add(Style.label("Statut", Style.GRAS, Style.TEXTE));
        lignes.add(lblStatut);

        JPanel formulaire = new JPanel(new GridLayout(0, 1, 0, 12));
        formulaire.setOpaque(false);
        formulaire.add(btnEnregistrer);
        formulaire.add(lblMessage);
        formulaire.add(lblNumeroTicket);
        formulaire.add(lblDateEntree);

        JPanel tout = new JPanel(new BorderLayout(0, 20));
        tout.setOpaque(false);
        tout.add(Style.label("Entrée d'un véhicule", Style.TITRE, Style.TEXTE), BorderLayout.NORTH);
        tout.add(lignes, BorderLayout.CENTER);
        tout.add(formulaire, BorderLayout.SOUTH);
        return tout;
    }

    // Remplit la liste avec les places libres du type choisi
    public final void chargerPlaces() {
        try {
            placesLibres = dao.listerPlacesLibres((TypeVehicule) cmbType.getSelectedItem());
            cmbPlace.removeAllItems();
            for (Place place : placesLibres) {
                cmbPlace.addItem(place.getNumero());
            }
        } catch (SQLException e) {
            afficherMessage("Impossible de lire les places.", Style.ROUGE);
        }
    }

    // Affiche « Abonné » ou « Non abonné »
    private void afficherStatut() {
        String immatriculation = lireImmatriculation();
        if (immatriculation.isEmpty()) {
            lblStatut.setText("…");
            return;
        }
        try {
            boolean abonne = dao.estAbonne(immatriculation, LocalDate.now());
            lblStatut.setText(abonne ? "Abonné" : "Non abonné");
        } catch (SQLException e) {
            lblStatut.setText("Inconnu");
        }
    }

    // Vérifie la saisie, puis enregistre l'entrée
    private void enregistrer() {
        String immatriculation = lireImmatriculation();
        TypeVehicule type = (TypeVehicule) cmbType.getSelectedItem();

        if (immatriculation.isEmpty()) {
            afficherMessage("L'immatriculation est obligatoire.", Style.ROUGE);
            return;
        }
        if (!immatriculation.matches("[A-Z0-9]+")) {
            afficherMessage("Immatriculation incorrecte : lettres et chiffres seulement.", Style.ROUGE);
            return;
        }
        if (placesLibres.isEmpty()) {
            afficherMessage("Aucune place disponible pour ce type.", Style.ROUGE);
            return;
        }
        try {
            if (dao.estDejaGare(immatriculation)) {
                afficherMessage("Ce véhicule est déjà dans le parking.", Style.ROUGE);
                return;
            }
            TypeVehicule typeConnu = dao.lireType(immatriculation);
            if (typeConnu != null && typeConnu != type) {
                afficherMessage("Ce véhicule est enregistré comme " + typeConnu + ".", Style.ROUGE);
                return;
            }
            Place place = placesLibres.get(cmbPlace.getSelectedIndex());
            Vehicule vehicule = Vehicule.creer(type, immatriculation, null);
            int numero = dao.enregistrerEntree(vehicule, place, agent);

            afficherStatut();
            lblNumeroTicket.setText("Ticket n° " + numero + " - Place " + place.getNumero());
            lblDateEntree.setText("Entrée : " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            afficherMessage("Entrée enregistrée.", Style.VERT);
            txtImmatriculation.setText("");
            chargerPlaces();
        } catch (SQLException e) {
            afficherMessage("L'entrée n'a pas été enregistrée. Réessayez.", Style.ROUGE);
        }
    }

    // « 22 bb 4455 » devient « 22BB4455 », comme dans l'écran Abonnés
    private String lireImmatriculation() {
        return ServiceAbonnement.nettoyerImmatriculation(txtImmatriculation.getText());
    }

    private void afficherMessage(String texte, Color couleur) {
        lblMessage.setText(texte);
        lblMessage.setForeground(couleur);
    }
}