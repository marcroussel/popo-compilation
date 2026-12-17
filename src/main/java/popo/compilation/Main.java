package popo.compilation;

import popo.compilation.codeGenerator.CodeGenerator;
import popo.compilation.semanticAnalysis.SemanticException;
import popo.compilation.symbol.Symbol;
import popo.compilation.symbol.SymbolTable;
import popo.compilation.symbol.ValidSymbol;
import popo.compilation.token.ValidTokens;


public class Main {

    public static CodeGenerator codeGenerator;

    public static void main(String[] args) {

        // Exception levée si aucun fichier n'a été renseigné
        if (args.length == 0) {
            System.err.println("Erreur : aucun fichier à compiler n'a été fourni.");
            System.err.println("Usage : java -cp target/classes popo.compilation.Main <fichier_source.c>");
            System.exit(1);
        }

        // Importation et début de lecture du fichier à compiler
        init(args[0]);

        // Déclaration de la portée globale du programme
        SymbolTable.begin();

        // Génération du code pour la machine msm, jusqu'à trouver la fin du fichier
        while (codeGenerator.semanticAnalysis.syntaxAnalysis.lexicalAnalysis.currentToken.type != ValidTokens.EOS) {
            codeGenerator.genCode();
        }

        // Vérification de fin de fichier : la fonction main doit exister
        Symbol main = SymbolTable.symbolTableStack.getLast().get("main");
        if (main == null || main.type != ValidSymbol.ValidTypes.get("FUNCTION")) {
            throw new SemanticException("No function 'main' in the program");
        }

        SymbolTable.end();

        // Fermeture de la portée globale du programme
        SymbolTable.end();

        // Initialisation du programme à start
        System.out.println(".start");

        // Préparation de la fonction main dans la pile d'appel
        System.out.println("prep main");

        // Jump vers les instructions de main
        // et consécration de la pile d'appel pour main.
        // On met 0 car main ne prend aucun argument
        System.out.println("call 0");

        // On arrête le programme
        System.out.println("halt");
    }
    
    public static void init(String filePath) {
        codeGenerator = new CodeGenerator(filePath);
        codeGenerator.semanticAnalysis.syntaxAnalysis.lexicalAnalysis.next();
    }
}
