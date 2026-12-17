package popo.compilation.codeGenerator;

import java.util.HashMap;

import popo.compilation.node.Node;
import popo.compilation.node.ValidNode;
import popo.compilation.semanticAnalysis.SemanticAnalysis;

public class CodeGenerator {

    // Compteurs des labels
    public int nbLabelCond;
    public int nbLabelLoop;
    public int nbBreak;

    public SemanticAnalysis semanticAnalysis;
    
    // pour eviter les labels de fonctions qui seraient reconnaissable par la machine
    // cela empêche l'exécution de code non voulu, comme ( exemple : start)
    public static final String FUNC_PREFIX = "f_";

    public static final HashMap<Integer, SimpleInstruction> InstructionSimples = new HashMap<>(); 
    static {
        InstructionSimples.put(0, new SimpleInstruction(0, "", "push"));
        InstructionSimples.put(1, new SimpleInstruction(1, "", "add"));
        InstructionSimples.put(2, new SimpleInstruction(2, "", "sub"));
        InstructionSimples.put(3, new SimpleInstruction(3, "", "mul"));
        InstructionSimples.put(4, new SimpleInstruction(4, "", "div"));
        InstructionSimples.put(5, new SimpleInstruction(5, "", "mod"));
        InstructionSimples.put(6, new SimpleInstruction(6, "", "cmplt"));
        InstructionSimples.put(7, new SimpleInstruction(7, "", "cmpgt"));
        InstructionSimples.put(8, new SimpleInstruction(8, "", "cmple"));
        InstructionSimples.put(9, new SimpleInstruction(9, "", "cmpge"));
        InstructionSimples.put(10, new SimpleInstruction(10, "", "cmpeq"));
        InstructionSimples.put(11, new SimpleInstruction(11, "", "cmpne"));
        //InstructionSimples.put(12, new SimpleInstruction(12, "", ""));
        InstructionSimples.put(13, new SimpleInstruction(13, "", "and"));
        InstructionSimples.put(14, new SimpleInstruction(14, "", "or"));
        InstructionSimples.put(15, new SimpleInstruction(15, "", "not"));
        InstructionSimples.put(16, new SimpleInstruction(16, "", "dbg"));
        InstructionSimples.put(17, new SimpleInstruction(17, "", "drop 1"));
        InstructionSimples.put(30, new SimpleInstruction(30, "push 0", "sub"));
    }

    public CodeGenerator(String sourceFileName) {
        this.semanticAnalysis = new SemanticAnalysis(sourceFileName);
        this.nbLabelCond = 0; // Initialisation du nombre de labels pour les conditionnelles
        this.nbLabelLoop = 0; // Initialisation du nombre de labels pour les boucles
        this.nbBreak = 0; // Initialisation du nombre de breaks
    }

    /* 
        Génération de code à partir de l'arbre d'analyse sémantique 
    */
    public void genCode() {
        Node A = this.semanticAnalysis.AnaSem(); // Génération de l'arbre d'analyse sémantique

        // Génération de code par nœud
        genNode(A);
    }

    /**
     * Génération de code pour un nœud spécifique de l'arbre d'analyse sémantique 
     * @param N Le nœud pour lequel générer le code
     * @throws CodeGenException Si le type de nœud n'est pas géré
     */
    public void genNode(Node N) {

        // Pour les nœuds d'instructions simples
        if(InstructionSimples.containsKey(N.type)) {
            String prefixe = InstructionSimples.get(N.type).prefixe;
            if (prefixe != null && !prefixe.isEmpty()) {
                System.out.println(prefixe);
            }
            for (int i = 0; i < N.nbChildren; i++) {
                genNode(N.children.get(i));
            }
            System.out.println(InstructionSimples.get(N.type).suffixe + (N.value != null ? " " + N.value : ""));
        }

        // Pour les nœuds particuliers ou nécessitant plusieurs instructions
        else{
            switch (N.type) {
                case 12: // ASSIGN
                    genNode(N.children.get(1)); // La valeur à assigner (membre droit ; constante ou référence)
                    System.out.println("dup"); // On duplique la valeur à assigner pour la garder sur la pile
                    System.out.println("set " + N.children.get(0).index); // On assigne la valeur à la variable
                    break;

                case 18: // BLOCK
                    for (int i = 0; i < N.nbChildren; i++) {
                        genNode(N.children.get(i));
                    }
                    break;

                case 19: // DECLARATION
                //     for (int i = 0; i < N.nbChildren; i++) {
                //         genNode(N.children.get(i));
                //     }
                     break;

                case 20: // REFERENCE
                    System.out.println("get " + N.index);
                    break;

                case 21: // SEQUENCE
                    for (int i = 0; i < N.nbChildren; i++) {
                        genNode(N.children.get(i));
                    }
                    break;

                case 23: // COND
                    int label = nbLabelCond++;

                    // Placement dans la pile du code de
                    // l'expression de condition
                    genNode(N.children.get(0));

                    // Saut vers label_loop si expression de condition fausse
                    System.out.println("jumpf ifend" + label);

                    // Placement dans la pile du code
                    // de ou des instructions i1 si condition vraie
                    genNode(N.children.get(1));

                    // S'il existe d'autres instructions si la
                    // condition initiale n'est pas respectée
                    if (N.nbChildren > 2) {

                        System.out.println("jump skipelse" + label); // Saut inconditionnel de l'i2 si i1 a été exe
                        System.out.println(".ifend" + label);

                        // Placement dans la pile du code
                        // de ou des instructions i2 si condition fausse
                        genNode(N.children.get(2));
                        System.out.println(".skipelse" + label);
                    }
                    else {
                        System.out.println(".ifend" + label);
                    }

                    break;

                case 24: // LOOP
                    int label_loop = nbLabelLoop++ ;
                    int save = nbBreak;
                    nbBreak = label_loop;

                    System.out.println(".loop" + label_loop);

                    for (int i = 0; i < N.nbChildren; i++) {
                        Node E = N.children.get(i);
                        genNode(E);
                    }

                    System.out.println("jump loop" + label_loop);
                    System.out.println(".loopend" + label_loop);

                    // Restauration de la sauvegarde
                    nbBreak = save;
                    break;

                case 25: // BREAK
                    System.out.println("jump loopend" + nbBreak);
                    break;

                case 26: // FUNC

                    // Placement du tag de la fonction modifier avec le préfixe dans la pile d'appel
                    System.out.println("." + FUNC_PREFIX + N.Ident);

                    // Réservation du nombre de variables
                    System.out.println("resn " + N.nbVar);

                    for  (int i = 0; i < N.nbChildren; i++) {
                        Node.debugNode(N.children.get(i));
                    }

                    // Génération du code des enfants de la fonction
                    genNode(N.children.getFirst());

                    System.out.println("push 0");

                    System.out.println("ret");

                    break;

                case 27: // CALL

                    // Préparation à l'appel à la fonction : se sert du label modifié par le préfixe
                    System.out.println("prep " + FUNC_PREFIX + N.children.getFirst().Ident);

                    // Rajout des expressions correspondant aux paramètres
                    // (on commence à partir du deuxième élément
                    for (int i = 1; i < N.nbChildren; i++) {
                        genNode(N.children.get(i));
                    }

                    // Appel de la fonction avec le bon nombre de paramètres
                    System.out.println("call " + (N.nbChildren - 1));

                    break;

                case 28: // RETURN

                    // Génération du code de l'expression (valeur de retour)
                    genNode(N.children.getFirst());

                    System.out.println("ret");
                    break;


                default : throw new CodeGenException("Unhandled node type: " + N.type);
            }
        }
    }
}