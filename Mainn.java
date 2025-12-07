import java.util.ArrayList;

public class Mainn{
    
    public static void main(String[] args) {
        String filename = "ts.txt";
        
        System.out.println("==============================================");
        System.out.println("     ANALYSEUR LEXICAL ET SYNTAXIQUE");
        System.out.println("==============================================\n");
        
        // ÉTAPE 1 : ANALYSE LEXICALE
        System.out.println("--- ANALYSE LEXICALE ---");
        ArrayList<Lexeme> lexemes = AnalyseurLexicale.analyserFichier(filename);
        
        if (lexemes.isEmpty()) {
            System.out.println("Erreur : Impossible d'analyser le fichier");
            return;
        }
        
        // AFFICHER TOUS LES LEXÈMES
        System.out.println("\n=== LEXEMES DÉTECTÉS ===");
        for (int i = 0; i < lexemes.size(); i++) {
            System.out.println(i + ": " + lexemes.get(i));
        }
        System.out.println("\nNombre total de lexèmes : " + lexemes.size());
        
        // ÉTAPE 2 : ANALYSE SYNTAXIQUE
        System.out.println("\n--- ANALYSE SYNTAXIQUE ---");
        AnalyseurSyntaxique analyseurSyntaxique = new AnalyseurSyntaxique(lexemes);
        analyseurSyntaxique.analyserProgramme();
        
        System.out.println("\n==============================================");
        System.out.println("          FIN DE L'ANALYSE");
        System.out.println("==============================================");
    }
}