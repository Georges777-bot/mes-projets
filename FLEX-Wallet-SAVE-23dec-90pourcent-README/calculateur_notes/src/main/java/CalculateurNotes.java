import java.util.Scanner;

/**
 * Programme pour calculer les notes d'un étudiant
 */
public class CalculateurNotes {
    
    // Tableau des notes de l'étudiant
    private static final double[] NOTES = {15, 18, 12, 16, 14};
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=== Calculateur de Notes pour Étudiant ===");
        System.out.println();
        
        // Afficher les notes individuelles
        System.out.print("Veuillez entrer le nom de l'étudiant: ");
        String nomEtudiant = scanner.nextLine();
        
        System.out.println("\nNotes de l'étudiant " + nomEtudiant + ":");
        for (int i = 0; i < NOTES.length; i++) {
            System.out.printf("Note %d: %.2f%n", i + 1, NOTES[i]);
        }
        
        // Calculer la moyenne
        double moyenne = calculerMoyenne(NOTES);
        System.out.println("\nMoyenne générale: " + moyenne);
        
        // Afficher les statistiques
        afficherStatistiques(NOTES);
        
        // Classifier le résultat
        String evaluation = evaluerPerformance(moyenne);
        System.out.println("\nÉvaluation: " + evaluation);
        
        scanner.close();
    }
    
    /**
     * Calcule la moyenne des notes
     */
    public static double calculerMoyenne(double[] notes) {
        double somme = 0;
        for (double note : notes) {
            somme += note;
        }
        return somme / notes.length;
    }
    
    /**
     * Affiche les statistiques des notes
     */
    public static void afficherStatistiques(double[] notes) {
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;
        
        for (double note : notes) {
            if (note < min) {
                min = note;
            }
            if (note > max) {
                max = note;
            }
        }
        
        System.out.println("\nStatistiques:");
        System.out.println("Note minimale: " + min);
        System.out.println("Note maximale: " + max);
    }
    
    /**
     * Évalue la performance de l'étudiant selon sa moyenne
     */
    public static String evaluerPerformance(double moyenne) {
        if (moyenne >= 16) {
            return "Excellent! L'étudiant a un très bon résultat.";
        } else if (moyenne >= 14) {
            return "Bien! L'étudiant a un bon résultat.";
        } else if (moyenne >= 10) {
            return "Passable. L'étudiant doit travailler plus sur certains sujets.";
        } else {
            return "Insuffisant. L'étudiant doit réviser et améliorer ses résultats.";
        }
    }
}
