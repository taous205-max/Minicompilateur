package MiniCompilateur;



import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class MiniCompilateur {

    
    // TOKEN
 
    static class Token {
        String type;
        String valeur;

        Token(String t, String v) {
            type = t;
            valeur = v;
        }

        void afficher() {
            System.out.println(type + " : " + valeur);
        }
    }

   

    
    static String[] motsCles = {
            "break","case","catch","class","const","continue",
            "debugger","default","delete","do","else","export",
            "extends","finally","for","function","if","import",
            "in","instanceof","new","return","super","switch",
            "this","throw","try","typeof","var","void","while",
            "with","yield","await","let","enum","implements",
            "interface","package","private","protected","public",
            "static","true","false","null","undefined","NaN",
            "Infinity","taous","otmani"
    };

    static boolean estMotCle(String mot) {
        for (int i = 0; i < motsCles.length; i++) {
            if (motsCles[i].equals(mot)) return true;
        }
        return false;
    }

    public static Token[] analyser(String code) {
        Token[] tokens = new Token[2000];
        int nb = 0;
        int pos = 0;
        int etat = 0;
        String mot = "";

        while (pos < code.length()) {
            char c = code.charAt(pos);

            // --- symboles séparés
            String symb = ";(){}[]:,";
            boolean estSymbole = false;
            for (int k = 0; k < symb.length(); k++) {
                if (c == symb.charAt(k)) { estSymbole = true; break; }
            }

            if (estSymbole) {
                if (mot.length() > 0) {
                    if (etat == 1)
                        tokens[nb++] = new Token(estMotCle(mot) ? "MOTCLE" : "IDENT", mot);
                    else if (etat == 2)
                        tokens[nb++] = new Token("NOMBRE", mot);
                    else if (etat == 3)
                        tokens[nb++] = new Token("CHAINE", mot);
                    else if (etat == 4)
                        tokens[nb++] = new Token("OPER", mot);
                    mot = "";
                    etat = 0;
                }
                tokens[nb++] = new Token("SYMBOLE", "" + c);
                pos++;
                continue;
            }

            // --- espaces et tabulations
            if (c == ' ' || c == '\t' || c == '\n') {
                if (mot.length() > 0) {
                    if (etat == 1)
                        tokens[nb++] = new Token(estMotCle(mot) ? "MOTCLE" : "IDENT", mot);
                    else if (etat == 2)
                        tokens[nb++] = new Token("NOMBRE", mot);
                    else if (etat == 3)
                        tokens[nb++] = new Token("CHAINE", mot);
                    else if (etat == 4)
                        tokens[nb++] = new Token("OPER", mot);
                    mot = "";
                    etat = 0;
                }
                pos++;
                continue;
            }

            // --- état initial
            if (etat == 0) {
                if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) etat = 1;
                else if (c >= '0' && c <= '9') etat = 2;
                else if (c == '"' || c == '\'') etat = 3;
                else {
                    String ops = "+-*/=%!<>";
                    boolean estOper = false;
                    for (int k = 0; k < ops.length(); k++) {
                        if (c == ops.charAt(k)) { estOper = true; break; }
                    }
                    if (estOper) etat = 4;
                    else {
                        System.out.println("Erreur lexicale : caractère interdit -> " + c);
                        pos++;
                        continue;
                    }
                }
            }

            mot += c;
            pos++;
        }

        // --- token restant
        if (mot.length() > 0) {
            if (etat == 1)
                tokens[nb++] = new Token(estMotCle(mot) ? "MOTCLE" : "IDENT", mot);
            else if (etat == 2)
                tokens[nb++] = new Token("NOMBRE", mot);
            else if (etat == 3)
                tokens[nb++] = new Token("CHAINE", mot);
            else if (etat == 4)
                tokens[nb++] = new Token("OPER", mot);
        }

        // --- tableau  tokens  + token spécial fin
        Token[] result = new Token[nb + 1];
        for (int k = 0; k < nb; k++) result[k] = tokens[k];
        result[nb] = new Token("#", "#");
        return result;
    }

   
    // ANALYSEUR SYNTAXIQUE
    
    public static class AnalyseurSyntaxiqueJS {
        Token[] tokens;
        Token tk;
        int i = 0;
        boolean r;

        AnalyseurSyntaxiqueJS(Token[] t) {
            tokens = t;
            tk = tokens[0];
            r = true;
        }

        public void Programme() {
            while (r && !tk.valeur.equals("#")) {
                Instruction();
            }
            if (r)
                System.out.println("\nCode JavaScript syntaxiquement correct");
        }

        void Instruction() {
            if (estMotcle("let") || estMotcle("const") || estMotcle("var"))
                Declaration();
            else if (tk.type.equals("IDENT"))
                Affectation();
            else if (estMotcle("if"))
                InstructionIf();
            else if (estMotcle("switch"))
                Switch();
            else if (estMotcle("break"))
                InstructionBreak();
            else if (estMotcle("return"))
                InstructionReturn();
            else if (valeur("}")) {
                return;
            } else {
                erreur("instruction non reconnue");
            }
        }

        void Declaration() {
            i++; tk = tokens[i];

            if (!tk.type.equals("IDENT")) {
                erreur("identifiant attendu");
                return;
            }
            i++; tk = tokens[i];

            if (valeur("=")) {
                i++; tk = tokens[i];
                Expression();
            }

            if (!valeur(";")) {
                erreur("';' attendu après déclaration");
                return;
            }
            i++; tk = tokens[i];
        }

        void Affectation() {
            i++; tk = tokens[i];

            if (valeur("=")) {
                i++; tk = tokens[i];
                Expression();

                if (!valeur(";")) {
                    erreur("';' attendu");
                    return;
                }
                i++; tk = tokens[i];
            } else {
                erreur("'=' attendu pour affectation");
            }
        }

        void InstructionIf() {
            i++; tk = tokens[i];

            if (!valeur("(")) {
                erreur("'(' attendu après if");
                return;
            }
            i++; tk = tokens[i];

            Condition();

            if (!valeur(")")) {
                erreur("')' attendu");
                return;
            }
            i++; tk = tokens[i];

            Bloc();

            while (estMotcle("else")) {
                i++; tk = tokens[i];

                if (estMotcle("if")) {
                    i++; tk = tokens[i];

                    if (!valeur("(")) {
                        erreur("'(' attendu après else if");
                        return;
                    }
                    i++; tk = tokens[i];

                    Condition();

                    if (!valeur(")")) {
                        erreur("')' attendu");
                        return;
                    }
                    i++; tk = tokens[i];

                    Bloc();
                } else {
                    Bloc();
                    break;
                }
            }
        }

        void Switch() {
            i++; tk = tokens[i]; // avancer après 'switch'

            if (!valeur("(")) {
                erreur("'(' attendu");
                return;
            }
            i++; tk = tokens[i];

            Expression();

            if (!valeur(")")) {
                erreur("')' attendu");
                return;
            }
            i++; tk = tokens[i];

            if (!valeur("{")) {
                erreur("'{' attendu");
                return;
            }
            i++; tk = tokens[i];

            while (estMotcle("case")) {
                Case();
            }

            if (estMotcle("default")) {
                DefaultCase();
            }

            if (!valeur("}")) {
                erreur("'}' attendu");
                return;
            }
            i++; tk = tokens[i];
        }

        void Case() {
            i++; tk = tokens[i];

            if (valeur("(")) {
                i++; tk = tokens[i];
                Condition();
                if (!valeur(")")) {
                    erreur("')' attendu après case");
                    return;
                }
                i++; tk = tokens[i];
            } else {
                Condition();
            }

            if (!valeur(":")) {
                erreur("':' attendu après case");
                return;
            }
            i++; tk = tokens[i];

            while (!estMotcle("case") && !estMotcle("default") && !valeur("}")) {
                if (estMotcle("break")) {
                    InstructionBreak();
                    break;
                } else {
                    Instruction();
                }
            }
        }

        void DefaultCase() {
            i++; tk = tokens[i];

            if (!valeur(":")) {
                erreur("':' attendu après default");
                return;
            }
            i++; tk = tokens[i];

            while (!valeur("}")) {
                if (estMotcle("break")) {
                    InstructionBreak();
                    break;
                } else {
                    Instruction();
                }
            }
        }

        void Bloc() {
            if (valeur("{")) {
                i++; tk = tokens[i];

                while (!valeur("}")) {
                    Instruction();
                }

                if (!valeur("}")) {
                    erreur("'}' attendu");
                    return;
                }
                i++; tk = tokens[i];
            } else {
                Instruction();
            }
        }

        void Condition() {
            Expression();

            if (tk.type.equals("OPER") &&
                (tk.valeur.equals("==") || tk.valeur.equals("!=") ||
                 tk.valeur.equals(">=") || tk.valeur.equals("<=") ||
                 tk.valeur.equals(">") || tk.valeur.equals("<"))) {
                i++; tk = tokens[i];
                Expression();
            }

            while (tk.type.equals("OPER") &&
                   (tk.valeur.equals("&&") || tk.valeur.equals("||"))) {
                i++; tk = tokens[i];
                Expression();

                if (tk.type.equals("OPER") &&
                    (tk.valeur.equals("==") || tk.valeur.equals("!=") ||
                     tk.valeur.equals(">=") || tk.valeur.equals("<=") ||
                     tk.valeur.equals(">") || tk.valeur.equals("<"))) {
                    i++; tk = tokens[i];
                    Expression();
                }
            }
        }

        void Expression() {
            Valeur();

            while (tk.type.equals("OPER") &&
                   (tk.valeur.equals("+") || tk.valeur.equals("-") ||
                    tk.valeur.equals("*") || tk.valeur.equals("/") ||
                    tk.valeur.equals("%"))) {
                i++; tk = tokens[i];
                Valeur();
            }
        }

        void Valeur() {
            if (tk.type.equals("IDENT") || tk.type.equals("NOMBRE") ||
                tk.type.equals("CHAINE") || estMotcle("true") || estMotcle("false")) {
                i++; tk = tokens[i];
            } else {
                erreur("valeur attendue");
            }
        }

        void InstructionBreak() {
            i++; tk = tokens[i];

            if (!valeur(";")) {
                erreur("';' attendu après break");
                return;
            }
            i++; tk = tokens[i];
        }

        void InstructionReturn() {
            i++; tk = tokens[i];

            if (!valeur(";")) {
                Expression();
                if (!valeur(";")) {
                    erreur("';' attendu après return");
                    return;
                }
            }
            i++; tk = tokens[i];
        }

        boolean valeur(String v) {
            return tk.valeur.equals(v);
        }

        boolean estMotcle(String m) {
            return tk.type.equals("MOTCLE") && tk.valeur.equals(m);
        }

        void erreur(String msg) {
            if (r)
                System.out.println(" Erreur syntaxique : " + msg + " (token actuel : " + tk.valeur + ")");
            r = false;
        }
    }

    // MAIN
   
    public static void main(String[] args) {
        StringBuilder sb = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader("programme2.js"))) {
            String l;
            while ((l = br.readLine()) != null)
                sb.append(l).append("\n");
        } catch (IOException e) {
            System.out.println("Erreur fichier : " + e.getMessage());
            return;
        }

        String code = sb.toString();

        System.out.println("L'analyse lexicale ");
        Token[] tokens = analyser(code);
        for (Token t : tokens) {
            if (t == null) break;
            t.afficher();
        }

        System.out.println("\n L'analyse syntaxique ");
        new AnalyseurSyntaxiqueJS(tokens).Programme();
    }
}
