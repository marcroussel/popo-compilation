# Corriger les problèmes du rapport et du compilateur

Ce document explique comment corriger :
- les erreurs trouvées dans le texte de `RAPPORT.md`, qui y sont aussi signalées par des commentaires `<!-- [Claude] ... -->` : cf. [0. Les erreurs dans le texte du rapport](#0-les-erreurs-dans-le-texte-du-rapport) ;
- tous les défauts du compilateur décrits dans les sections "Ce qui ne fonctionne pas" du rapport (parties 1 à 6), ainsi que ceux que j'ai détectés en écrivant les tests de `tests_Claud`.

Les défauts des boucles (`CORRECTIONS_BOUCLES.md`), l'opérateur `a ! b` et l'instruction vide `;` (`CORRECTIONS_INSTRUCTIONS_ILLEGALES.md`) sont déjà corrigés dans le code actuel : ils ne sont pas repris ici.

**Partie 1 : organisation générale**
1. [L'absence de `main` n'est pas détectée](#1-labsence-de-main-nest-pas-détectée) : c'est msm qui refuse le programme.
2. [Un commentaire `/*` jamais fermé n'est pas signalé](#2-un-commentaire-jamais-fermé-nest-pas-signalé).
3. [Les erreurs de `accept()` sont signalées comme des erreurs lexicales](#3-les-erreurs-de-accept-sont-signalées-comme-des-erreurs-lexicales).
4. [Les erreurs sont affichées avec la pile d'appels Java](#4-les-erreurs-sont-affichées-avec-la-pile-dappels-java).
5. [Les erreurs de symboles n'indiquent pas la ligne](#5-les-erreurs-de-symboles-nindiquent-pas-la-ligne).
6. [Chaque compilation crée un fichier `debug.log`](#6-chaque-compilation-crée-un-fichier-debuglog).
7. [`lastToken` ne contient pas le dernier token consommé](#7-lasttoken-ne-contient-pas-le-dernier-token-consommé).

**Partie 2 : les expressions**

8. [`&&` et `||` évaluent toujours leurs deux membres](#8-les-opérateurs-et-et-ou-évaluent-toujours-leurs-deux-membres).
9. [La division et le modulo par zéro font planter msm](#9-la-division-et-le-modulo-par-zéro-font-planter-msm).
10. [Les constantes trop grandes font planter le compilateur, et `-2147483648` ne peut pas être écrit](#10-les-constantes-trop-grandes-font-planter-le-compilateur).

**Partie 3 : les variables**

11. [`int a = 5;` n'est pas supporté](#11-int-a--5-nest-pas-supporté).
12. [Une variable non initialisée contient une valeur résiduelle](#12-une-variable-non-initialisée-contient-une-valeur-résiduelle).
13. [`+=`, `-=`, `*=`, `/=`, `%=`, `++` et `--` ne sont pas supportés](#13-les-affectations-composées-et-lincrémentation-ne-sont-pas-supportées).

**Partie 4 : les conditionnelles**

14. [`else int i;` est accepté](#14-else-int-i-est-accepté).

**Partie 5 : les boucles**

15. [`break` et `continue` ne sont pas supportés](#15-break-et-continue-ne-sont-pas-supportés).
16. [Le `for` n'accepte ni clause vide, ni déclaration](#16-le-for-naccepte-ni-clause-vide-ni-déclaration).

**Partie 6 : les fonctions**

17. [On ne peut pas appeler une fonction déclarée plus bas](#17-on-ne-peut-pas-appeler-une-fonction-déclarée-plus-bas) (pas de prototypes).
18. [Le nombre d'arguments n'est pas vérifié](#18-le-nombre-darguments-nest-pas-vérifié).
19. [Le corps d'une fonction peut être écrit sans accolades, et une variable locale peut masquer un paramètre](#19-corps-sans-accolades-et-paramètre-masqué).
20. [Une fonction nommée `start`, `loop0`, `ifend0`, ... rend le programme invalide](#20-collisions-détiquettes).
21. [Pas de fonctions `void`, ni de `return;`](#21-pas-de-fonctions-void-ni-de-return).
22. [`main` peut avoir des paramètres](#22-main-peut-avoir-des-paramètres).
23. [Les messages d'erreur des appels sont faux ou incomplets](#23-les-messages-derreur-des-appels-sont-faux-ou-incomplets).

Au total, il faut modifier les quatre étapes du compilateur : surtout `SyntaxAnalysis.java`, `SemanticAnalysis.java` et `CodeGenerator.java`, un peu `LexicalAnalysis.java` et `Main.java`, et ajouter quelques champs dans `ValidTokens.java`, `ValidNode.java`, `Node.java`, `Symbol.java` et `SymbolTable.java`. Les corrections sont indépendantes les unes des autres, sauf quand c'est indiqué au début de leur section.

Toutes les corrections ont été appliquées ensemble sur une copie du code actuel (branche `main`, commit `3e2ff0d`), puis testées :
- les tests de `tests_Claud/c-files` passent, une fois mis à jour les attendus des 40 tests listés dans la [dernière partie](#après-les-corrections--ce-quil-faut-mettre-à-jour). Ce sont surtout les tests de limitations, qui décrivent justement les défauts corrigés, et quelques messages d'erreur qui ont changé ;
- les 31 nouveaux tests du dossier `tests_Claud/apres_corrections/` vérifient chaque correction en détail : ils passent tous.

Au total : 173 / 173 tests réussis.

---

## 0. Les erreurs dans le texte du rapport

| Section | Problème | Correction |
|---|---|---|
| Sommaire | Les liens vers les "Difficultés rencontrées" (2.2 à 6.2) pointent vers `#22-difficultés-rencontrés`, alors que les titres sont maintenant écrits "rencontrées" : les liens ne marchent plus | Ajouter un "e" à la fin de chaque lien : `#22-difficultés-rencontrées`, etc. |
| Sommaire | Deux entrées vides `- []()` dans la partie 1 | J'ai ajouté les entrées 1.1 et 1.3 à leur place |
| 1.1 | Titre vide (`### 1.1 `) | J'ai ajouté le titre "Architecture du compilateur" |
| 2.1.1 | `5--3;` vaut `8` : c'est vrai chez nous, mais en C, `--` est l'opérateur de décrémentation, et `5--3` ne compile pas | Écrire `5 - -3`, ou préciser la différence avec le C. Après la [correction 13](#13-les-affectations-composées-et-lincrémentation-ne-sont-pas-supportées), `5--3` est refusé, comme en C |
| 2.1.2 | "chose qui ne devrait pas être permise" : l'instruction est permise en C. Ce qui ne devrait pas arriver, c'est l'exécution de `b = 5` | "assigne quand même `5` à `b`, alors qu'en C le membre droit ne serait pas évalué" |
| 2.1.2 | Fautes : "divisions par zeros", "sont accepté" | "divisions par zéro", "sont acceptées" |
| 2.2 | La différence entre le moins binaire et le moins unaire n'est pas faite par l'analyse lexicale (elle produit le même token `MINUS` dans les deux cas), mais par l'analyse syntaxique (`P()` pour le moins unaire, `EE()` pour le moins binaire) | Corriger la phrase. Seule la différence entre `!` et `!=` est faite au niveau des tokens |
| 3 | Mon ancien commentaire `[Claude]`, au début de la partie, est obsolète | Le supprimer, ainsi que le nouveau qui le signale |
| 3.1.1 | Faute : "le permier a" | "le premier a" |
| 3.1.2 | "Déclarer une variable en dehors de tout bloc ... `NoSuchElementException`" n'est plus vrai : `int a;` en dehors d'une fonction donne `Token 'LPAREN' expected, but 'SEMI' found` (test `3_20`) | "Déclarer une variable en dehors d'une fonction (variable globale) n'est pas supporté" |
| 3.1.2 | Faute : "tout en leur assignant" | "tout en lui assignant" |
| 3.1.2 | Borne fausse : `-2147483647` fonctionne (test `3_03`), seul `-2147483648` plante | "inférieures à `-2147483647`" |
| 4.1.1 | Fautes : "précédants le else", "instructions valide" | "précédant le else", "instructions valides" |
| 4.1.2 | L'exemple contient `int a = 0`, qui n'est pas supporté (cf. 3.1.2), et il manque le `;` | `int a;` puis `a = 0;` |
| 4.2 | Faute : "il donc a fallu" | "il a donc fallu" |
| 5.1.2 | Les trois premiers points (boucles imbriquées, `do ... while`, `for` qui sature la pile) sont corrigés dans le code actuel (tests `5_22` à `5_26`) | Les supprimer. J'ai ajouté l'imbrication et le `for` à 100 000 tours dans 5.1.1 |
| 5.2 | "TO DO : Reprendre ce paragraphe" | J'ai écrit le paragraphe : supprimer la ligne "TO DO" |

---

## 1. L'absence de main n'est pas détectée

### Symptôme

```c
int f() {
    return 1;
}
```

La compilation réussit, mais msm refuse le code produit : `undefined label <main>`. L'erreur vient de la machine virtuelle, et non du compilateur.

### Cause

`Main.java` écrit `prep main` à la fin du code, sans vérifier qu'une fonction `main` a été compilée.

### Correction

Dans `Main.java`, après la boucle qui compile les fonctions, et avant `SymbolTable.end()`, on cherche `main` dans la portée globale, qui ne contient que des fonctions :

```java
// Vérification de fin de fichier : la fonction main doit exister
Symbol main = SymbolTable.symbolTableStack.getLast().get("main");
if (main == null || main.type != ValidSymbol.ValidTypes.get("FUNCTION")) {
    throw new SemanticException("No function 'main' in the program");
}

SymbolTable.end();
```

### Résultat

`Semantic Error: No function 'main' in the program` (test `1_05`).

---

## 2. Un commentaire jamais fermé n'est pas signalé

### Symptôme

```c
int main() {
    debug 1;
    /* commentaire jamais fermé
    debug 2;
}
```

L'erreur obtenue (`Constant, identifier or '(' expected`, ou une autre selon ce qui précède) ne parle pas du commentaire.

### Cause

Dans `LexicalAnalysis.next()`, la boucle qui passe le commentaire s'arrête soit sur `*/`, soit à la fin du fichier, sans faire la différence : la variable `end_detected` reste à `false` dans le second cas, mais elle n'est pas testée.

### Correction

```java
// Passage de l'astérisque
int startLine = line;          // ligne du début du commentaire
advanceChar();

boolean end_detected = false;
while (peekNextChar() != '\0' && !end_detected) {
    ...
}

// Commentaire jamais fermé : on lève une erreur
if (!end_detected) {
    throw new LexicalException(String.format("Unterminated comment starting at line %d", startLine));
}
```

### Résultat

`Lexical Error: Unterminated comment starting at line ...`, avec la ligne du `/*` (test `1_09`).

---

## 3. Les erreurs de accept() sont signalées comme des erreurs lexicales

### Symptôme

```c
int main() {
    debug (1 + 2;
}
```

donne `Lexical Error: Token 'RPAREN' expected, but 'SEMI' found at line 2`. Pourtant, tous les tokens sont valides : c'est une erreur de syntaxe.

### Cause

La méthode `accept()` est rangée dans la classe `LexicalAnalysis`, et elle lève une `LexicalException`.

### Correction

Dans `LexicalAnalysis.java`, `accept()` lève une `SyntaxException`, avec la ligne du token qui pose problème :

```java
import popo.compilation.syntaxAnalysis.SyntaxException;
...
public void accept(ValidTokens type) throws SyntaxException {
    if (currentToken.type != type) {
        throw new SyntaxException(
                String.format("Token '%s' expected, but '%s' found at line %d", type, currentToken.type, currentToken.line)
        );
    }
    next(); // Consomme le token suivant après l'acceptation
}
```

### Résultat

`Syntax Error: Token 'RPAREN' expected, but 'SEMI' found at line 2` (test `1_11`).

---

## 4. Les erreurs sont affichées avec la pile d'appels Java

### Symptôme

Pour n'importe quelle erreur dans le programme compilé :

```
Exception in thread "main" popo.compilation.semanticAnalysis.SemanticException: Semantic Error: ...
	at popo.compilation.semanticAnalysis.SemanticAnalysis.semnode(SemanticAnalysis.java:108)
	at popo.compilation.semanticAnalysis.SemanticAnalysis.semnode(SemanticAnalysis.java:122)
	...
```

### Cause

Les exceptions ne sont rattrapées nulle part : c'est la JVM qui les affiche.

### Correction

Dans `Main.java`, on entoure la compilation d'un `try`, qui rattrape seulement nos exceptions. Une autre exception (`NullPointerException`, ...) est un bug du compilateur : on garde alors la pile d'appels, utile pour le corriger.

```java
try {
    init(args[0]);
    SymbolTable.begin();

    while (codeGenerator.semanticAnalysis.syntaxAnalysis.lexicalAnalysis.currentToken.type != ValidTokens.EOS) {
        codeGenerator.genCode();
    }

    // ... vérifications de fin de fichier (corrections 1 et 17)

    SymbolTable.end();
}
catch (LexicalException | SyntaxException | SemanticException | SymbolException | CodeGenException e) {
    // Erreur dans le programme compilé : on affiche seulement le message, sans la pile d'appels Java
    System.err.println(e.getMessage());
    System.exit(1);
}
```

### Résultat

`Semantic Error: 'x' is not a function, at line: 4` (test `7_30`).

Attention : les tests `3_17`, `3_18`, `6_17` et `6_18` cherchaient le nom de la classe `SemanticException` dans l'erreur, qui n'apparaît plus. Il faut leur faire chercher le message.

---

## 5. Les erreurs de symboles n'indiquent pas la ligne

### Symptôme

`Unknown symbol: c` et `Symbol already declared: b` ne disent pas où se trouve l'erreur.

### Cause

`SymbolTable.declare()` et `SymbolTable.find()` ne reçoivent que le nom du symbole.

### Correction

Dans `SymbolTable.java`, on ajoute la ligne en paramètre :

```java
public static Symbol declare(String ident, int line) throws SymbolException {
    ...
        throw new SymbolException("Symbol already declared: " + ident + " at line " + line);
    ...
}

public static Symbol find(String ident, int line) throws SymbolException {
    ...
    throw new SymbolException("Unknown symbol: " + ident + " at line " + line);
}
```

Dans `SemanticAnalysis.java`, on appelle `SymbolTable.declare(N.Ident, N.lineNumber)` et `SymbolTable.find(N.Ident, N.lineNumber)`. Les noeuds `REFERENCE` et `DECLARATION` créés par `A()` et `I()` ont déjà leur `lineNumber` ; il faut le remplir aussi pour les noeuds `FUNC` et pour les paramètres, dans `F()` (cf. le code de la [correction 19](#19-corps-sans-accolades-et-paramètre-masqué)).

### Résultat

`Unknown symbol: zz at line 6` et `Symbol already declared: b at line 5` (tests `7_27` et `7_28`).

---

## 6. Chaque compilation crée un fichier debug.log

### Symptôme

Un fichier `debug.log` apparaît dans le dossier depuis lequel on lance le compilateur.

### Cause

Du code de débogage est resté dans `CodeGenerator.java`, `case 26: // FUNC` :

```java
for  (int i = 0; i < N.nbChildren; i++) {
    Node.debugNode(N.children.get(i));
}
```

`Node.debugNode()` écrit l'arbre de la fonction dans `debug.log`, avec `DebugLogger`.

### Correction

Supprimer ces trois lignes, ou ne les exécuter que si une constante `DEBUG` vaut `true`.

### Résultat

Plus de fichier `debug.log`.

---

## 7. lastToken ne contient pas le dernier token consommé

### Symptôme

Aucun pour l'instant : le code fonctionne, mais par chance.

### Cause

À la fin de `LexicalAnalysis.next()` :

```java
this.lastToken = new Token(this.currentToken);
```

`lastToken` est donc une copie du **nouveau** token, et non du token qui vient d'être consommé. Pourtant, `F()` lit `lastToken.ident` après `accept(IDENT)`, et `A()` lit `lastToken.valeur` après `check(CONST)`. Cela marche seulement parce que `currentToken` est modifié sur place : quand le nouveau token est `(` ou `;`, il garde le champ `ident` ou `valeur` du token précédent. De plus, pour les tokens de deux caractères (`==`, `&&`, ...), `next()` s'arrête avant de mettre à jour `lastToken`.

Si un jour `next()` crée un nouvel objet `Token` (comme il le fait déjà pour `EOS`), `F()` et `A()` liront de mauvaises valeurs.

### Correction

On sauvegarde le token au **début** de `next()`, avant de lire le suivant :

```java
public void next() {

    // Sauvegarde du token qui vient d'être consommé
    this.lastToken = new Token(this.currentToken);

    skipSpaces();
    ...
```

et on supprime le bloc `try { this.lastToken = ... }` de la fin de la méthode.

### Résultat

`lastToken` contient vraiment le dernier token consommé. Les corrections 10, 19 et 23 s'appuient dessus.

---

## 8. Les opérateurs ET et OU évaluent toujours leurs deux membres

### Symptôme

```c
b = 0;
(a = 0) && (b = 5);
debug b;                            // affiche 5, alors qu'en C on obtient 0

if (b != 0 && a / b > 1) ...        // si b vaut 0 : division par zéro, alors qu'en C a / b n'est pas calculé
```

### Cause

`AND` et `OR` sont des instructions simples (`and` et `or` de msm) : les deux membres sont calculés et empilés avant l'instruction.

```
push 0
dup
set 0          ; a = 0
push 5
dup
set 1          ; b = 5, toujours exécuté
and
```

### Correction

Dans `CodeGenerator.java`, on retire `13` et `14` de `InstructionSimples`, et on ajoute dans `genNode()` :

```java
case 13: // AND
case 14: // OR
    int labelLogic = nbLabelCond++;
    genNode(N.children.get(0));
    System.out.println("dup");
    // a && b : si a est faux, b n'est pas évalué, et le résultat est a (0)
    // a || b : si a est vrai, b n'est pas évalué, et le résultat est a (non nul)
    System.out.println((N.type == 13 ? "jumpf" : "jumpt") + " logicend" + labelLogic);
    System.out.println("drop 1");
    genNode(N.children.get(1));
    System.out.println(".logicend" + labelLogic);
    System.out.println("not");      // ramène le résultat à 0 ou 1
    System.out.println("not");
    break;
```

`jumpf` et `jumpt` retirent de la pile la valeur testée : d'où le `dup` avant. Si on ne saute pas, `drop 1` retire la copie de `a` avant de calculer `b`. Enfin, `not` puis `not` transforment toute valeur non nulle en `1`, comme le faisaient `and` et `or`.

```
push 0
dup
set 0
dup
jumpf logicend0     ; a est faux : on saute par-dessus b = 5
drop 1
push 5
dup
set 1
.logicend0
not
not
```

### Résultat

Le test `2_90` affiche `0 0` et le test `4_91` affiche `2`, comme en C (cf. aussi `7_01`).

---

## 9. La division et le modulo par zéro font planter msm

### Symptôme

`debug 1 / 0;`, `debug 1 / (5-5);` et `debug 7 % 0;` sont acceptés par le compilateur, puis msm plante sans message.

### Cause

`DIV` et `MOD` sont des instructions simples : msm calcule `mem[nx] / mem[tp]` en C, sans aucune vérification, et le processeur arrête le programme.

### Correction

La correction se fait en deux temps (c'est la même idée que dans `CORRECTIONS_INSTRUCTIONS_ILLEGALES.md`).

**À la compilation**, quand le diviseur est une expression constante : dans `SemanticAnalysis.java`, on calcule sa valeur.

```java
/**
 * Valeur d'une expression constante, calculable à la compilation
 * @return la valeur, ou null si l'expression dépend d'une variable ou d'un appel
 */
public static Integer constValue(Node N) {
    switch (N.type) {
        case 0: // CONST
            return Integer.parseInt(N.value);
        case 30: { // UNARY_MINUS
            Integer v = constValue(N.children.getFirst());
            return v == null ? null : -v;
        }
        case 1: case 2: case 3: { // PLUS, MINUS, MUL
            Integer a = constValue(N.children.get(0));
            Integer b = constValue(N.children.get(1));
            if (a == null || b == null) return null;
            return N.type == 1 ? a + b : N.type == 2 ? a - b : a * b;
        }
        default:
            return null;
    }
}
...
case 4: // DIV
case 5: // MOD
    for (Node c : N.children) {
        semnode(c);
    }
    // Division par une expression constante nulle : erreur à la compilation
    Integer divisor = constValue(N.children.get(1));
    if (divisor != null && divisor == 0) {
        throw new SemanticException("Division by zero, at line: " + N.lineNumber);
    }
    break;
```

**À l'exécution**, quand le diviseur dépend d'une variable : dans `CodeGenerator.java`, on retire `4` et `5` de `InstructionSimples`, et on teste le diviseur avant de diviser.

```java
case 4: // DIV
case 5: // MOD
    genNode(N.children.get(0));
    genNode(N.children.get(1));
    System.out.println("dup");
    System.out.println("jumpf divzero");    // diviseur nul : arrêt du programme (cf. Main)
    System.out.println(N.type == 4 ? "div" : "mod");
    break;
```

Dans `Main.java`, on écrit une seule fois, après le `halt` du programme, le code qui affiche le message et arrête la machine :

```java
// Arrêt du programme en cas de division par zéro (cf. CodeGenerator, DIV et MOD)
System.out.println(".divzero");
for (char c : "Runtime error: division by zero\n".toCharArray()) {
    System.out.println("push " + (int) c);
    System.out.println("send");             // send affiche un caractère
}
System.out.println("halt");
```

### Résultat

- `debug 1 / 0;`, `1 / (5-5)` et `7 % 0` donnent `Semantic Error: Division by zero, at line: ...` (tests `2_91` à `2_93`, `7_04`) ;
- `a / b` avec `b` qui vaut 0 affiche `Runtime error: division by zero`, puis arrête le programme proprement (tests `7_02` et `7_03`).

Remarque : `halt` termine msm avec le code 0. Dans les tests, ce cas s'écrit donc avec `ATTENDU`, et le message fait partie de l'affichage attendu.

---

## 10. Les constantes trop grandes font planter le compilateur

### Symptôme

- `debug 2147483648;` fait planter le compilateur (`NumberFormatException`) ;
- le plus petit entier, `-2147483648`, ne peut pas être écrit, alors que c'est un `int` valide.

### Cause

L'analyse lexicale convertit les constantes avec `Integer.parseInt()`, qui lève une exception Java au-delà de `2147483647`. Et `-2147483648` est lu comme le moins unaire appliqué à `2147483648`, qui est trop grand.

### Correction

*Utilise la [correction 7](#7-lasttoken-ne-contient-pas-le-dernier-token-consommé).*

Dans `LexicalAnalysis.java`, on vérifie la taille de la constante. On tolère `2147483648`, qui est rangé dans un `int` sous la forme `-2147483648` :

```java
import java.math.BigInteger;
...
// Constante trop grande pour un int : erreur
// (2147483648 est toléré ici, pour pouvoir écrire -2147483648 : cf. SyntaxAnalysis.P() et A())
String chiffres = tokenBuilder.toString();
if (new BigInteger(chiffres).compareTo(BigInteger.valueOf(2147483648L)) > 0) {
    throw new LexicalException(String.format("Integer constant too large: %s at line %d", chiffres, this.line));
}
this.currentToken.type = ValidTokens.CONST;
this.currentToken.valeur = (int) Long.parseLong(chiffres);   // 2147483648 devient -2147483648
```

On utilise `BigInteger`, car la constante peut ne même pas tenir dans un `long`.

Dans `SyntaxAnalysis.P()`, un moins directement suivi d'une constante donne une constante négative :

```java
if (this.lexicalAnalysis.check(ValidTokens.MINUS)) {
    // Constante négative : "-5" est lu comme une seule constante,
    // ce qui permet d'écrire -2147483648
    if (this.lexicalAnalysis.check(ValidTokens.CONST)) {
        return new Node(ValidNode.ValidTypes.get("CONST"), -this.lexicalAnalysis.lastToken.valeur);
    }
    Node p = P();
    return new Node(ValidNode.ValidTypes.get("UNARY_MINUS"), p);
}
```

En Java, `-(-2147483648)` vaut `-2147483648` : la constante obtenue est donc la bonne.

Dans `SyntaxAnalysis.A()`, `2147483648` sans moins devant est refusé :

```java
if (this.lexicalAnalysis.check(ValidTokens.CONST)) {
    int valeur = this.lexicalAnalysis.lastToken.valeur;

    // 2147483648 (lu -2147483648 par l'analyse lexicale) n'est permis qu'après un moins : cf. P()
    if (valeur == Integer.MIN_VALUE) {
        throw new SyntaxException("Integer constant too large: 2147483648 at line " + this.lexicalAnalysis.lastToken.line);
    }
    return new Node(ValidNode.ValidTypes.get("CONST"), valeur);
}
```

### Résultat

- `debug 2147483648;` et `debug 99999999999999999999999;` donnent `Integer constant too large` (tests `2_94`, `3_93`, `7_06`, `7_07`) ;
- `a = -2147483648; debug a;` affiche `-2147483648` (tests `3_94` et `7_05`) ;
- les priorités ne changent pas : le moins unaire avait déjà la priorité la plus forte, donc `-5 * 2` vaut toujours `-10`.

---

## 11. int a = 5; n'est pas supporté

### Symptôme

`int a = 5;` donne `Token 'SEMI' expected, but 'ASSIGN' found`.

### Cause

Le cas `INT` de `I()` ne lit que des identificateurs séparés par des virgules.

### Correction

On déplace la lecture d'une déclaration dans une nouvelle méthode `D()` de `SyntaxAnalysis.java`, appelée une fois le token `int` consommé. Elle traduit `int a = E` en `int a; a = E;` :

```java
/*
    Analyse syntaxique d'une déclaration, une fois le token "int" consommé :
    a, b = 5, c   (avec ou sans valeur initiale)
*/
public Node D() {
    Node N = new Node(ValidNode.ValidTypes.get("SEQUENCE")); // Noeud séquence : un fils DECLARATION par variable

    do {
        // L'identificateur est lu avant d'être consommé, et de passer au token suivant
        String ident = this.lexicalAnalysis.currentToken.ident;
        int line = this.lexicalAnalysis.currentToken.line;
        this.lexicalAnalysis.accept(ValidTokens.IDENT);

        Node declaration = new Node(ValidNode.ValidTypes.get("DECLARATION"), ident);
        declaration.lineNumber = line;
        N.addNode(declaration);

        // Valeur initiale : "int a = E" est traduit en "int a; a = E;"
        if (this.lexicalAnalysis.check(ValidTokens.ASSIGN)) {
            Node ref = new Node(ValidNode.ValidTypes.get("REFERENCE"), ident);
            ref.lineNumber = line;
            Node assign = new Node(ValidNode.ValidTypes.get("ASSIGN"), ref, E());
            assign.lineNumber = line;
            N.addNode(new Node(ValidNode.ValidTypes.get("DROP"), assign));
        }
    } while (this.lexicalAnalysis.check(ValidTokens.COMMA));

    return N;
}
```

Le cas `INT` de `I()` devient (il est déplacé ensuite par la [correction 14](#14-else-int-i-est-accepté)) :

```java
if (this.lexicalAnalysis.check(ValidTokens.INT)) {
    Node N = D();
    this.lexicalAnalysis.accept(ValidTokens.SEMI); // Manger le token ";"
    return N;
}
```

L'ordre des enfants de la séquence est important : l'analyse sémantique déclare `a` avant d'analyser `a = E`, et l'expression peut utiliser les variables déclarées avant elle (`int a = 5, c = a + 2;`). La virgule arrête `E()`, car ce n'est pas un opérateur de notre langage.

### Résultat

`int a = 5, b, c = a + 2;` donne `a = 5` et `c = 7` (tests `3_92` et `7_08`).

---

## 12. Une variable non initialisée contient une valeur résiduelle

### Symptôme

```c
int f() { int t; t = 42; return t; }
int g() { int u; return u; }
int main() {
    f();
    debug g();          // affiche 42
}
```

### Cause

`resn` ne fait que déplacer le sommet de la pile : la case de `u` contient ce qu'y avait laissé l'appel de `f`.

### Correction

*Utilise le champ `nbParams` de la [correction 19](#19-corps-sans-accolades-et-paramètre-masqué).*

Il y a deux solutions possibles :
- détecter à la compilation toute lecture d'une variable avant sa première affectation : c'est la solution décrite dans `CORRECTIONS_INSTRUCTIONS_ILLEGALES.md`, plus complète, mais plus complexe ;
- plus simple : donner la valeur 0 à toute variable au moment de sa déclaration. C'est celle qui est testée ici.

Dans `SemanticAnalysis.java`, `case 19: // DECLARATION`, on garde l'index de la variable dans le noeud :

```java
symbolToDeclare.index = nbVar;
N.index = nbVar;    // utilisé par la génération de code pour initialiser la variable
nbVar++;
```

Dans `CodeGenerator.java`, le cas `DECLARATION`, qui ne générait rien, initialise la variable :

```java
case 19: // DECLARATION
    // Une variable vaut 0 tant qu'on ne lui a rien assigné
    // (et non plus la valeur qui restait dans sa case de la pile)
    System.out.println("push 0");
    System.out.println("set " + N.index);
    break;
```

Attention : les paramètres sont aussi des noeuds `DECLARATION`, et ils ne doivent **pas** être remis à 0, puisqu'ils contiennent les arguments. Le cas `FUNC` doit donc sauter les `nbParams` premiers enfants de son bloc :

```java
// Les paramètres (premiers enfants du bloc) ne génèrent pas de code :
// leur valeur est déjà sur la pile
Node B = N.children.getFirst();
for (int i = N.nbParams; i < B.nbChildren; i++) {
    genNode(B.children.get(i));
}
```

### Résultat

Le test `3_91` affiche `0`. Une variable déclarée dans le corps d'une boucle est remise à 0 à chaque tour (test `7_09`).

---

## 13. Les affectations composées et l'incrémentation ne sont pas supportées

### Symptôme

`a += 2;` et `a++;` donnent `Constant, identifier or '(' expected`.

### Cause

Ces tokens n'existent pas : l'analyse lexicale lit `+` puis `=`, ou `+` puis `+`.

### Correction

Dans `ValidTokens.java`, on ajoute `PLUS_ASSIGN`, `MINUS_ASSIGN`, `MUL_ASSIGN`, `DIV_ASSIGN`, `MOD_ASSIGN`, `INCR` et `DECR`, et dans `LexicalAnalysis.java` :

```java
TWO_CHAR_TOKENS.put("+=", ValidTokens.PLUS_ASSIGN);
TWO_CHAR_TOKENS.put("-=", ValidTokens.MINUS_ASSIGN);
TWO_CHAR_TOKENS.put("*=", ValidTokens.MUL_ASSIGN);
TWO_CHAR_TOKENS.put("/=", ValidTokens.DIV_ASSIGN);
TWO_CHAR_TOKENS.put("%=", ValidTokens.MOD_ASSIGN);
TWO_CHAR_TOKENS.put("++", ValidTokens.INCR);
TWO_CHAR_TOKENS.put("--", ValidTokens.DECR);
```

Dans `ValidNode.java`, la table des affectations composées :

```java
// Affectations composées : a += b est lu a = a + b (même priorité que "=")
public static final HashMap<ValidTokens, Integer> COMPOUND = new HashMap<>();
static {
    COMPOUND.put(ValidTokens.PLUS_ASSIGN, ValidTypes.get("PLUS"));
    COMPOUND.put(ValidTokens.MINUS_ASSIGN, ValidTypes.get("MINUS"));
    COMPOUND.put(ValidTokens.MUL_ASSIGN, ValidTypes.get("MUL"));
    COMPOUND.put(ValidTokens.DIV_ASSIGN, ValidTypes.get("DIV"));
    COMPOUND.put(ValidTokens.MOD_ASSIGN, ValidTypes.get("MOD"));
}
```

Dans `SyntaxAnalysis.java`, tout est traduit en noeuds qui existent déjà (`ASSIGN` et une opération) : l'analyse sémantique et la génération de code n'ont donc rien à changer.

```java
/**
 * Construit l'affectation "a = a op e", pour a += e, ++a, a++, etc.
 * @param a la variable modifiée (doit être une référence)
 */
private Node compoundAssign(Node a, int opType, Node e) {
    if (a.type != ValidNode.ValidTypes.get("REFERENCE")) {
        throw new SyntaxException("Variable expected with '++', '--' or 'op=' at line " + this.lexicalAnalysis.currentToken.line);
    }
    Node copy = new Node(ValidNode.ValidTypes.get("REFERENCE"), a.Ident);
    copy.lineNumber = a.lineNumber;
    Node operation = new Node(opType, copy, e);
    operation.lineNumber = a.lineNumber;
    Node assign = new Node(ValidNode.ValidTypes.get("ASSIGN"), a, operation);
    assign.lineNumber = a.lineNumber;
    return assign;
}
```

Au début de la boucle de `EE()`, avec la même priorité (1) et la même associativité (à droite) que `=` :

```java
// Affectation composée (a += E) : même priorité et même associativité que "="
Integer compound = ValidNode.COMPOUND.get(this.lexicalAnalysis.currentToken.type);
if (compound != null && pmin <= 1) {
    this.lexicalAnalysis.next();
    a1 = compoundAssign(a1, compound, EE(1));
    continue;
}
```

Dans `P()`, la pré-incrémentation : `++a` vaut la nouvelle valeur de `a`.

```java
if (this.lexicalAnalysis.check(ValidTokens.INCR)) {
    return compoundAssign(P(), ValidNode.ValidTypes.get("PLUS"), new Node(ValidNode.ValidTypes.get("CONST"), 1));
}
if (this.lexicalAnalysis.check(ValidTokens.DECR)) {
    return compoundAssign(P(), ValidNode.ValidTypes.get("MINUS"), new Node(ValidNode.ValidTypes.get("CONST"), 1));
}
```

Dans `S()`, après le test de l'appel de fonction, la post-incrémentation : `a++` vaut l'ancienne valeur de `a`, et est traduit en `(a = a + 1) - 1`.

```java
if (this.lexicalAnalysis.check(ValidTokens.INCR)) {
    Node assign = compoundAssign(a, ValidNode.ValidTypes.get("PLUS"), new Node(ValidNode.ValidTypes.get("CONST"), 1));
    return new Node(ValidNode.ValidTypes.get("MINUS"), assign, new Node(ValidNode.ValidTypes.get("CONST"), 1));
}
if (this.lexicalAnalysis.check(ValidTokens.DECR)) {
    Node assign = compoundAssign(a, ValidNode.ValidTypes.get("MINUS"), new Node(ValidNode.ValidTypes.get("CONST"), 1));
    return new Node(ValidNode.ValidTypes.get("PLUS"), assign, new Node(ValidNode.ValidTypes.get("CONST"), 1));
}
```

### Résultat

`a += 2`, `a -= 2`, `a *= 10`, `a /= 2`, `a %= 4`, `b++`, `++b`, `b--`, `--b` et `a = b = c += 1` donnent les mêmes résultats qu'en C (tests `3_95`, `3_96` et `7_10`). `++5` est refusé (test `7_12`).

Attention : `5--3` est maintenant lu `5 --  3`, et il est refusé (`Variable expected ...`), comme en C (test `7_11`). Dans le test `2_12`, il faut écrire `5 - -3`.

---

## 14. else int i; est accepté

### Symptôme

```c
if (a) b = 1;
else int i;         // accepté, comme while (1) int b;
```

En C, une déclaration n'est pas une instruction : elle ne peut pas être le corps d'un `if`, d'un `else` ou d'une boucle.

### Cause

Les déclarations sont traitées dans `I()`, donc elles sont acceptées partout où une instruction est attendue.

### Correction

*Utilise la méthode `D()` de la [correction 11](#11-int-a--5-nest-pas-supporté).*

Un bloc contient des déclarations **ou** des instructions. On ajoute dans `SyntaxAnalysis.java` une méthode `DI()`, appelée dans la boucle des blocs (et dans le corps des fonctions, cf. la [correction 19](#19-corps-sans-accolades-et-paramètre-masqué)) :

```java
/*
    Analyse syntaxique d'un élément de bloc : une déclaration ou une instruction
*/
public Node DI() {
    if (this.lexicalAnalysis.check(ValidTokens.INT)) {
        Node N = D();
        this.lexicalAnalysis.accept(ValidTokens.SEMI); // Manger le token ";"
        return N;
    }
    return I();
}
```

Dans `I()`, on lit `int line = this.lexicalAnalysis.currentToken.line;` au début de la méthode, le cas `INT` devient une erreur :

```java
// Une déclaration n'est pas une instruction : elle n'est permise que directement dans un bloc
if (this.lexicalAnalysis.currentToken.type == ValidTokens.INT) {
    throw new SyntaxException("Declaration not allowed here (only directly inside a block) at line " + line);
}
```

et le cas du bloc appelle `DI()` au lieu de `I()` :

```java
while (!this.lexicalAnalysis.check(ValidTokens.RBRACE)) {
    N.addNode(DI());
}
```

### Résultat

`else int i;` et `while (1) int b;` donnent `Syntax Error: Declaration not allowed here ...` (tests `4_90`, `7_13` et `7_14`). `if (a) { int i; ... }` fonctionne toujours.

---

## 15. break et continue ne sont pas supportés

### Symptôme

`if (x == 3) break;` donne `Constant, identifier or '(' expected`.

### Cause

Les tokens `BREAK` et `CONTINUE` existent dans l'analyse lexicale, et le noeud `BREAK` existe déjà (les boucles l'utilisent pour sortir quand la condition est fausse), mais `I()` ne les reconnaît pas.

Pour `continue`, il y a une difficulté en plus : il ne saute pas au même endroit selon la boucle.
- `while` : au test de la condition, au début de la boucle ;
- `do ... while` : au test de la condition, à la **fin** de la boucle ;
- `for` : à l'incrémentation `e3`, qui doit être exécutée avant le test. Un simple `jump loopN` sauterait `e3`, et la boucle ne se terminerait jamais.

### Correction

Dans `ValidNode.java`, deux nouveaux types de noeuds :

```java
ValidTypes.put("CONTINUE", 29);
ValidTypes.put("CONTINUE_POINT", 31);    // endroit de la boucle où saute continue
```

Dans `SyntaxAnalysis.I()` :

```java
// break; et continue;
if (this.lexicalAnalysis.check(ValidTokens.BREAK)) {
    this.lexicalAnalysis.accept(ValidTokens.SEMI);
    Node b = new Node(ValidNode.ValidTypes.get("BREAK"));
    b.lineNumber = line;
    return b;
}
if (this.lexicalAnalysis.check(ValidTokens.CONTINUE)) {
    this.lexicalAnalysis.accept(ValidTokens.SEMI);
    Node c = new Node(ValidNode.ValidTypes.get("CONTINUE"));
    c.lineNumber = line;
    return c;
}
```

et chaque boucle reçoit un noeud `CONTINUE_POINT`, là où `continue` doit arriver :

| Boucle | Arbre actuel | Arbre corrigé |
|---|---|---|
| `while (e) i` | `LOOP(COND(e, i, BREAK))` | `LOOP(CONTINUE_POINT, COND(e, i, BREAK))` |
| `do i while (e);` | `LOOP(i, COND(!e, BREAK))` | `LOOP(i, CONTINUE_POINT, COND(!e, BREAK))` |
| `for (e1; e2; e3) i` | `... COND(e2, SEQUENCE(i, DROP(e3)), BREAK)` | `... COND(e2, SEQUENCE(i, CONTINUE_POINT, DROP(e3)), BREAK)` |

Dans `SemanticAnalysis.java`, on refuse `break` et `continue` en dehors d'une boucle : sinon, le code saute vers l'étiquette d'une autre boucle, ou vers une étiquette qui n'existe pas.

```java
// Nombre de boucles qui contiennent le noeud en cours d'analyse (pour break et continue)
public static int loopDepth;
...
case 24: // LOOP
    loopDepth++;
    for (Node c : N.children) {
        semnode(c);
    }
    loopDepth--;
    break;

case 25: // BREAK
case 29: // CONTINUE
    if (loopDepth == 0) {
        throw new SemanticException("'break' or 'continue' outside of a loop, at line: " + N.lineNumber);
    }
    break;
```

(et `loopDepth = 0;` au début de l'analyse de chaque fonction, dans le cas `FUNC`).

Dans `CodeGenerator.java`, on utilise `nbBreak`, le numéro de la boucle courante, comme pour `BREAK` :

```java
case 29: // CONTINUE
    System.out.println("jump continue" + nbBreak);
    break;

case 31: // CONTINUE_POINT : endroit où saute continue
    System.out.println(".continue" + nbBreak);
    break;
```

### Résultat

`break` et `continue` fonctionnent dans les trois types de boucles, et dans des boucles imbriquées, où ils ne concernent que la boucle la plus proche (tests `5_92`, `5_93` et `7_17`). En dehors d'une boucle, ils sont refusés (tests `7_18` et `7_19`).

---

## 16. Le for n'accepte ni clause vide, ni déclaration

### Symptôme

`for (;;)`, `for (; i < 3;)` et `for (int i = 0; i < 3; i = i + 1)` donnent `Constant, identifier or '(' expected`.

### Cause

Le cas `FOR` de `I()` appelle toujours `E()` pour chacune des trois clauses.

### Correction

*Utilise la méthode `D()` de la [correction 11](#11-int-a--5-nest-pas-supporté).*

Dans `SyntaxAnalysis.I()`, cas `FOR` :

```java
this.lexicalAnalysis.accept(ValidTokens.LPAREN);

// Initialisation : vide, déclaration (int i = 0) ou expression
Node init;
if (this.lexicalAnalysis.check(ValidTokens.INT)) {
    init = D();
} else if (this.lexicalAnalysis.currentToken.type == ValidTokens.SEMI) {
    init = new Node(ValidNode.ValidTypes.get("SEQUENCE"));
} else {
    init = new Node(ValidNode.ValidTypes.get("DROP"), E());
}
this.lexicalAnalysis.accept(ValidTokens.SEMI);

// Condition : vide = toujours vraie
Node e2;
if (this.lexicalAnalysis.currentToken.type == ValidTokens.SEMI) {
    e2 = new Node(ValidNode.ValidTypes.get("CONST"), 1);
} else {
    e2 = E();
}
this.lexicalAnalysis.accept(ValidTokens.SEMI);

// Incrémentation : vide ou expression
Node e3;
if (this.lexicalAnalysis.currentToken.type == ValidTokens.RPAREN) {
    e3 = new Node(ValidNode.ValidTypes.get("SEQUENCE"));
} else {
    e3 = new Node(ValidNode.ValidTypes.get("DROP"), E());
}
this.lexicalAnalysis.accept(ValidTokens.RPAREN);
Node i = I();
```

Les noeuds `DROP` sont maintenant créés ici : `init` et `e3` sont ajoutés tels quels dans l'arbre. Enfin, le `for` est placé dans un `BLOCK`, et non plus dans une `SEQUENCE`, pour que la variable déclarée dans l'initialisation n'existe que dans la boucle, comme en C :

```java
Node s1 = new Node(ValidNode.ValidTypes.get("BLOCK"));
s1.addNode(init);
s1.addNode(l);
return s1;
```

### Résultat

Les clauses vides fonctionnent (test `7_15`), `for (int i = 0; i < 3; i = i + 1) debug i;` affiche `0 1 2` (test `5_91`), et `i` n'existe plus après la boucle (test `7_16`).

---

## 17. On ne peut pas appeler une fonction déclarée plus bas

### Symptôme

```c
int main() {
    debug g(2);             // erreur : Unknown symbol: g
}
int g(int a) {
    return a;
}
```

De plus, `int f();` est lu comme une fonction au corps vide (qui renvoie 0) : une définition de `f` plus bas est alors refusée (`Symbol already declared: f`). Deux fonctions qui s'appellent l'une l'autre sont donc impossibles à écrire.

### Cause

Le compilateur lit et compile le fichier fonction par fonction : quand il compile `main`, `g` n'est pas encore dans la table des symboles. Et `F()` lit toujours un corps après les paramètres (le `;` étant l'instruction vide).

### Correction

On ajoute les prototypes, comme en C : `int g(int a);` déclare `g` sans la définir.

Dans `Node.java` : `public boolean isPrototype;`. Dans `Symbol.java` :

```java
public int nbParams;        // si FUNCTION : nombre de paramètres
public boolean isVoid;      // si FUNCTION : fonction void
public boolean defined;     // si FUNCTION : faux tant qu'on n'a vu que le prototype
```

(`nbParams` et `isVoid` servent aux corrections [18](#18-le-nombre-darguments-nest-pas-vérifié) et [21](#21-pas-de-fonctions-void-ni-de-return)).

Dans `SyntaxAnalysis.F()`, après les paramètres :

```java
// Prototype : int f(int a);
if (this.lexicalAnalysis.check(ValidTokens.SEMI)) {
    N.isPrototype = true;
    return N;
}
```

Dans `SemanticAnalysis.java`, une fonction peut être déclarée par un prototype, puis définie une seule fois, avec les mêmes paramètres :

```java
case 26: // FUNC
    Symbol f = SymbolTable.symbolTableStack.getLast().get(N.Ident);

    // Première déclaration (prototype ou définition)
    if (f == null) {
        f = SymbolTable.declare(N.Ident, N.lineNumber);
        f.type = ValidSymbol.ValidTypes.get("FUNCTION");
        f.nbParams = N.nbParams;
        f.isVoid = N.isVoid;
    }
    // Définition après un prototype : elle doit lui correspondre
    else if (f.type != ValidSymbol.ValidTypes.get("FUNCTION") || f.defined || N.isPrototype
            || f.nbParams != N.nbParams || f.isVoid != N.isVoid) {
        throw new SymbolException("Symbol already declared: " + N.Ident + " at line " + N.lineNumber);
    }

    if (N.isPrototype) {
        break;  // un prototype n'a pas de corps à analyser
    }
    f.defined = true;

    // ... suite inchangée : nbVar = 0, analyse du bloc, calcul de N.nbVar
```

Dans `CodeGenerator.java`, un prototype ne génère pas de code : `if (N.isPrototype) break;` au début du cas `FUNC`.

Enfin, un prototype jamais défini donnerait `undefined label` dans msm. On le vérifie dans `Main.java`, à côté de la vérification de `main` ([correction 1](#1-labsence-de-main-nest-pas-détectée)) :

```java
for (var entry : SymbolTable.symbolTableStack.getLast().entrySet()) {
    if (!entry.getValue().defined) {
        throw new SemanticException("Function '" + entry.getKey() + "' is declared but never defined");
    }
}
```

L'appel d'une fonction définie plus bas fonctionne dans msm, car msm ne remplace les étiquettes par des adresses qu'après avoir lu tout le fichier.

Une autre solution serait de lire tout le fichier avant de compiler les fonctions (deux passes), mais cela demande de réorganiser `Main`, qui compile les fonctions une par une.

### Résultat

`pair` et `impair`, qui s'appellent l'une l'autre, fonctionnent (test `7_21`). `int f();` suivi de sa définition fonctionne (test `6_96`), et un prototype sans définition donne `Function 'f' is declared but never defined` (test `6_95`). Une définition différente du prototype est refusée (test `7_22`).

---

## 18. Le nombre d'arguments n'est pas vérifié

### Symptôme

```c
int f(int a, int b) { return a + b; }
...
f(1);           // compile : b a une valeur indéterminée
f(1, 2, 3);     // compile : 3 prend la place de la première variable locale de f
```

### Cause

Le cas `CALL` de l'analyse sémantique vérifie que l'identificateur est une fonction, mais ne compte pas les arguments.

### Correction

*Utilise `nbParams`, ajouté par les corrections [17](#17-on-ne-peut-pas-appeler-une-fonction-déclarée-plus-bas) et [19](#19-corps-sans-accolades-et-paramètre-masqué).*

Dans `SemanticAnalysis.java`, cas `CALL`, après avoir vérifié que c'est une fonction :

```java
if (N.nbChildren - 1 != func.nbParams) {
    throw new SemanticException(String.format("Function '%s' expects %d argument(s), but %d given, at line: %d",
            name.Ident, func.nbParams, N.nbChildren - 1, name.lineNumber));
}
```

### Résultat

`Function 'f' expects 2 argument(s), but 1 given, at line: 10` (tests `6_91` et `6_92`).

---

## 19. Corps sans accolades et paramètre masqué

### Symptôme

```c
int f(int a) return a + 1;          // accepté, refusé en C
int g(int a) { int a; ... }         // accepté, refusé en C (a est déjà déclaré)
```

### Cause

`F()` lit le corps avec `I()`, qui accepte n'importe quelle instruction. Et quand le corps est un bloc, `I()` crée un deuxième noeud `BLOCK`, à l'intérieur du `BLOCK` des paramètres : l'analyse sémantique ouvre alors une nouvelle portée, où `int a` peut masquer le paramètre.

De plus, le nombre de variables locales est calculé avec `N.nbVar = nbVar - (N.children.getFirst().nbChildren - 1);`, ce qui suppose que le bloc contient exactement les paramètres, plus une seule instruction.

### Correction

Dans `Node.java` : `public int nbParams;    // si "FUNC"`.

Dans `SyntaxAnalysis.F()`, on compte les paramètres (en gardant leur ligne, pour la [correction 5](#5-les-erreurs-de-symboles-nindiquent-pas-la-ligne)), on exige l'accolade, et on ajoute les déclarations et les instructions du corps directement dans le bloc des paramètres :

```java
int line = this.lexicalAnalysis.currentToken.line;
this.lexicalAnalysis.accept(ValidTokens.IDENT);
Node N = new Node(ValidNode.ValidTypes.get("FUNC"), this.lexicalAnalysis.lastToken.ident);
N.lineNumber = line;
...
    // dans la boucle des paramètres
    this.lexicalAnalysis.accept(ValidTokens.INT);
    int paramLine = this.lexicalAnalysis.currentToken.line;
    this.lexicalAnalysis.accept(ValidTokens.IDENT);

    Node D = new Node(ValidNode.ValidTypes.get("DECLARATION"), this.lexicalAnalysis.lastToken.ident);
    D.lineNumber = paramLine;
    B.addNode(D);
    N.nbParams++;
...
// Corps de la fonction : obligatoirement entre accolades.
// Ses déclarations et instructions sont ajoutées dans le même bloc que les paramètres :
// ils ont donc la même portée, et "int f(int a) { int a; }" est refusé, comme en C
this.lexicalAnalysis.accept(ValidTokens.LBRACE);
while (!this.lexicalAnalysis.check(ValidTokens.RBRACE)) {
    B.addNode(DI());
}
return N;
```

(`DI()` vient de la [correction 14](#14-else-int-i-est-accepté) ; sans elle, utiliser `I()`).

Dans `SemanticAnalysis.java`, cas `FUNC` :

```java
// Nombre de variables locales de la fonction (nb Variables - nb Paramètres)
N.nbVar = nbVar - N.nbParams;
```

### Résultat

`int f(int a) return a + 1;` donne `Token 'LBRACE' expected` (test `6_94`), et `int g(int a) { int a; }` donne `Symbol already declared: a` (test `6_93`). Une variable déclarée dans un bloc intérieur (`{ int a; }`) peut toujours masquer un paramètre, comme en C.

---

## 20. Collisions d'étiquettes

### Symptôme

```c
int loop0() {
    return 3;
}
int main() {
    int i;
    i = 0;
    while (i < 1) i = i + 1;
    debug loop0();
}
```

La compilation réussit, mais msm refuse le programme : `invalid label`. C'est pareil pour une fonction nommée `start`, `loopend0`, `ifend0` ou `skipelse0` (ou avec un autre numéro).

### Cause

L'étiquette d'une fonction est son nom (`.loop0`), et le compilateur génère ses propres étiquettes avec la même forme : `.start`, `.loop0`, `.loopend0`, `.ifend0`, `.skipelse0`. msm refuse une étiquette définie deux fois.

### Correction

Dans `CodeGenerator.java`, on préfixe les étiquettes des fonctions :

```java
// Préfixe des étiquettes des fonctions : aucune étiquette générée par le compilateur
// (start, loopN, loopendN, continueN, ifendN, skipelseN, logicendN, divzero) ne commence par "f_"
public static final String FUNC_PREFIX = "f_";
...
case 26: // FUNC
    ...
    System.out.println("." + FUNC_PREFIX + N.Ident);
...
case 27: // CALL
    System.out.println("prep " + FUNC_PREFIX + N.children.getFirst().Ident);
```

et dans `Main.java` :

```java
System.out.println("prep " + CodeGenerator.FUNC_PREFIX + "main");
```

Deux fonctions ne peuvent pas non plus avoir la même étiquette : leurs noms sont différents, donc `f_` suivi du nom aussi (une fonction nommée `f_main` reçoit l'étiquette `f_f_main`).

### Résultat

Les fonctions `start`, `loop0`, `loopend0`, `ifend0`, `skipelse0`, `f_main` et `divzero` fonctionnent, même dans un programme qui contient des boucles et des conditionnelles (tests `6_97`, `6_98`, `6_9d` à `6_9f`, et `7_26`).

---

## 21. Pas de fonctions void, ni de return;

### Symptôme

`void f() { ... }` donne `Token 'INT' expected, but 'VOID' found`, et `return;` donne `Constant, identifier or '(' expected`.

### Cause

`F()` exige le token `int`, et `I()` lit toujours une expression après `return`.

### Correction

Dans `Node.java` : `public boolean isVoid;` (pour `Symbol.isVoid`, cf. la [correction 17](#17-on-ne-peut-pas-appeler-une-fonction-déclarée-plus-bas)).

Dans `SyntaxAnalysis.F()` :

```java
// Type de retour : int ou void
boolean isVoid = this.lexicalAnalysis.check(ValidTokens.VOID);
if (!isVoid) {
    this.lexicalAnalysis.accept(ValidTokens.INT);
}
...
N.isVoid = isVoid;
```

Dans `SyntaxAnalysis.I()` :

```java
if (this.lexicalAnalysis.check(ValidTokens.RETURN)) {
    Node r;
    if (this.lexicalAnalysis.check(ValidTokens.SEMI)) {
        r = new Node(ValidNode.ValidTypes.get("RETURN"));            // return; (fonction void)
    } else {
        r = new Node(ValidNode.ValidTypes.get("RETURN"), E());
        this.lexicalAnalysis.accept(ValidTokens.SEMI);
    }
    r.lineNumber = line;
    return r;
}
```

Dans `SemanticAnalysis.java`, on garde la fonction en cours d'analyse (`currentFunc = N;` dans le cas `FUNC`), pour vérifier les `return` :

```java
case 28: // RETURN
    if (currentFunc.isVoid && N.nbChildren > 0) {
        throw new SemanticException("Void function '" + currentFunc.Ident + "' cannot return a value, at line: " + N.lineNumber);
    }
    if (!currentFunc.isVoid && N.nbChildren == 0) {
        throw new SemanticException("Function '" + currentFunc.Ident + "' must return a value, at line: " + N.lineNumber);
    }
    for (Node c : N.children) {
        semnode(c);
    }
    break;
```

L'appel d'une fonction `void` n'a pas de valeur : il n'est permis que comme instruction, c'est-à-dire directement sous un `DROP`.

```java
// Vrai si le prochain CALL analysé est une instruction (son résultat est ignoré)
public static boolean callAsInstruction;
...
case 17: // DROP
    callAsInstruction = N.children.getFirst().type == ValidNode.ValidTypes.get("CALL");
    semnode(N.children.getFirst());
    break;
...
case 27: // CALL
    boolean asInstruction = callAsInstruction;
    callAsInstruction = false;     // les appels dans les arguments ne sont pas des instructions
    ...
    if (func.isVoid && !asInstruction) {
        throw new SemanticException("Void function '" + name.Ident + "' used in an expression, at line: " + name.lineNumber);
    }
```

Dans `CodeGenerator.java`, `return;` renvoie 0 : l'instruction `ret` de msm renvoie toujours une valeur, que le `drop 1` de l'instruction d'appel retire ensuite.

```java
case 28: // RETURN
    if (N.nbChildren == 0) {
        System.out.println("push 0");      // return; d'une fonction void
    } else {
        genNode(N.children.getFirst());
    }
    System.out.println("ret");
    break;
```

### Résultat

Les fonctions `void` et `return;` fonctionnent (tests `6_99` et `7_23`). `debug f() + 1;` avec `f` void, `return 1;` dans une fonction void, et `return;` dans une fonction `int` sont refusés (tests `7_24`, `7_25` et `6_9a`).

---

## 22. main peut avoir des paramètres

### Symptôme

`int main(int a) { debug a; }` compile, et `a` a une valeur indéterminée.

### Cause

`Main.java` appelle toujours `main` sans argument (`call 0`), mais rien ne vérifie que `main` n'a pas de paramètre.

### Correction

Dans `SemanticAnalysis.java`, cas `FUNC`, après `f.defined = true;` :

```java
if (N.Ident.equals("main") && (N.nbParams > 0 || N.isVoid)) {
    throw new SemanticException("Function 'main' must be declared 'int main()', at line: " + N.lineNumber);
}
```

### Résultat

`Semantic Error: Function 'main' must be declared 'int main()', at line: 4` (test `6_9b`).

---

## 23. Les messages d'erreur des appels sont faux ou incomplets

### Symptôme

| Code | Message actuel |
|---|---|
| `int a; a();` | `'null' is not a function, at line: 0` |
| `debug f;` (`f` est une fonction) | `Cannot assign value to non-reference variable`, alors qu'il n'y a pas d'affectation |
| `(5)(3);` | `Cannot call reference variable as a function` : c'est le contraire, `5` n'est pas une référence |

### Cause

Le cas `CALL` utilise `N.Ident` et `N.lineNumber` du noeud `CALL`, qui n'a ni l'un ni l'autre : le nom de la fonction est dans son premier enfant. Le cas `REFERENCE` reprend le message de `ASSIGN`.

### Correction

Dans `SyntaxAnalysis.S()`, on donne une ligne au noeud `CALL` :

```java
Node c = new Node(ValidNode.ValidTypes.get("CALL"), a);
c.lineNumber = this.lexicalAnalysis.lastToken.line;    // ligne de la parenthèse ouvrante
```

Dans `SemanticAnalysis.java`, cas `CALL` :

```java
Node name = N.children.getFirst();
if (name.type != ValidNode.ValidTypes.get("REFERENCE")) {
    throw new SemanticException("Only a function can be called, at line: " + N.lineNumber);
}

Symbol func = SymbolTable.find(name.Ident, name.lineNumber);
if (func.type != ValidSymbol.ValidTypes.get("FUNCTION")) {
    throw new SemanticException("'" + name.Ident + "' is not a function, at line: " + name.lineNumber);
}
```

et cas `REFERENCE` :

```java
if (symbolToFind.type != ValidSymbol.ValidTypes.get("VARIABLE")) {
    throw new SemanticException("'" + N.Ident + "' is a function, not a variable, at line: " + N.lineNumber);
}
```

### Résultat

`'a' is not a function, at line: 7` (test `6_9c`), `'f' is a function, not a variable, at line: 7` (tests `6_17` et `6_18`), et `Only a function can be called, at line: 4` (test `7_29`).

---

## Ce qui n'est pas corrigé ici

- **Les variables globales.** Il faudrait les ranger en dehors des zones de pile des fonctions. msm a les instructions `read` et `write`, qui lisent et écrivent à une adresse absolue : on pourrait réserver les variables globales avec un `resn` juste après `.start` (avant `prep main`), puis y accéder par leur adresse (`N - 1 - index`, où `N` est la taille de la mémoire de msm : `1 << 16`, ou `1 << 24` avec l'option `-m`). Il faudrait aussi que `F()` distingue `int x;` de `int f(` au niveau global.
- **Les autres types** (`char`, tableaux, pointeurs) : hors du sujet de ce document.
- **L'arrêt à la première erreur** : c'est le comportement habituel pour un compilateur de cette taille.

---

## Après les corrections : ce qu'il faut mettre à jour

### Le rapport

- 1.2.2 : supprimer les points corrigés par les corrections 1 à 5 (absence de `main`, erreurs de `accept()`, pile d'appels Java, lignes manquantes, commentaire non fermé). Il reste : seul le type `int`, pas de variables globales.
- 2.1.2 : les trois points sont corrigés (corrections 8, 9 et 10) : les passer dans 2.1.1, avec des exemples.
- 3.1.2 : `int a = 5;`, les constantes, les variables non initialisées et `+=` / `++` sont corrigés (corrections 10 à 13). Il ne reste que les variables globales.
- 4.1.2 : `else int i;` est maintenant refusé (correction 14) : il devient un exemple d'erreur dans 4.1.1.
- 5.1.2 : `break`, `continue`, et les clauses du `for` sont corrigés (corrections 15 et 16) : les passer dans 5.1.1.
- 6.1.2 : tous les points sont corrigés (corrections 17 à 23) : les passer dans 6.1.1.

### Les tests

Les 40 tests suivants décrivent l'ancien comportement : il faut changer leur directive d'en-tête (la deuxième ligne du fichier).

| Test | Nouvelle directive | Correction |
|---|---|---|
| `1_05_main_absent` | `// ERREUR_COMPILATION : No function 'main' in the program` | 1 |
| `1_09_commentaire_non_ferme` | `// ERREUR_COMPILATION : Unterminated comment starting at line` | 2 |
| `1_11_limite_erreur_syntaxe_signalee_lexicale` | `// ERREUR_COMPILATION : Syntax Error: Token 'RPAREN' expected` | 3 |
| `2_12_moins_unaire_et_binaire` | directive inchangée, mais remplacer `debug 5--3;` par `debug 5 - -3;` | 13 |
| `2_90_limite_pas_de_court_circuit` | `// ATTENDU : 0 0` | 8 |
| `2_91_limite_division_par_zero` | `// ERREUR_COMPILATION : Division by zero, at line: 4` | 9 |
| `2_92_limite_division_par_expression_nulle` | `// ERREUR_COMPILATION : Division by zero` | 9 |
| `2_93_limite_modulo_par_zero` | `// ERREUR_COMPILATION : Division by zero` | 9 |
| `2_94_limite_constante_trop_grande` | `// ERREUR_COMPILATION : Integer constant too large: 2147483648` | 10 |
| `3_17_assignation_a_une_constante` | `// ERREUR_COMPILATION : Cannot assign value to non-reference variable` | 4 |
| `3_18_assignation_a_une_expression` | `// ERREUR_COMPILATION : Cannot assign value to non-reference variable` | 4 |
| `3_91_limite_variable_non_initialisee_valeur_residuelle` | `// ATTENDU : 0` | 12 |
| `3_92_limite_declaration_avec_initialisation` | `// ATTENDU :` | 11 |
| `3_93_limite_entier_trop_grand` | `// ERREUR_COMPILATION : Integer constant too large` | 10 |
| `3_94_limite_entier_minimal` | `// ATTENDU :` | 10 |
| `3_95_limite_operateur_plus_egal` | `// ATTENDU :` | 13 |
| `3_96_limite_operateur_plus_plus` | `// ATTENDU :` | 13 |
| `4_90_limite_else_declaration` | `// ERREUR_COMPILATION : Declaration not allowed here` | 14 |
| `4_91_limite_division_par_zero_dans_condition` | `// ATTENDU : 2` | 8 |
| `5_90_limite_for_clauses_vides` | à supprimer : `for (;;) x = x + 1;` devient une boucle infinie (remplacé par `7_15`) | 16 |
| `5_91_limite_for_declaration` | `// ATTENDU : 0 1 2` | 16 |
| `5_92_limite_break` | `// ATTENDU :` | 15 |
| `5_93_limite_continue` | `// ATTENDU : 1 2 4 5` | 15 |
| `6_17_affectation_a_une_fonction` | `// ERREUR_COMPILATION : 'f' is a function, not a variable` | 4, 23 |
| `6_18_lecture_d_une_fonction` | `// ERREUR_COMPILATION : 'f' is a function, not a variable` | 4, 23 |
| `6_91_limite_arguments_manquants` | `// ERREUR_COMPILATION : expects 2 argument(s), but 1 given` | 18 |
| `6_92_limite_arguments_en_trop` | `// ERREUR_COMPILATION : expects 1 argument(s), but 3 given` | 18 |
| `6_93_limite_parametre_masque` | `// ERREUR_COMPILATION : Symbol already declared: a` | 19 |
| `6_94_limite_corps_sans_accolades` | `// ERREUR_COMPILATION : Token 'LBRACE' expected` | 19 |
| `6_95_limite_prototype` | `// ERREUR_COMPILATION : Function 'f' is declared but never defined` | 17 |
| `6_96_limite_prototype_puis_definition` | `// ATTENDU : 1` | 17 |
| `6_97_limite_nom_start` | `// ATTENDU : 3` | 20 |
| `6_98_limite_nom_etiquette_de_boucle` | `// ATTENDU : 3` | 20 |
| `6_99_limite_void` | `// ATTENDU : 1` | 21 |
| `6_9a_limite_return_sans_valeur` | `// ERREUR_COMPILATION : Function 'f' must return a value` | 21 |
| `6_9b_limite_main_avec_parametre` | `// ERREUR_COMPILATION : Function 'main' must be declared 'int main()'` | 22 |
| `6_9c_limite_message_appel_variable` | `// ERREUR_COMPILATION : 'a' is not a function, at line: 7` | 23 |
| `6_9d_limite_nom_ifend` | `// ATTENDU : 1 3` | 20 |
| `6_9e_limite_nom_skipelse` | `// ATTENDU : 1 3` | 20 |
| `6_9f_limite_nom_loopend` | `// ATTENDU : 3` | 20 |

On peut aussi retirer `limite` du nom de ces fichiers, puisque ce ne sont plus des limitations.

Ensuite, déplacer les 31 tests de `tests_Claud/apres_corrections/` dans `tests_Claud/c-files/` (par exemple dans un dossier `7_apres_corrections/`), puis lancer `java tests_Claud/RunTests.java` : on doit obtenir 173 / 173 tests réussis.
