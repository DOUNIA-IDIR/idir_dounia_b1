import java.util.ArrayList;

/**
 * Analyseur Syntaxique Descendant Récursif Manuel - LL(1)
 * Robuste pour tout code Java standard
 * Vérifie : if/else, déclarations, affectations, comparaisons
 * Ignore : while, for, switch, try-catch, etc.
 */
public class AnalyseurSyntaxique {
    
    private ArrayList<Lexeme> lexemes;
    private int position;
    private ArrayList<String> erreurs;
    
    public AnalyseurSyntaxique(ArrayList<Lexeme> lexemes) {
        this.lexemes = lexemes;
        this.position = 0;
        this.erreurs = new ArrayList<>();
    }
    
    // ==================== MÉTHODES UTILITAIRES ====================
    
    private Lexeme lexemeCourant() {
        if (position >= lexemes.size()) return null;
        return lexemes.get(position);
    }
    
    private void avancer() {
        position++;
    }
    
    private boolean verifier(String type, String valeur) {
        Lexeme lex = lexemeCourant();
        if (lex == null) return false;
        if (!lex.getType().equals(type)) return false;
        if (valeur != null && !lex.getValeur().equals(valeur)) return false;
        return true;
    }
    
    private void attendu(String type, String valeur) {
        if (verifier(type, valeur)) {
            avancer();
        } else {
            ajouterErreur("Attendu " + type + (valeur != null ? " '" + valeur + "'" : ""));
        }
    }
    
    private void ajouterErreur(String message) {
        Lexeme lex = lexemeCourant();
        String trouve = lex != null ? lex.getType() + " '" + lex.getValeur() + "'" : "FIN";
        erreurs.add("Position " + position + ": " + message + ", trouvé " + trouve);
    }
    
    private boolean estType() {
        Lexeme lex = lexemeCourant();
        if (lex == null) return false;
        String val = lex.getValeur();
        return val.equals("int") || val.equals("double") || val.equals("boolean") || 
               val.equals("String") || val.equals("void") || val.equals("char") || 
               val.equals("long") || val.equals("float") || val.equals("byte") || 
               val.equals("short") || val.equals("Scanner") || 
               lex.getType().equals("IDENTIFICATEUR");
    }
    
    private boolean estModificateur() {
        Lexeme lex = lexemeCourant();
        if (lex == null) return false;
        String val = lex.getValeur();
        return val.equals("public") || val.equals("private") || val.equals("protected") || 
               val.equals("static") || val.equals("final") || val.equals("abstract") ||
               val.equals("synchronized") || val.equals("native") || val.equals("strictfp") ||
               val.equals("transient") || val.equals("volatile");
    }
    
    private boolean estMotCleInstruction() {
        Lexeme lex = lexemeCourant();
        if (lex == null) return false;
        String val = lex.getValeur();
        return val.equals("if") || val.equals("else") || val.equals("while") || 
               val.equals("for") || val.equals("do") || val.equals("switch") ||
               val.equals("return") || val.equals("break") || val.equals("continue") ||
               val.equals("try") || val.equals("catch") || val.equals("finally") ||
               val.equals("throw") || val.equals("synchronized");
    }
    
    // ==================== GRAMMAIRE LL(1) ====================
    
    /**
     * Programme → Import* Classe+
     */
    public void analyserProgramme() {
        while (verifier("MOT_CLE", "import")) {
            analyserImport();
        }
        
        while (position < lexemes.size()) {
            if (estModificateur() || verifier("MOT_CLE", "class") || 
                verifier("MOT_CLE", "interface") || verifier("MOT_CLE", "enum")) {
                analyserClasse();
            } else {
                ajouterErreur("Déclaration de classe attendue");
                avancer();
            }
        }
        afficherRapport();
    }
    
    /**
     * Import → import (static)? IDENTIFICATEUR (.IDENTIFICATEUR)* (.*)?  ;
     */
    private void analyserImport() {
        attendu("MOT_CLE", "import");
        
        if (verifier("MOT_CLE", "static")) {
            avancer();
        }
        
        if (verifier("IDENTIFICATEUR", null) || verifier("MOT_CLE", null)) {
            avancer();
        }
        
        while (verifier("SEPARATEUR", ".")) {
            avancer();
            if (verifier("IDENTIFICATEUR", null) || verifier("MOT_CLE", null) || 
                verifier("OPERATEUR", "*")) {
                avancer();
            }
        }
        
        attendu("SEPARATEUR", ";");
    }
    
    /**
     * Classe → Modificateur* (class|interface|enum) IDENTIFICATEUR ExtendsOpt ImplementsOpt { Membre* }
     */
    private void analyserClasse() {
        while (estModificateur()) {
            avancer();
        }
        
        if (verifier("MOT_CLE", "class") || verifier("MOT_CLE", "interface") || 
            verifier("MOT_CLE", "enum")) {
            avancer();
        } else {
            attendu("MOT_CLE", "class");
        }
        
        attendu("IDENTIFICATEUR", null);
        
        if (verifier("MOT_CLE", "extends")) {
            avancer();
            attendu("IDENTIFICATEUR", null);
        }
        
        if (verifier("MOT_CLE", "implements")) {
            avancer();
            attendu("IDENTIFICATEUR", null);
            while (verifier("SEPARATEUR", ",")) {
                avancer();
                attendu("IDENTIFICATEUR", null);
            }
        }
        
        attendu("SEPARATEUR", "{");
        
        while (!verifier("SEPARATEUR", "}") && lexemeCourant() != null) {
            analyserMembre();
        }
        
        attendu("SEPARATEUR", "}");
    }
    
    /**
     * Membre → Modificateur* Type TableauOpt IDENTIFICATEUR Suite
     * Suite → ( Parametres ) ThrowsOpt { Instruction* }  // Méthode
     *       | InitOpt ;                                   // Variable
     */
    private void analyserMembre() {
        while (estModificateur()) {
            avancer();
        }
        
        if (verifier("IDENTIFICATEUR", null)) {
            Lexeme suivant = (position + 1 < lexemes.size()) ? lexemes.get(position + 1) : null;
            if (suivant != null && suivant.getValeur().equals("(")) {
                avancer();
                analyserMethode();
                return;
            }
        }
        
        if (!estType()) {
            ajouterErreur("Type ou constructeur attendu");
            avancer();
            return;
        }
        avancer();
        
        while (verifier("SEPARATEUR", "[")) {
            avancer();
            attendu("SEPARATEUR", "]");
        }
        
        attendu("IDENTIFICATEUR", null);
        
        if (verifier("SEPARATEUR", "(")) {
            analyserMethode();
        } else {
            analyserVariableSuite();
        }
    }
    
    /**
     * Methode → ( Parametres? ) ThrowsOpt (Bloc | ;)
     */
    private void analyserMethode() {
        attendu("SEPARATEUR", "(");
        
        if (!verifier("SEPARATEUR", ")")) {
            analyserParametres();
        }
        
        attendu("SEPARATEUR", ")");
        
        if (verifier("MOT_CLE", "throws")) {
            avancer();
            attendu("IDENTIFICATEUR", null);
            while (verifier("SEPARATEUR", ",")) {
                avancer();
                attendu("IDENTIFICATEUR", null);
            }
        }
        
        if (verifier("SEPARATEUR", ";")) {
            avancer();
        } else {
            attendu("SEPARATEUR", "{");
            
            while (!verifier("SEPARATEUR", "}") && lexemeCourant() != null) {
                analyserInstruction();
            }
            
            attendu("SEPARATEUR", "}");
        }
    }
    
    /**
     * Parametres → Type TableauOpt IDENTIFICATEUR (, Type TableauOpt IDENTIFICATEUR)*
     */
    private void analyserParametres() {
        if (!estType()) {
            ajouterErreur("Type de paramètre attendu");
            return;
        }
        avancer();
        
        while (verifier("SEPARATEUR", "[")) {
            avancer();
            attendu("SEPARATEUR", "]");
        }
        
        if (verifier("SEPARATEUR", ".")) {
            if (verifier("SEPARATEUR", ".") && 
                position + 1 < lexemes.size() && 
                lexemes.get(position + 1).getValeur().equals(".")) {
                avancer();
                avancer();
                avancer();
            }
        }
        
        attendu("IDENTIFICATEUR", null);
        
        while (verifier("SEPARATEUR", ",")) {
            avancer();
            if (!estType()) {
                ajouterErreur("Type de paramètre attendu");
                break;
            }
            avancer();
            
            while (verifier("SEPARATEUR", "[")) {
                avancer();
                attendu("SEPARATEUR", "]");
            }
            
            attendu("IDENTIFICATEUR", null);
        }
    }
    
    /**
     * VariableSuite → InitOpt ;
     */
    private void analyserVariableSuite() {
        if (verifier("OPERATEUR", "=")) {
            avancer();
            analyserExpressionComplete();
        }
        attendu("SEPARATEUR", ";");
    }
    
    /**
     * Instruction → InstructionIf
     *             | DeclarationLocale
     *             | Affectation
     *             | Return / Break / Continue
     *             | Bloc
     *             | AutreInstruction (while, for, try, etc.)
     */
    private void analyserInstruction() {
        Lexeme lex = lexemeCourant();
        if (lex == null) return;
        
        String type = lex.getType();
        String valeur = lex.getValeur();
        
        if (valeur.equals("if")) {
            analyserInstructionIf();
        }
        else if (valeur.equals("return") || valeur.equals("break") || valeur.equals("continue")) {
            analyserInstructionSimple();
        }
        else if (valeur.equals("{")) {
            analyserBloc();
        }
        else if (valeur.equals("while") || valeur.equals("for") || valeur.equals("do")) {
            ignorerBoucle();
        }
        else if (valeur.equals("switch")) {
            ignorerSwitch();
        }
        else if (valeur.equals("try")) {
            ignorerTryCatch();
        }
        else if (valeur.equals("synchronized")) {
            ignorerSynchronized();
        }
        else if (valeur.equals(";")) {
            avancer();
        }
        else if (estTypeConnu(valeur) && estDeclaration()) {
            analyserDeclarationLocale();
        }
        else if (type.equals("IDENTIFICATEUR")) {
            analyserAffectationOuAppel();
        }
        else {
            ajouterErreur("Instruction invalide");
            avancer();
        }
    }
    
    /**
     * Vérifie si c'est une déclaration de variable locale
     * Type IDENTIFICATEUR = ...
     */
    private boolean estDeclaration() {
        if (position + 1 >= lexemes.size()) return false;
        
        Lexeme actuel = lexemeCourant();
        Lexeme suivant = lexemes.get(position + 1);
        
        if (actuel != null && estTypeConnu(actuel.getValeur()) && 
            suivant.getType().equals("IDENTIFICATEUR")) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Types primitifs et classes courantes
     */
    private boolean estTypeConnu(String val) {
        return val.equals("int") || val.equals("double") || val.equals("boolean") || 
               val.equals("String") || val.equals("void") || val.equals("char") || 
               val.equals("long") || val.equals("float") || val.equals("byte") || 
               val.equals("short") || val.equals("Scanner");
    }
    
    /**
     * InstructionIf → if ( Condition ) Bloc ElseOpt
     */
    private void analyserInstructionIf() {
        attendu("MOT_CLE", "if");
        attendu("SEPARATEUR", "(");
        analyserCondition();
        attendu("SEPARATEUR", ")");
        analyserBloc();
        
        if (verifier("MOT_CLE", "else")) {
            avancer();
            if (verifier("MOT_CLE", "if")) {
                analyserInstructionIf();
            } else {
                analyserBloc();
            }
        }
    }
    
    /**
     * Condition → Expression (OpComp Expression)?
     */
    private void analyserCondition() {
        analyserExpression();
        
        Lexeme lex = lexemeCourant();
        if (lex != null && lex.getType().equals("OPERATEUR")) {
            String op = lex.getValeur();
            if (op.equals("==") || op.equals("!=") || op.equals("<") || 
                op.equals(">") || op.equals("<=") || op.equals(">=") ||
                op.equals("&&") || op.equals("||")) {
                avancer();
                analyserCondition();
            }
        }
    }
    
    /**
     * Bloc → { Instruction* } | Instruction
     */
    private void analyserBloc() {
        if (verifier("SEPARATEUR", "{")) {
            attendu("SEPARATEUR", "{");
            
            while (!verifier("SEPARATEUR", "}") && lexemeCourant() != null) {
                analyserInstruction();
            }
            
            attendu("SEPARATEUR", "}");
        } else {
            analyserInstruction();
        }
    }
    
    /**
     * InstructionSimple → (return|break|continue) Expression? ;
     */
    private void analyserInstructionSimple() {
        avancer();
        
        if (!verifier("SEPARATEUR", ";")) {
            analyserExpressionComplete();
        }
        
        attendu("SEPARATEUR", ";");
    }
    
    /**
     * DeclarationLocale → Type TableauOpt IDENTIFICATEUR InitOpt ;
     */
    private void analyserDeclarationLocale() {
        if (!estType()) {
            ajouterErreur("Type attendu");
            return;
        }
        avancer();
        
        while (verifier("SEPARATEUR", "[")) {
            avancer();
            attendu("SEPARATEUR", "]");
        }
        
        attendu("IDENTIFICATEUR", null);
        
        if (verifier("OPERATEUR", "=")) {
            avancer();
            analyserExpressionComplete();
        }
        
        attendu("SEPARATEUR", ";");
    }
    
    /**
     * AffectationOuAppel → IDENTIFICATEUR Suite
     * Suite peut inclure des accès tableaux [expr] avant l'affectation
     */
    private void analyserAffectationOuAppel() {
        avancer();
        
        Lexeme lex = lexemeCourant();
        if (lex == null) return;
        
        String valeur = lex.getValeur();
        
        while (valeur != null && (valeur.equals("[") || valeur.equals(".") || valeur.equals("("))) {
            if (valeur.equals("[")) {
                avancer();
                analyserExpressionComplete();
                attendu("SEPARATEUR", "]");
            } else if (valeur.equals(".")) {
                avancer();
                if (verifier("IDENTIFICATEUR", null) || verifier("MOT_CLE", null)) {
                    avancer();
                }
            } else if (valeur.equals("(")) {
                avancer();
                if (!verifier("SEPARATEUR", ")")) {
                    analyserArguments();
                }
                attendu("SEPARATEUR", ")");
                
                lex = lexemeCourant();
                if (lex != null && (lex.getValeur().equals(".") || lex.getValeur().equals("["))) {
                    valeur = lex.getValeur();
                    continue;
                }
                
                if (verifier("SEPARATEUR", ";")) {
                    avancer();
                }
                return;
            }
            
            lex = lexemeCourant();
            if (lex == null) return;
            valeur = lex.getValeur();
        }
        
        if (valeur != null && (valeur.equals("=") || valeur.equals("+=") || valeur.equals("-=") || 
            valeur.equals("*=") || valeur.equals("/=") || valeur.equals("%=") ||
            valeur.equals("&=") || valeur.equals("|=") || valeur.equals("^="))) {
            avancer();
            analyserExpressionComplete();
            attendu("SEPARATEUR", ";");
        }
        else if (valeur != null && (valeur.equals("++") || valeur.equals("--"))) {
            avancer();
            attendu("SEPARATEUR", ";");
        }
        else if (valeur != null && valeur.equals(";")) {
            avancer();
        }
        else {
            ajouterErreur("Opérateur d'affectation ou '(' attendu");
            while (lexemeCourant() != null && !verifier("SEPARATEUR", ";") && 
                   !verifier("SEPARATEUR", "}")) {
                avancer();
            }
            if (verifier("SEPARATEUR", ";")) {
                avancer();
            }
        }
    }
    
    /**
     * ExpressionComplete → Analyse une expression complète avec opérateurs de comparaison
     * (pour déclarations, affectations, return, etc.)
     */
    private void analyserExpressionComplete() {
        analyserExpression();
        
        // Gérer les opérateurs de comparaison et logiques
        Lexeme lex = lexemeCourant();
        while (lex != null && lex.getType().equals("OPERATEUR")) {
            String op = lex.getValeur();
            if (op.equals("==") || op.equals("!=") || op.equals("<") || 
                op.equals(">") || op.equals("<=") || op.equals(">=") ||
                op.equals("&&") || op.equals("||")) {
                avancer();
                analyserExpression();
                lex = lexemeCourant();
            } else {
                break;
            }
        }
    }
    
    /**
     * Expression → Terme ExpressionSuite
     */
    private void analyserExpression() {
        analyserTerme();
        analyserExpressionSuite();
    }
    
    private void analyserExpressionSuite() {
        Lexeme lex = lexemeCourant();
        
        if (lex != null && lex.getType().equals("OPERATEUR")) {
            String op = lex.getValeur();
            if (op.equals("+") || op.equals("-") || op.equals("&") || 
                op.equals("|") || op.equals("^")) {
                avancer();
                analyserTerme();
                analyserExpressionSuite();
            }
        }
    }
    
    /**
     * Terme → Facteur TermeSuite
     */
    private void analyserTerme() {
        analyserFacteur();
        analyserTermeSuite();
    }
    
    private void analyserTermeSuite() {
        Lexeme lex = lexemeCourant();
        
        if (lex != null && lex.getType().equals("OPERATEUR")) {
            String op = lex.getValeur();
            if (op.equals("*") || op.equals("/") || op.equals("%") ||
                op.equals("<<") || op.equals(">>") || op.equals(">>>")) {
                avancer();
                analyserFacteur();
                analyserTermeSuite();
            }
        }
    }
    
    /**
     * Facteur → Valeur AccesOuAppelOpt
     * Valeur → NOMBRE | IDENTIFICATEUR | Litteral | ( Expression ) | new | ! Facteur | - Facteur | + Facteur
     */
    private void analyserFacteur() {
        Lexeme lex = lexemeCourant();
        
        if (lex == null) {
            ajouterErreur("Facteur attendu");
            return;
        }
        
        String type = lex.getType();
        String valeur = lex.getValeur();
        
        if (valeur.equals("!") || valeur.equals("-") || valeur.equals("+") || 
            valeur.equals("~") || valeur.equals("++") || valeur.equals("--")) {
            avancer();
            analyserFacteur();
            return;
        }
        
        if (type.equals("NOMBRE")) {
            avancer();
            analyserAccesOuAppel();
        }
        else if (type.equals("IDENTIFICATEUR")) {
            avancer();
            analyserAccesOuAppel();
        }
        else if (type.equals("BOOLEAN") || type.equals("NULL") || 
                 type.equals("CHAINE") || type.equals("CARACTERE")) {
            avancer();
        }
        else if (valeur.equals("(")) {
            avancer();
            analyserExpressionComplete();
            attendu("SEPARATEUR", ")");
            analyserAccesOuAppel();
        }
        else if (valeur.equals("new")) {
            avancer();
            if (estType()) {
                avancer();
            }
            if (verifier("SEPARATEUR", "[")) {
                while (verifier("SEPARATEUR", "[")) {
                    avancer();
                    if (!verifier("SEPARATEUR", "]")) {
                        analyserExpressionComplete();
                    }
                    attendu("SEPARATEUR", "]");
                }
            } else if (verifier("SEPARATEUR", "(")) {
                avancer();
                if (!verifier("SEPARATEUR", ")")) {
                    analyserArguments();
                }
                attendu("SEPARATEUR", ")");
            }
        }
        else if (type.equals("MOT_CLE") && estType()) {
            avancer();
            analyserAccesOuAppel();
        }
        else {
            ajouterErreur("Facteur attendu");
            avancer();
        }
    }
    
    /**
     * AccesOuAppel → ( Arguments? ) AccesOuAppel
     *              | . IDENTIFICATEUR AccesOuAppel
     *              | [ Expression ] AccesOuAppel
     *              | ε
     */
    private void analyserAccesOuAppel() {
        Lexeme lex = lexemeCourant();
        if (lex == null) return;
        
        String valeur = lex.getValeur();
        
        if (valeur.equals("(")) {
            avancer();
            if (!verifier("SEPARATEUR", ")")) {
                analyserArguments();
            }
            attendu("SEPARATEUR", ")");
            analyserAccesOuAppel();
        }
        else if (valeur.equals(".")) {
            avancer();
            if (verifier("IDENTIFICATEUR", null) || verifier("MOT_CLE", null)) {
                avancer();
                analyserAccesOuAppel();
            }
        }
        else if (valeur.equals("[")) {
            avancer();
            analyserExpressionComplete();
            attendu("SEPARATEUR", "]");
            analyserAccesOuAppel();
        }
    }
    
    /**
     * Arguments → Expression (, Expression)*
     */
    private void analyserArguments() {
        analyserExpressionComplete();
        
        while (verifier("SEPARATEUR", ",")) {
            avancer();
            analyserExpressionComplete();
        }
    }
    
    /**
     * Ignorer while/for/do
     */
    private void ignorerBoucle() {
        avancer();
        
        if (verifier("SEPARATEUR", "(")) {
            int niveau = 1;
            avancer();
            while (lexemeCourant() != null && niveau > 0) {
                if (verifier("SEPARATEUR", "(")) niveau++;
                else if (verifier("SEPARATEUR", ")")) niveau--;
                avancer();
            }
        }
        
        if (verifier("SEPARATEUR", "{")) {
            int niveau = 1;
            avancer();
            while (lexemeCourant() != null && niveau > 0) {
                if (verifier("SEPARATEUR", "{")) niveau++;
                else if (verifier("SEPARATEUR", "}")) niveau--;
                avancer();
            }
        } else {
            while (lexemeCourant() != null && !verifier("SEPARATEUR", ";")) {
                avancer();
            }
            if (verifier("SEPARATEUR", ";")) avancer();
        }
    }
    
    /**
     * Ignorer switch
     */
    private void ignorerSwitch() {
        avancer();
        
        if (verifier("SEPARATEUR", "(")) {
            int niveau = 1;
            avancer();
            while (lexemeCourant() != null && niveau > 0) {
                if (verifier("SEPARATEUR", "(")) niveau++;
                else if (verifier("SEPARATEUR", ")")) niveau--;
                avancer();
            }
        }
        
        if (verifier("SEPARATEUR", "{")) {
            int niveau = 1;
            avancer();
            while (lexemeCourant() != null && niveau > 0) {
                if (verifier("SEPARATEUR", "{")) niveau++;
                else if (verifier("SEPARATEUR", "}")) niveau--;
                avancer();
            }
        }
    }
    
    /**
     * Ignorer try-catch-finally
     */
    private void ignorerTryCatch() {
        avancer();
        
        if (verifier("SEPARATEUR", "{")) {
            int niveau = 1;
            avancer();
            while (lexemeCourant() != null && niveau > 0) {
                if (verifier("SEPARATEUR", "{")) niveau++;
                else if (verifier("SEPARATEUR", "}")) niveau--;
                avancer();
            }
        }
        
        while (verifier("MOT_CLE", "catch") || verifier("MOT_CLE", "finally")) {
            avancer();
            
            if (verifier("SEPARATEUR", "(")) {
                int niveau = 1;
                avancer();
                while (lexemeCourant() != null && niveau > 0) {
                    if (verifier("SEPARATEUR", "(")) niveau++;
                    else if (verifier("SEPARATEUR", ")")) niveau--;
                    avancer();
                }
            }
            
            if (verifier("SEPARATEUR", "{")) {
                int niveau = 1;
                avancer();
                while (lexemeCourant() != null && niveau > 0) {
                    if (verifier("SEPARATEUR", "{")) niveau++;
                    else if (verifier("SEPARATEUR", "}")) niveau--;
                    avancer();
                }
            }
        }
    }
    
    /**
     * Ignorer synchronized
     */
    private void ignorerSynchronized() {
        avancer();
        
        if (verifier("SEPARATEUR", "(")) {
            int niveau = 1;
            avancer();
            while (lexemeCourant() != null && niveau > 0) {
                if (verifier("SEPARATEUR", "(")) niveau++;
                else if (verifier("SEPARATEUR", ")")) niveau--;
                avancer();
            }
        }
        
        if (verifier("SEPARATEUR", "{")) {
            int niveau = 1;
            avancer();
            while (lexemeCourant() != null && niveau > 0) {
                if (verifier("SEPARATEUR", "{")) niveau++;
                else if (verifier("SEPARATEUR", "}")) niveau--;
                avancer();
            }
        }
    }
    
    // ==================== RAPPORT ====================
    
    private void afficherRapport() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║   ANALYSE SYNTAXIQUE - RAPPORT FINAL   ║");
        System.out.println("╚════════════════════════════════════════╝");
        
        if (erreurs.isEmpty()) {
            System.out.println("✓ SUCCÈS : Programme syntaxiquement correct !");
            System.out.println("  → Structures if/else validées");
            System.out.println("  → Déclarations validées");
            System.out.println("  → Affectations validées");
            System.out.println("  → Comparaisons validées");
        } else {
            System.out.println("✗ ÉCHEC : " + erreurs.size() + " erreur(s) détectée(s)\n");
            for (int i = 0; i < erreurs.size(); i++) {
                System.out.println("  [" + (i + 1) + "] " + erreurs.get(i));
            }
        }
        
        System.out.println("\n════════════════════════════════════════\n");
    }
    
    public ArrayList<String> getErreurs() {
        return erreurs;
    }
    public boolean estValide() {
        return erreurs.isEmpty();
    }
}