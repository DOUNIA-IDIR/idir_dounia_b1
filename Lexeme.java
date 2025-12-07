public class Lexeme {
    private String valeur;
    private String type;
    
    public Lexeme(String valeur, String type) {
        this.valeur = valeur;
        this.type = type;
    }
    
    public String getType() {
        return type;
    }
    
    public String getValeur() {
        return valeur;
    }
    
    @Override
    public String toString() {
        return valeur + " : " + type;
    }
}