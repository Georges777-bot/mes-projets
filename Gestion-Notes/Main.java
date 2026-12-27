import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class Main {
    static class Note {
        String titre, texte;
        Note(String titre, String texte) { this.titre = titre; this.texte = texte; }
    }

    ArrayList<Note> notes = new ArrayList<>();
    JTextField champTitre = new JTextField();
    JTextArea zoneTexte = new JTextArea(6, 30);
    JTextField barreRecherche = new JTextField();
    DefaultListModel<String> modele = new DefaultListModel<>();
    JList<String> listeNotes = new JList<>(modele);
    JFrame fenetre;

    JButton bouton(String texte, Color fond) {
        JButton b = new JButton(texte);
        b.setFont(new Font("Arial", Font.PLAIN, 15));
        b.setBackground(fond);
        b.setForeground(Color.BLACK);
        b.setFocusPainted(false);
        return b;
    }

    void rafraichir() {
        String mot = barreRecherche.getText().toLowerCase();
        modele.clear();
        for (Note n : notes) {
            if (mot.isEmpty() || n.titre.toLowerCase().contains(mot) || n.texte.toLowerCase().contains(mot)) {
                modele.addElement(n.titre);
            }
        }
    }

    Note noteSelectionnee() {
        String titre = listeNotes.getSelectedValue();
        if (titre == null) return null;
        for (Note n : notes) if (n.titre.equals(titre)) return n;
        return null;
    }

    void sauvegarder() {
        try (BufferedWriter w = new BufferedWriter(new FileWriter("notes.txt"))) {
            for (Note n : notes) {
                String textePropre = n.texte.replace("\n", "\\n");
                w.write(n.titre + " | " + textePropre);
                w.newLine();
            }
        } catch (IOException e) { }
    }

    void charger() {
        File f = new File("notes.txt");
        if (!f.exists()) return;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String ligne;
            while ((ligne = r.readLine()) != null) {
                String[] parties = ligne.split(" \\| ", 2);
                if (parties.length == 2) notes.add(new Note(parties[0], parties[1].replace("\\n", "\n")));
            }
        } catch (IOException e) { }
    }

    Main() {
        charger();
        fenetre = new JFrame("Gestion de Notes");
        fenetre.setSize(750, 700);
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setLocationRelativeTo(null);
        fenetre.getContentPane().setBackground(new Color(25, 25, 25));
        fenetre.setLayout(new BorderLayout(10, 10));

        JLabel titre = new JLabel("Mes Notes 📝", SwingConstants.CENTER);
        titre.setFont(new Font("Arial", Font.BOLD, 28));
        titre.setForeground(Color.WHITE);
        fenetre.add(titre, BorderLayout.NORTH);

        JPanel centre = new JPanel();
        centre.setLayout(new BoxLayout(centre, BoxLayout.Y_AXIS));
        centre.setBackground(new Color(25, 25, 25));
        centre.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        barreRecherche.setFont(new Font("Arial", Font.PLAIN, 15));
        barreRecherche.setBackground(new Color(50, 50, 50));
        barreRecherche.setForeground(Color.WHITE);
        barreRecherche.setCaretColor(Color.WHITE);
        centre.add(new JLabel("🔍 Rechercher :") {{ setForeground(Color.WHITE); }});
        centre.add(barreRecherche);
        centre.add(Box.createVerticalStrut(10));

        champTitre.setFont(new Font("Arial", Font.PLAIN, 16));
        champTitre.setBackground(new Color(50, 50, 50));
        champTitre.setForeground(Color.WHITE);
        champTitre.setCaretColor(Color.WHITE);
        centre.add(new JLabel("Titre :") {{ setForeground(Color.WHITE); }});
        centre.add(champTitre);
        centre.add(Box.createVerticalStrut(10));

        zoneTexte.setFont(new Font("Arial", Font.PLAIN, 15));
        zoneTexte.setBackground(new Color(50, 50, 50));
        zoneTexte.setForeground(Color.WHITE);
        zoneTexte.setCaretColor(Color.WHITE);
        zoneTexte.setLineWrap(true);
        zoneTexte.setWrapStyleWord(true);
        centre.add(new JLabel("Texte :") {{ setForeground(Color.WHITE); }});
        centre.add(new JScrollPane(zoneTexte));
        centre.add(Box.createVerticalStrut(10));

        JButton btnAjouter = bouton("➕ Ajouter la note", new Color(64, 224, 208));
        centre.add(btnAjouter);
        centre.add(Box.createVerticalStrut(15));

        listeNotes.setFont(new Font("Arial", Font.PLAIN, 16));
        listeNotes.setBackground(new Color(35, 35, 35));
        listeNotes.setForeground(Color.WHITE);
        centre.add(new JLabel("Tes notes (clique pour ouvrir) :") {{ setForeground(Color.WHITE); }});
        centre.add(new JScrollPane(listeNotes));

        fenetre.add(centre, BorderLayout.CENTER);

        JPanel bas = new JPanel(new FlowLayout());
        bas.setBackground(new Color(25, 25, 25));
        JButton btnModifier = bouton("✏️ Modifier", new Color(64, 224, 208));
        JButton btnSupprimer = bouton("🗑️ Supprimer", new Color(230, 120, 100));
        JButton btnToutEffacer = bouton("🧹 Tout effacer", new Color(230, 120, 100));
        bas.add(btnModifier); bas.add(btnSupprimer); bas.add(btnToutEffacer);
        fenetre.add(bas, BorderLayout.SOUTH);

        btnAjouter.addActionListener(e -> {
            String t = champTitre.getText().trim();
            if (t.isEmpty()) { JOptionPane.showMessageDialog(fenetre, "Écris un titre !"); return; }
            notes.add(new Note(t, zoneTexte.getText()));
            sauvegarder(); rafraichir();
            champTitre.setText(""); zoneTexte.setText("");
            JOptionPane.showMessageDialog(fenetre, "Note ajoutée ! ✅");
        });

        listeNotes.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Note n = noteSelectionnee();
                if (n != null) { champTitre.setText(n.titre); zoneTexte.setText(n.texte); }
            }
        });

        btnModifier.addActionListener(e -> {
            Note n = noteSelectionnee();
            if (n == null) { JOptionPane.showMessageDialog(fenetre, "Sélectionne d'abord une note !"); return; }
            if (champTitre.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(fenetre, "Écris un titre !"); return; }
            n.titre = champTitre.getText().trim();
            n.texte = zoneTexte.getText();
            sauvegarder(); rafraichir();
            JOptionPane.showMessageDialog(fenetre, "Note modifiée ! ✅");
        });

        btnSupprimer.addActionListener(e -> {
            Note n = noteSelectionnee();
            if (n == null) { JOptionPane.showMessageDialog(fenetre, "Sélectionne d'abord une note !"); return; }
            if (JOptionPane.showConfirmDialog(fenetre, "Supprimer cette note ?", "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                notes.remove(n); sauvegarder(); rafraichir();
                champTitre.setText(""); zoneTexte.setText("");
            }
        });

        btnToutEffacer.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(fenetre, "Effacer toutes les notes ?", "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                notes.clear(); sauvegarder(); rafraichir();
                champTitre.setText(""); zoneTexte.setText("");
            }
        });

        barreRecherche.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { rafraichir(); }
        });

        rafraichir();
        fenetre.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main());
    }
}