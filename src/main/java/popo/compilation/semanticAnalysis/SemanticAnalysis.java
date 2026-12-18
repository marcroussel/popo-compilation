package popo.compilation.semanticAnalysis;

import popo.compilation.node.Node;
import popo.compilation.node.ValidNode;
import popo.compilation.symbol.Symbol;
import popo.compilation.symbol.SymbolTable;
import popo.compilation.symbol.ValidSymbol;
import popo.compilation.syntaxAnalysis.SyntaxAnalysis;

public class SemanticAnalysis {

    public static int nbVar;
    public static int loopDepth;

    public SyntaxAnalysis syntaxAnalysis;

    public SemanticAnalysis(String sourceFileName) {
        this.syntaxAnalysis = new SyntaxAnalysis(sourceFileName);
    }

    /**
     * Réalise l'analyse sémantique de l'arbre, nœud par nœud
     * @param N la racine de l'arbre à analyser
     */
    public void semnode(Node N) {

        switch(N.type) {
            case 12: // ASSIGN
                if (N.children.getFirst().type != ValidNode.ValidTypes.get("REFERENCE")) {
                    throw new SemanticException("Cannot assign value to non-reference variable, at line: " + N.lineNumber);
                }

                // Pour chaque enfant on fait semnode()
                for (Node c : N.children) {
                    semnode(c);
                }
                break;

            case 18: // BLOCK

                // On commence une nouvelle portée de variables
                SymbolTable.begin();

                // On parcourt semnode sur ses enfants
                for (Node c : N.children) {
                    semnode(c);
                }

                // On termine cette portée
                SymbolTable.end();
                break;

            case 19: // DECLARATION
                // On récupère le symbole créé lors de la déclaration de la variable
                Symbol symbolToDeclare = SymbolTable.declare(N.Ident);

                // Puisqu'on crée cette variable, on va lui allouer une case dans la Pile
                // Donc on lui crée un index
                symbolToDeclare.index = nbVar;
                nbVar++; // On incrémente le numéro de la variable
                symbolToDeclare.type = ValidSymbol.ValidTypes.get("VARIABLE");
                break;

            case 20: // REFERENCE
                // On cherche le symbole correspondant à cet identificateur
                Symbol symbolToFind = SymbolTable.find(N.Ident);

                // Si le type de symbole n'est pas une variable, on lève une erreur
                if (symbolToFind.type != ValidSymbol.ValidTypes.get("VARIABLE")) {
                    throw new SemanticException("Cannot assign value to non-reference variable, at line: " + N.lineNumber);
                }

                N.index = symbolToFind.index; // On transfère l'index de ce symbole sur la Pile, dans ce nœud
                break;
            
            case 24: // LOOP
                loopDepth++;
                for (Node c : N.children) {
                    semnode(c);
                }
                loopDepth--;
                break;

            case 25: // BREAK
                if (loopDepth == 0) {
                    throw new SemanticException("'break' outside of a loop, at line: " + N.lineNumber);
                }
                break;
            
            case 26: // FUNC

                // Déclaration de l'identificateur de la fonction
                Symbol funcToDeclare = SymbolTable.declare(N.Ident);
                funcToDeclare.type = ValidSymbol.ValidTypes.get("FUNCTION");
                
                if (N.Ident.equals("main") && N.nbParams != 0){
                            throw new SemanticException("Function 'main' must be declared 'int main()' without parameters, at line: " + N.lineNumber);
                    }

                // Réinitialisation du nombre des variables
                // On déclare une stack à part entière pour les fonctions
                // Mais cela signifie qu'on ne peut pas accéder aux variables globales
                nbVar = 0;
                loopDepth = 0;

                // On appelle semnode sur son premier enfant
                semnode(N.children.getFirst());

                // Définition du nombre de variables de la fonction (nb Variables - nb Paramètres)
                // Le seul enfant de N est un "block" contenant
                // toutes les déclarations de paramètres + 1 nœud instruction
                N.nbVar = nbVar - (N.children.getFirst().nbChildren - 1);
                break;

            case 27: // CALL

                // Vérification que l'identificateur n'est pas une référence à une variable
                if (N.children.getFirst().type != ValidNode.ValidTypes.get("REFERENCE")) {
                    throw new SemanticException("Cannot call reference variable as a function, at line: " + N.lineNumber);
                }

                // Vérification que cet identificateur du premier enfant (étant une REFERENCE) existe bien
                // Sinon, une exception sera levée par find()
                Symbol f = SymbolTable.find(N.children.getFirst().Ident);

                // Vérification que le symbole soit bien assimilé à une fonction
                if (f.type != ValidSymbol.ValidTypes.get("FUNCTION")) {
                    throw new SemanticException("'" + N.Ident + "' is not a function, at line: " + N.lineNumber);
                }

                // Verrification du nombre correct d'arguments
                if (N.nbChildren - 1 != N.nbParams) {
                    throw new SemanticException(String.format("Function " + N.Ident + " expects " + N.nbParams +  " argument(s), but " + (N.nbChildren - 1) + " given, at line: " + N.lineNumber));
                }

                // Parcours de semnode sur les enfants (les paramètres) de call
                // Sauf le premier, qui est l'identificateur de la fonction
                for (int i = 1; i < N.nbChildren; i++) {
                    semnode(N.children.get(i));
                }

                break;

            default:
                // On parcourt semnode sur tous ses enfants
                for (Node c : N.children) {
                    semnode(c);
                }
                break;
        }
    }

    public Node AnaSem() {

        // Génération de l'arbre d'analyse syntaxique
        Node N = this.syntaxAnalysis.AnaSyntax();

        // Exécution de l'analyse sémantique
        semnode(N);

        // Renvoi de l'arbre
        return N;
    }
}
