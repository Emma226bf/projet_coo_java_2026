package presentation;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.Border;

/** Couleurs et formes communes aux écrans des abonnés. */
final class Style {
    static final Color BLEU = new Color(0x1B4F91);
    static final Color FOND = new Color(0xF4F5F7);
    static final Color GRIS = new Color(0xE5E8ED);
    static final Color BORDURE = new Color(0xB4BECD);
    static final Color TEXTE = new Color(0x1F2933);
    static final Color TEXTE_GRIS = new Color(0x5F6B7A);
    static final Color ROUGE = new Color(0xB91C1C);
    static final Color VERT = new Color(0x166534);

    static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font GRAS = new Font("Segoe UI", Font.BOLD, 13);
    static final Font SOUS_TITRE = new Font("Segoe UI", Font.BOLD, 16);
    static final Font TITRE = new Font("Segoe UI", Font.BOLD, 21);

    static {
        // Texte lisible dans la liste déroulante bloquée
        UIManager.put("ComboBox.disabledForeground", TEXTE_GRIS);
    }

    private Style() { }

    static Border bordure(Color couleur) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(couleur),
                BorderFactory.createEmptyBorder(7, 10, 7, 10));
    }

    static JButton bouton(String texte, boolean principal) {
        JButton b = new JButton(texte);
        b.setFont(GRAS);
        b.setFocusPainted(false);
        b.setBackground(principal ? BLEU : Color.WHITE);
        b.setForeground(principal ? Color.WHITE : TEXTE);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(principal ? BLEU : BORDURE),
                BorderFactory.createEmptyBorder(9, 18, 9, 18)));
        return b;
    }

    static JLabel label(String texte, Font police, Color couleur) {
        JLabel l = new JLabel(texte);
        l.setFont(police);
        l.setForeground(couleur);
        return l;
    }

    static String montant(int valeur) {
        return String.format("%,d", valeur).replaceAll("[^0-9]", " ") + " FCFA";
    }

    
    static JPanel info(String titre, JLabel valeur) {
        JPanel bloc = new JPanel(new GridLayout(2, 1, 0, 2));
        bloc.setBackground(GRIS);
        bloc.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        bloc.add(label(titre, NORMAL, TEXTE_GRIS));
        bloc.add(valeur);
        return bloc;
    }

  
    static JPanel boutons(Runnable annulation, String texteValider, Runnable validation) {
        JButton annuler = bouton("Annuler", false);
        JButton valider = bouton(texteValider, true);
        annuler.addActionListener(e -> annulation.run());
        valider.addActionListener(e -> validation.run());
        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        ligne.setOpaque(false);
        ligne.add(annuler);
        ligne.add(Box.createHorizontalStrut(12));
        ligne.add(valider);
        return ligne;
    }
}
