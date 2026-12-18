package popo.compilation.syntaxAnalysis;

import popo.compilation.lexicalAnalysis.LexicalAnalysis;
import popo.compilation.lexicalAnalysis.LexicalException;
import popo.compilation.node.Node;
import popo.compilation.node.NodeInfo;
import popo.compilation.node.ValidNode;
import popo.compilation.token.ValidTokens;

public class SyntaxAnalysis {

    public LexicalAnalysis lexicalAnalysis;

    public SyntaxAnalysis(String sourceFileName) {
        this.lexicalAnalysis = new LexicalAnalysis(sourceFileName);
    }

    public Node AnaSyntax() {
        // Génération de l'arbre d'analyse lexicale
        return this.F();
    }

    /**
     * Analyse syntaxique pour un noeud de fonction 
     * @throws SyntaxException quand le format de la déclaration n'est pas le bon.
    */
    public Node F() {
        this.lexicalAnalysis.accept(ValidTokens.INT);
        this.lexicalAnalysis.accept(ValidTokens.IDENT);
        Node N = new Node(ValidNode.ValidTypes.get("FUNC"), this.lexicalAnalysis.lastToken.ident);
        Node B = new Node(ValidNode.ValidTypes.get("BLOCK"));
        N.addNode(B);
        this.lexicalAnalysis.accept(ValidTokens.LPAREN);

        // Ajout des paramètres sous forme de Déclaration dans le Block
        if (!this.lexicalAnalysis.check(ValidTokens.RPAREN)){
            while (true){    // peut-être remplacre "true" par "!this.lexicalAnalysis.check(ValidTokens.RPAREN)"
                this.lexicalAnalysis.accept(ValidTokens.INT);
                this.lexicalAnalysis.accept(ValidTokens.IDENT);
                
                Node D = new Node(ValidNode.ValidTypes.get("DECLARATION"), this.lexicalAnalysis.lastToken.ident);
                B.addNode(D);
                
                if (!this.lexicalAnalysis.check(ValidTokens.COMMA)) {
                    if (this.lexicalAnalysis.check(ValidTokens.RPAREN)){
                        break;
                    }
                    throw new SyntaxException("Expected ',' or ')' in function parameter list. Line :" + this.lexicalAnalysis.currentToken.line);
                }
            } 
        }

        // Ajout des instructions de la fonction dans le Block
        Node i = I();
        B.addNode(i);
        return N;
    }

    /* 
        Analyse syntaxique pour un noeud d'instruction 
    */
    public Node I() {
        // Instruction vide : ";" seul
        if (this.lexicalAnalysis.check(ValidTokens.SEMI)) {
            return new Node(ValidNode.ValidTypes.get("SEQUENCE"));   // séquence sans enfant : aucun code généré
        }

        // Détection de debug
        if (this.lexicalAnalysis.check(ValidTokens.DEBUG)) {
            Node e = E();
            this.lexicalAnalysis.accept(ValidTokens.SEMI); // Manger le token ";"
            return new Node(ValidNode.ValidTypes.get("DEBUG"), e);
        }

        // Détection de bloc
        if (this.lexicalAnalysis.check(ValidTokens.LBRACE)) {
            Node N = new Node(ValidNode.ValidTypes.get("BLOCK"));
            while (!this.lexicalAnalysis.check(ValidTokens.RBRACE)) {
                N.addNode(I());
            }
            return N;
        }

        // Détection de condition (if)
        if (this.lexicalAnalysis.check(ValidTokens.IF)) {

            // On attend une structure du style ( E )
            this.lexicalAnalysis.accept(ValidTokens.LPAREN);
            Node e = E();
            this.lexicalAnalysis.accept(ValidTokens.RPAREN);

            // Puis, on analyse les instructions
            Node i1 = I();

            // On commence à construire notre noeud
            // (avec un nouveau type 'conditionnelle')
            Node N = new Node(ValidNode.ValidTypes.get("COND"), e, i1);

            // Si on trouve un else
            if (this.lexicalAnalysis.check(ValidTokens.ELSE)) {
                Node i2 = I();
                N.addNode(i2);
            }

            return N;
        }

        // Détection de boucle (for)
        if (this.lexicalAnalysis.check(ValidTokens.FOR)) {
            this.lexicalAnalysis.accept(ValidTokens.LPAREN);
            Node e1 = E();
            this.lexicalAnalysis.accept(ValidTokens.SEMI);
            Node e2 = E();
            this.lexicalAnalysis.accept(ValidTokens.SEMI);
            Node e3 = E();
            this.lexicalAnalysis.accept(ValidTokens.RPAREN);
            Node i = I();
            
            Node s1 = new Node(ValidNode.ValidTypes.get("SEQUENCE"));
            Node s2 = new Node(ValidNode.ValidTypes.get("SEQUENCE"));
            Node l = new Node(ValidNode.ValidTypes.get("LOOP"));
            Node c = new Node(ValidNode.ValidTypes.get("COND"));
            Node b = new Node(ValidNode.ValidTypes.get("BREAK"));

            // Rajout d'un node Drop, avec l'expression de l'incrémentation (e3) en enfant
            // afin de supprimer la nouvelle valeur de l'itérateur, à chaque fin d'itération,
            // dans l'objectif d'éviter de saturer la pile de la machine
            s2.addNode(i);
            s2.addNode(new Node(ValidNode.ValidTypes.get("DROP"), e3));

            c.addNode(e2);
            c.addNode(s2);
            c.addNode(b);
            l.addNode(c);

            // Même démarche, pour supprimer la valeur de e1, à la fin de la boucle
            s1.addNode(new Node(ValidNode.ValidTypes.get("DROP"), e1));

            s1.addNode(l);

            return s1;
        }
        
        // Détection de boucle (while)
        if (this.lexicalAnalysis.check(ValidTokens.WHILE)) {
            // While
            this.lexicalAnalysis.accept(ValidTokens.LPAREN);
            Node e = E();
            this.lexicalAnalysis.accept(ValidTokens.RPAREN);
            Node i = I();

            Node l = new Node(ValidNode.ValidTypes.get("LOOP"));
            Node c = new Node(ValidNode.ValidTypes.get("COND"));
            Node b = new Node(ValidNode.ValidTypes.get("BREAK"));

            l.addNode(c);
            c.addNode(e);
            c.addNode(i);
            c.addNode(b);

            return l;
        }

        // Détection de boucle (do-while)
        if (this.lexicalAnalysis.check(ValidTokens.DO)) {

            Node i = I();
            this.lexicalAnalysis.accept(ValidTokens.WHILE);
            this.lexicalAnalysis.accept(ValidTokens.LPAREN);

            Node e = E();
            this.lexicalAnalysis.accept(ValidTokens.RPAREN);
            this.lexicalAnalysis.accept(ValidTokens.SEMI);

            Node l = new Node(ValidNode.ValidTypes.get("LOOP"));
            Node b = new Node(ValidNode.ValidTypes.get("BREAK"));
            Node notE = new Node(ValidNode.ValidTypes.get("NOT"), e);           // !e
            Node c = new Node(ValidNode.ValidTypes.get("COND"), notE, b);       // if (!e) break;

            l.addNode(i);
            l.addNode(c);

            return l;
        }

        // Détection de l'instruction 'break'
        if (this.lexicalAnalysis.check(ValidTokens.BREAK)) {
            this.lexicalAnalysis.accept(ValidTokens.SEMI);
            Node b = new Node(ValidNode.ValidTypes.get("BREAK"));
            int line = this.lexicalAnalysis.currentToken.line;
            b.lineNumber = line;
            return b;
        }

        // Détection d'une déclaration de variable
        if (this.lexicalAnalysis.check(ValidTokens.INT)) {

            Node N = new Node(ValidNode.ValidTypes.get("SEQUENCE")); // Noeud séquence : un fils DECLARATION par variable

            // Création de noeuds DECLARATION, jusqu'à ne plus trouver de virgule
            do {
                // L'identificateur est lu avant d'être consommé, et de passer au token suivant
                String ident = this.lexicalAnalysis.currentToken.ident;
                int line = this.lexicalAnalysis.currentToken.line;
                this.lexicalAnalysis.accept(ValidTokens.IDENT);

                Node declaration = new Node(ValidNode.ValidTypes.get("DECLARATION"), ident);
                declaration.lineNumber = line;
                N.addNode(declaration);
            } while (this.lexicalAnalysis.check(ValidTokens.COMMA));

            this.lexicalAnalysis.accept(ValidTokens.SEMI); // Manger le token ";"
            return N;
        }

        // Détection de l'instruction 'return'
        if (this.lexicalAnalysis.check(ValidTokens.RETURN)) {
            Node e = E();
            this.lexicalAnalysis.accept(ValidTokens.SEMI);
            return new Node(ValidNode.ValidTypes.get("RETURN"), e);
        }

        // Ajouter le noeud drop au-dessus
        Node e = E(); // Parser le contenu de E
        this.lexicalAnalysis.accept(ValidTokens.SEMI); // Manger le token ";"
        return new Node(ValidNode.ValidTypes.get("DROP"), e);
    }

    /**
     * Analyse syntaxique pour un noeud d'expression
    */
    public Node E() {
        return EE(0);
    }

    /**
     * Analyse syntaxique pour un noeud d'expression nécessitant la gestion des priorités
     * @param pmin La priorité minimale pour l'analyse des expressions
     * @return Le noeud représentant l'expression analysée
     */
    public Node EE(int pmin) {
        Node a1 = P();
        while (true) {
            NodeInfo op = ValidNode.OP.get(this.lexicalAnalysis.currentToken.type);
            if (op == null || op.priority < pmin) {
                break;
            }
            int line = this.lexicalAnalysis.currentToken.line;
            this.lexicalAnalysis.next();
            Node a2 = EE(op.priority + op.associativity);
            a1 = new Node(op.NodeType, a1, a2);
            a1.lineNumber = line;
        }
        return a1;
    }

    /* 
        Analyse syntaxique pour un noeud primaire (constante, parenthèse, etc.)
    */
    public Node P() {

        // Cas où l'on détectera un moins unaire
        if (this.lexicalAnalysis.check(ValidTokens.MINUS)) {
            Node p = P();
            return new Node(ValidNode.ValidTypes.get("UNARY_MINUS"), p);
        }

        // Cas où l'on détectera un token Not
        if (this.lexicalAnalysis.check(ValidTokens.NOT)) {
            Node p = P();
            return new Node(ValidNode.ValidTypes.get("NOT"), p);
        }

        return S();
    }

    public Node S() {
        Node a = A();

        // Détection d'un appel à une fonction
        if (this.lexicalAnalysis.check(ValidTokens.LPAREN)) {

            // Création du noeud de type Call, avec l'atome
            // (le nom de la fonction à appeler) en premier enfant
            Node c = new Node(ValidNode.ValidTypes.get("CALL"), a);

            // Ajout des paramètres (s'il y en a)
            if (!this.lexicalAnalysis.check(ValidTokens.RPAREN)){
                while (true){    // peut-être remplacre "true" par "!this.lexicalAnalysis.check(ValidTokens.RPAREN)"
                    
                    Node e = E();
                    c.addNode(e);
                    
                    if (!this.lexicalAnalysis.check(ValidTokens.COMMA)) {
                        if (this.lexicalAnalysis.check(ValidTokens.RPAREN)){
                            break;
                        }
                        throw new SyntaxException("Expected ',' or ')' in function parameter list. Line :" + this.lexicalAnalysis.currentToken.line);
                    }
                } 
            }
            return c;
        }
        return a;
    }

    /* 
        Analyse syntaxique pour un noeud atomique (constante ou parenthèse)
    */
    public Node A() {

        // On consomme token si le token vérifié est bien une constante ou une parenthèse ouvrante
        // Mais si ça renvoie false, on consomme pas

        // Constante (A)
        if (this.lexicalAnalysis.check(ValidTokens.CONST)) {
            return new Node(ValidNode.ValidTypes.get("CONST"), this.lexicalAnalysis.lastToken.valeur); // On doit dans tous les cas renvoyer un arbre
        }

        // Identificateur : référence à une variable (A)
        // L'identificateur est lu avant d'être consommé
        if (this.lexicalAnalysis.currentToken.type == ValidTokens.IDENT) {
            Node ref = new Node(ValidNode.ValidTypes.get("REFERENCE"), this.lexicalAnalysis.currentToken.ident);
            ref.lineNumber = this.lexicalAnalysis.currentToken.line;
            this.lexicalAnalysis.next(); // Consommation de l'identificateur
            return ref;
        }

        // Expression entre parenthèses (( E ))
        else if (this.lexicalAnalysis.check(ValidTokens.LPAREN)) {
            Node e = E();
            this.lexicalAnalysis.accept(ValidTokens.RPAREN); // On vérifie qu'après récup de l'expression, on a bien une paranthèse fermante
            return e;
        }

        else {
            throw new SyntaxException("Constant, identifier or '(' expected at line " + this.lexicalAnalysis.currentToken.line);
        }
    }
}
