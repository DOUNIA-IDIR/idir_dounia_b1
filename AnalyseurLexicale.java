import java.io.*;
import java.util.ArrayList;

public class AnalyseurLexicale {

    static String[] motsCles = {
        "abstract","assert","boolean","break","byte",
        "case","catch","char","class","const",
        "continue","default","do","double","else",
        "enum","extends","final","finally","float",
        "for","goto","if","implements","import",
        "instanceof","int","interface","long","native",
        "new","package","private","protected","public",
        "return","short","static","strictfp","super",
        "switch","synchronized","this","throw",
        "throws","transient","try","void","volatile",
        "while","String","Scanner","foreach","NULL"
    };

    static String[] operateurs = {
        ">>>=", ">>>", ">>=", "<<=",
        "==","!=","<=",">=","&&","||","+=","-=","*=","/=","%=",
        "++","--","<<",">>",
        "+","-","*","/","%","<",">","!","=","&","|","^","~"
    };

    static char[] separateurs = {
        ';', ',', '(', ')', '{', '}', '[', ']', ':'
    };
    
    static ArrayList<Lexeme> listeLexemes = new ArrayList<>();
    static String code;

    static int[][] matriceIdent = {
        {   1,    1,    2,     2  },
        {   1,    1,    1,     2  },
        {   2,    2,    2,     2  }
    };
    static int[] etatsFinauxIdent = {1};
    
    static int[][] matriceNombre = {
        {   2,     5,    1,    5  },
        {   2,     5,    5,    5  },
        {   2,     3,    5,    5  },
        {   4,     5,    5,    5  },
        {   4,     5,    5,    5  },
        {   5,     5,    5,     5  }
    };
    static int[] etatsFinauxNombre = {2, 4};

    static boolean estLettre(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    static boolean estChiffre(char c) {
        return (c >= '0' && c <= '9');
    }

    static boolean estEspace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }

    /**
     * Lecture d'un caractère SANS utiliser code.length()
     * Utilise try-catch pour détecter la fin du fichier
     */
    static char lireChar(int index) {
        try {
            return code.charAt(index);
        } catch (StringIndexOutOfBoundsException e) {
            return '\0';  // Fin de fichier détectée
        }
    }

    static int classeIdent(char c) {
        if (estLettre(c)) return 0;
        if (c == '_') return 1;
        if (estChiffre(c)) return 2;
        return 3;
    }

    static int classeNombre(char c) {
        if (estChiffre(c)) return 0;
        if (c == '.') return 1;
        if (c == '-') return 2;
        return 3;
    }

    static boolean estIdent(String mot) {
        if (mot.length() == 0) return false;
        
        int etat = 0;
        
        for (int i = 0; i < mot.length(); i++) {
            char c = mot.charAt(i);
            int classe = classeIdent(c);
            etat = matriceIdent[etat][classe];
            
            if (etat == 2) return false;
        }
        
        for (int ef : etatsFinauxIdent) {
            if (etat == ef) return true;
        }
        return false;
    }

    static boolean estNombre(String mot) {
        if (mot.length() == 0) return false;
        
        int etat = 0;
        
        for (int i = 0; i < mot.length(); i++) {
            char c = mot.charAt(i);
            int classe = classeNombre(c);
            etat = matriceNombre[etat][classe];
            
            if (etat == 5) return false;
        }
        
        for (int ef : etatsFinauxNombre) {
            if (etat == ef) return true;
        }
        return false;
    }

    static boolean estChaine(String mot) {
        if (mot.length() < 2) return false;
        if (mot.charAt(0) != '"' || mot.charAt(mot.length() - 1) != '"') return false;
        return true;
    }

    static boolean estCaractere(String mot) {
        if (mot.length() == 3 && mot.charAt(0) == '\'' && mot.charAt(2) == '\'') return true;
        if (mot.length() == 4 && mot.charAt(0) == '\'' && mot.charAt(1) == '\\' && mot.charAt(3) == '\'') return true;
        return false;
    }

    static boolean estMotCle(String mot) {
        for (String s : motsCles) if (s.equals(mot)) return true;
        return false;
    }

    static boolean estOperateur(String mot) {
        for (String s : operateurs) if (s.equals(mot)) return true;
        return false;
    }

    static boolean estSeparateur(char c) {
        for (char s : separateurs) if (s == c) return true;
        return false;
    }

    static boolean contexteNombreNegatif() {
        if (listeLexemes.size() == 0) return true;
        
        Lexeme dernier = listeLexemes.get(listeLexemes.size() - 1);
        String dernierType = dernier.getType();
        String dernierValeur = dernier.getValeur();
        
        if (dernierType.equals("OPERATEUR")) return true;
        
        if (dernierType.equals("SEPARATEUR")) {
            if (dernierValeur.equals("(") || dernierValeur.equals("[") || 
                dernierValeur.equals("{") || dernierValeur.equals(",")) {
                return true;
            }
        }
        
        if (estMotCle(dernierValeur)) return true;
        
        return false;
    }

    static void traiterMot(String mot) {
        if (mot == null || mot.length() == 0) return;

        // Vérifier true/false/null AVANT estMotCle
        if (mot.equals("true") || mot.equals("false")) {
            listeLexemes.add(new Lexeme(mot, "BOOLEAN"));
        } else if (mot.equals("null")) {
            listeLexemes.add(new Lexeme(mot, "NULL"));
        } else if (estMotCle(mot)) {
           listeLexemes.add(new Lexeme(mot, "MOT_CLE"));
        } else if (estNombre(mot)) {
            listeLexemes.add(new Lexeme(mot, "NOMBRE"));
        } else if (estIdent(mot)) {
            listeLexemes.add(new Lexeme(mot, "IDENTIFICATEUR"));
        } else if (estChaine(mot)) {
            listeLexemes.add(new Lexeme(mot, "CHAINE"));
        } else if (estCaractere(mot)) {
            listeLexemes.add(new Lexeme(mot, "CARACTERE"));
        } else {
            listeLexemes.add(new Lexeme(mot, "ERREUR"));
        }
    }

    public static String lireFichier(String filePath) throws IOException {
        FileReader fileReader = new FileReader(filePath);
        StringBuilder contenu = new StringBuilder();
        int caractere;
        
        while ((caractere = fileReader.read()) != -1) {
            contenu.append((char) caractere);
        }
        
        fileReader.close();
        return contenu.toString();
    }

    public static void analyserCode() {
        int i = 0;
        String mot = "";

        // Boucle infinie, sortie quand lireChar retourne '\0'
        while (true) {
            char c = lireChar(i);
            
            // Fin de fichier détectée (lireChar a lancé une exception)
            if (c == '\0') {
                traiterMot(mot);
                break;
            }
            
            // Espaces : traiter le mot accumulé
            if (estEspace(c)) {
                traiterMot(mot);
                mot = "";
                i++;
                continue;
            }

            // Commentaire //
            if (c == '/' && lireChar(i + 1) == '/') {
                traiterMot(mot);
                mot = "";
                i += 2;
                char cc = lireChar(i);
                while (cc != '\0' && cc != '\n') {
                    i++;
                    cc = lireChar(i);
                }
                continue;
            }

            // Commentaire /* */
            if (c == '/' && lireChar(i + 1) == '*') {
                traiterMot(mot);
                mot = "";
                i += 2;
                while (lireChar(i) != '\0') {
                    if (lireChar(i) == '*' && lireChar(i + 1) == '/') {
                        i += 2;
                        break;
                    }
                    i++;
                }
                continue;
            }

            // Chaîne "..."
            if (c == '"') {
                traiterMot(mot);
                mot = "";
                String chaine = "\"";
                i++;
                char cc = lireChar(i);
                while (cc != '\0') {
                    chaine = chaine + cc;
                    if (cc == '"') { 
                        i++; 
                        break; 
                    }
                    if (cc == '\\') {
                        i++;
                        char escape = lireChar(i);
                        if (escape != '\0') {
                            chaine = chaine + escape;
                        }
                    }
                    i++;
                    cc = lireChar(i);
                }
                traiterMot(chaine);
                continue;
            }

            // Caractère '...'
            if (c == '\'') {
                traiterMot(mot);
                mot = "";
                String caractere = "'";
                i++;
                char cc = lireChar(i);
                if (cc != '\0') {
                    caractere = caractere + cc;
                    if (cc == '\\') {
                        i++;
                        char escape = lireChar(i);
                        if (escape != '\0') {
                            caractere = caractere + escape;
                        }
                    }
                    i++;
                    if (lireChar(i) == '\'') {
                        caractere = caractere + '\'';
                        i++;
                    }
                }
                traiterMot(caractere);
                continue;
            }

            // Nombre négatif
            if (c == '-' && estChiffre(lireChar(i + 1)) && contexteNombreNegatif()) {
                traiterMot(mot);
                mot = "";
                String nombre = "-";
                i++;
                char cc = lireChar(i);
                while (estChiffre(cc)) {
                    nombre = nombre + cc;
                    i++;
                    cc = lireChar(i);
                }
                if (cc == '.') {
                    nombre = nombre + '.';
                    i++;
                    cc = lireChar(i);
                    while (estChiffre(cc)) {
                        nombre = nombre + cc;
                        i++;
                        cc = lireChar(i);
                    }
                }
                traiterMot(nombre);
                continue;
            }

            // Opérateurs 4 caractères
            String op4 = "" + c + lireChar(i + 1) + lireChar(i + 2) + lireChar(i + 3);
            if (estOperateur(op4)) {
                traiterMot(mot);
                mot = "";
                listeLexemes.add(new Lexeme(op4, "OPERATEUR"));
                i += 4;
                continue;
            }

            // Opérateurs 3 caractères
            String op3 = "" + c + lireChar(i + 1) + lireChar(i + 2);
            if (estOperateur(op3)) {
                traiterMot(mot);
                mot = "";
                listeLexemes.add(new Lexeme(op3, "OPERATEUR"));
                i += 3;
                continue;
            }

            // Opérateurs 2 caractères
            String op2 = "" + c + lireChar(i + 1);
            if (estOperateur(op2)) {
                traiterMot(mot);
                mot = "";
                listeLexemes.add(new Lexeme(op2, "OPERATEUR"));
                i += 2;
                continue;
            }

            // Opérateurs 1 caractère
            String op1 = "" + c;
            if (estOperateur(op1)) {
                traiterMot(mot);
                mot = "";
                listeLexemes.add(new Lexeme(op1, "OPERATEUR"));
                i++;
                continue;
            }

            // Séparateurs
            if (estSeparateur(c)) {
                traiterMot(mot);
                mot = "";
                listeLexemes.add(new Lexeme("" + c, "SEPARATEUR"));
                i++;
                continue;
            }

            // Point (nombre décimal OU séparateur)
            if (c == '.') {
                if (mot.length() > 0 && estChiffre(mot.charAt(0))) {
                    // Partie d'un nombre décimal
                    mot += c;
                } else {
                    // Séparateur
                    traiterMot(mot);
                    mot = "";
                    listeLexemes.add(new Lexeme(".", "SEPARATEUR"));
                }
                i++;
                continue;
            }

            // Sinon : accumuler dans mot (identificateur ou nombre)
            mot += c;
            i++;
        }
        
        // Traiter le dernier mot
        traiterMot(mot);
    }

    public static ArrayList<Lexeme> analyserFichier(String filePath) {
        listeLexemes.clear();
        
        try {
            code = lireFichier(filePath);
            System.out.println("✓ Fichier lu avec succès");
        } catch (IOException e) {
            System.out.println("Erreur : fichier introuvable !");
            return new ArrayList<>();
        }

        analyserCode();
        return listeLexemes;
    }
    
    public static ArrayList<Lexeme> getLexemes() {
        return listeLexemes;
    }
}