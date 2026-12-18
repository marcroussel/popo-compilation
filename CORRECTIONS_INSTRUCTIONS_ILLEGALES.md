# Interdire les instructions illégales et ajouter l'instruction vide

Ce document explique comment corriger cinq défauts du compilateur :

1. [`a ! b` est accepté](#1-interdire-a--b) alors que `!` est un opérateur unaire.
2. [La division (ou le modulo) par zéro](#2-interdire-la-division-par-zéro) n'est pas détectée.
3. [Une déclaration est acceptée seule dans un `if`, un `else` ou une boucle](#3-interdire-else-int-i-) : `else int i;`.
4. [L'instruction vide `;` n'existe pas](#4-ajouter-linstruction-vide-), donc `if (...) ;` est refusé.
5. [L'utilisation d'une variable sans valeur assignée](#5-interdire-lutilisation-dune-variable-sans-valeur) n'est pas détectée.

Les modifications concernent trois fichiers : `ValidNode.java`, `SyntaxAnalysis.java` et `SemanticAnalysis.java`. Pour la division par zéro à l'exécution, `CodeGenerator.java` est aussi concerné (facultatif).

> Le code proposé est écrit pour la branche `Rapport` (commit `a07c792`). **Il n'a pas encore été compilé ni exécuté.** À la fin du document, un tableau indique les tests de `tests_Claud` à lancer et à mettre à jour pour le vérifier.

---

## 1. Interdire `a ! b`

### Cause

Dans `ValidNode.java`, `!` est déclaré dans la table des opérateurs **binaires** :

```java
//Prio : 3
OP.put(ValidTokens.AND, new NodeInfo(ValidTokens.AND, 3, 1, 13));
OP.put(ValidTokens.NOT, new NodeInfo(ValidTokens.NOT, 3, 1, 15));   // <- en trop
```

Quand `EE()` lit `5 ! 3`, il voit `!` dans `OP` et construit un noeud `NOT` à **deux** enfants. Le code produit est `push 5`, `push 3`, `not` : le 5 reste en trop sur la pile, et aucune erreur n'est levée.

Le `!` unaire n'a pas besoin de cette ligne : il est déjà traité dans `P()`.

### Correction

Supprimer la ligne `OP.put(ValidTokens.NOT, ...)` de `ValidNode.java`.

### Résultat

Après le `5`, `EE()` ne trouve plus d'opérateur et s'arrête. `I()` attend alors un `;` et lève : `Token 'SEMI' expected, but 'NOT' found`.

Les expressions avec `!` unaire (`!a`, `!(a == b)`, `!!7`) et avec `!=` (un token différent, `NEQ`) ne sont pas touchées.

---

## 2. Interdire la division par zéro

Il y a deux situations différentes :

| Cas | Exemple | Quand le détecter ? |
|---|---|---|
| Le diviseur est une **constante** nulle | `a / 0`, `a % (5 - 5)` | **à la compilation** (analyse sémantique) |
| Le diviseur est une **variable** qui vaut 0 | `a / b` avec `b = 0` | seulement **à l'exécution** (impossible de connaître `b` à la compilation dans le cas général) |

Aujourd'hui, les deux cas compilent, et msm plante à l'exécution (erreur du processeur, sans message).

### 2.a. À la compilation : diviseur constant nul (recommandé)

Dans `SemanticAnalysis.java`, ajouter une méthode qui calcule la valeur d'une expression quand elle ne contient que des constantes, et qui renvoie `null` sinon :

```java
/**
 * Calcule la valeur d'une expression connue dès la compilation (uniquement des constantes).
 * @return la valeur, ou null si l'expression contient une variable, une assignation, etc.
 */
private Integer constValue(Node n) {
    if (n.type == 0) {                                  // CONST
        return Integer.parseInt(n.value);
    }
    if (n.nbChildren == 1) {
        Integer v = constValue(n.children.get(0));
        if (v == null) return null;
        if (n.type == 30) return -v;                    // UNARY_MINUS
        if (n.type == 15) return v == 0 ? 1 : 0;        // NOT
        return null;
    }
    if (n.nbChildren == 2) {
        Integer a = constValue(n.children.get(0));
        Integer b = constValue(n.children.get(1));
        if (a == null || b == null) return null;
        switch (n.type) {
            case 1:  return a + b;                                  // PLUS
            case 2:  return a - b;                                  // MINUS
            case 3:  return a * b;                                  // MUL
            case 4:  return b == 0 ? null : a / b;                  // DIV
            case 5:  return b == 0 ? null : a % b;                  // MOD
            case 6:  return a <  b ? 1 : 0;                         // LT
            case 7:  return a >  b ? 1 : 0;                         // GT
            case 8:  return a <= b ? 1 : 0;                         // LE
            case 9:  return a >= b ? 1 : 0;                         // GE
            case 10: return a == b ? 1 : 0;                         // EQ
            case 11: return a != b ? 1 : 0;                         // NEQ
            case 13: return (a != 0 && b != 0) ? 1 : 0;             // AND
            case 14: return (a != 0 || b != 0) ? 1 : 0;             // OR
        }
    }
    return null;   // variable, assignation, ... : valeur inconnue à la compilation
}
```

Puis ajouter les cas `DIV` et `MOD` dans le `switch` de `semnode()` :

```java
case 4: // DIV
case 5: // MOD
    for (Node c : N.children) {
        semnode(c);
    }
    Integer diviseur = constValue(N.children.get(1));
    if (diviseur != null && diviseur == 0) {
        throw new SemanticException("Division by zero, at line: " + N.lineNumber);
    }
    break;
```

`N.lineNumber` est déjà renseigné pour les opérateurs binaires, dans `EE()`.

Résultat :
- `a / 0`, `debug 1 % 0;` et `debug 10 / (5 - 5);` lèvent une `SemanticException` ;
- `a / b` compile toujours, car la valeur de `b` n'est pas connue à la compilation.

> C'est à faire **après** la partie 1. Avec un `NOT` binaire, `constValue` devrait aussi gérer un `NOT` à deux enfants.

### 2.b. À l'exécution : diviseur variable nul (facultatif)

Pour `a / b`, la seule solution est d'ajouter un test dans le code produit : si le diviseur vaut 0, on affiche un message et on arrête le programme proprement, au lieu de faire planter msm.

Dans `CodeGenerator.java` :

1. **Retirer `DIV` et `MOD` des instructions simples**. Sinon, ces noeuds sont traités par le premier `if` de `genNode()` et n'arrivent jamais dans le `switch` :
   ```java
   // InstructionSimples.put(4, new SimpleInstruction(4, "", "div"));
   // InstructionSimples.put(5, new SimpleInstruction(5, "", "mod"));
   ```
2. **Ajouter un cas dans le `switch`** de `genNode()` :
   ```java
   case 4: // DIV
   case 5: // MOD
       genNode(N.children.get(0));            // dividende
       genNode(N.children.get(1));            // diviseur
       int ok = nbLabel++;
       System.out.println("dup");             // copie du diviseur pour le tester
       System.out.println("jumpt " + ok);     // diviseur non nul : on continue
       for (char ch : "Erreur : division par zero\n".toCharArray()) {
           System.out.println("push " + (int) ch);
           System.out.println("send");        // affichage du message, caractère par caractère
       }
       System.out.println("halt");            // arrêt du programme
       System.out.println("." + ok);
       System.out.println(N.type == 4 ? "div" : "mod");
       break;
   ```

`jumpt` dépile la copie du diviseur : quand on arrive à `div` (ou `mod`), la pile contient bien le dividende puis le diviseur. Les étiquettes utilisent le même compteur `nbLabel` que les conditionnelles, elles restent donc uniques.

Limite : `halt` termine msm avec un code de retour 0. Le programme s'arrête proprement et affiche un message, mais ce n'est pas vu comme un échec par le système.

---

## 3. Interdire `else int i ;`

### Cause

En C, une déclaration n'est pas une instruction : elle ne peut apparaître que **directement dans un bloc**. `if (c) int i;`, `else int i;` et `while (c) int i;` sont refusés par un compilateur C.

Chez nous, la déclaration est traitée dans `I()`, la méthode qui analyse **toute** instruction. Elle est donc acceptée partout où une instruction est attendue, y compris seule derrière un `if`, un `else` ou une boucle.

### Correction

Dans `SyntaxAnalysis.java` :

1. **Créer une méthode `DI()`** (« déclaration ou instruction »). On y déplace le code de la déclaration, sans le modifier :
   ```java
   /*
       Analyse syntaxique d'un élément de bloc : une déclaration ou une instruction
   */
   public Node DI() {

       // Code de détection d'une déclaration de variable (déplacé depuis I())
       if (this.lexicalAnalysis.check(ValidTokens.INT)) {
           Node N = new Node(ValidNode.ValidTypes.get("SEQUENCE"));
           do {
               String ident = this.lexicalAnalysis.currentToken.ident;
               int line = this.lexicalAnalysis.currentToken.line;
               this.lexicalAnalysis.accept(ValidTokens.IDENT);

               Node declaration = new Node(ValidNode.ValidTypes.get("DECLARATION"), ident);
               declaration.lineNumber = line;
               N.addNode(declaration);
           } while (this.lexicalAnalysis.check(ValidTokens.COMMA));

           this.lexicalAnalysis.accept(ValidTokens.SEMI);
           return N;
       }

       // Sinon, c'est une instruction
       return I();
   }
   ```
2. **Dans le cas du bloc de `I()`**, appeler `DI()` au lieu de `I()` :
   ```java
   while (!this.lexicalAnalysis.check(ValidTokens.RBRACE)) {
       N.addNode(DI());          // avant : N.addNode(I());
   }
   ```
3. **Dans `I()`**, remplacer le code de la déclaration par une erreur explicite :
   ```java
   // Une déclaration seule n'est pas une instruction (ex : "else int i;")
   if (this.lexicalAnalysis.currentToken.type == ValidTokens.INT) {
       throw new SyntaxException("A declaration must be placed directly inside a block { ... }, at line "
               + this.lexicalAnalysis.currentToken.line);
   }
   ```

### Résultat

| Code | Avant | Après |
|---|---|---|
| `else int i ;` | accepté | erreur de syntaxe |
| `if (a) int i ;` / `while (a) int i ;` | accepté | erreur de syntaxe |
| `else { int i ; }` | accepté | accepté |
| `{ int a; ... }` | accepté | accepté |
| `int a;` en dehors de tout bloc | **plantage** (`NoSuchElementException`) | erreur de syntaxe avec un message clair |

Le dernier cas est un bonus : `F()` appelle `I()`, donc une déclaration en dehors de tout bloc lève maintenant une erreur explicite, au lieu de faire planter le compilateur dans la table des symboles.

> Sur la branche `functions`, `F()` lit le corps de la fonction avec `I()`. Ce corps commence par `{`, donc il passe par le cas du bloc, qui appelle `DI()` : la correction s'applique de la même façon.

---

## 4. Ajouter l'instruction vide `;`

### Cause

`I()` ne connaît pas l'instruction vide. Sur un `;` seul, aucun cas ne correspond : `I()` appelle `E()`, et `A()` lève `Constant, identifier or '(' expected`.

### Correction

Au **début** de `I()`, dans `SyntaxAnalysis.java` :

```java
// Instruction vide : ";" seul
if (this.lexicalAnalysis.check(ValidTokens.SEMI)) {
    return new Node(ValidNode.ValidTypes.get("SEQUENCE"));   // séquence sans enfant : aucun code généré
}
```

Rien d'autre à changer :
- l'analyse sémantique d'une `SEQUENCE` sans enfant ne fait rien (cas `default`) ;
- la génération de code d'une `SEQUENCE` parcourt ses enfants, donc elle n'écrit rien.

### Résultat

```c
if (a == 1) ;               // correct : ne fait rien
if (a == 1) ; else a = 2;   // correct
while (f(x) == 0) ;         // correct (boucle à corps vide)
;;                          // correct : deux instructions vides
```

Comme en C, `if (a == 1);` est souvent une erreur d'inattention : le `;` termine le `if`, et l'instruction suivante est toujours exécutée. Les compilateurs C affichent un avertissement dans ce cas, mais l'acceptent.

---

## 5. Interdire l'utilisation d'une variable sans valeur

### Cause

```c
int a;
int b;
b = a;      // compile sans erreur : a vaut 0, ou ce qui restait dans sa case de la pile
```

Rien dans le compilateur ne mémorise si une variable a reçu une valeur. De plus, dans `semnode()`, le cas `ASSIGN` analyse ses deux enfants de la même façon : le `a` à gauche de `a = 5` passe par le cas `REFERENCE`, comme une lecture. On ne peut donc pas distinguer une lecture d'une écriture.

### Principe : l'« affectation certaine »

C'est le principe de Java (`variable might not have been initialized`). On garde, pendant l'analyse sémantique, l'**ensemble des variables qui ont certainement reçu une valeur** :

- une **assignation** ajoute la variable à l'ensemble ;
- une **lecture** d'une variable absente de l'ensemble est une erreur ;
- après un **`if`**, une variable n'est certainement assignée que si elle l'est **dans les deux branches**. Sans `else`, il n'y a donc rien de nouveau ;
- les **boucles** n'ont pas besoin de cas particulier. Un `while` est un `LOOP( COND( e , corps , BREAK ) )` : la règle du `if` s'applique, avec le `BREAK` comme seconde branche. Comme le corps peut n'être jamais exécuté, ses assignations ne comptent pas après la boucle. C'est le bon comportement.

L'analyse est volontairement prudente. Elle peut refuser un programme qui ne lit jamais réellement une variable vide (comme Java), mais elle n'accepte jamais une vraie lecture d'une variable sans valeur.

### Correction

Dans `SemanticAnalysis.java` :

1. **Ajouter l'ensemble** (et les imports `java.util.HashSet` et `java.util.Set`) :
   ```java
   // Variables ayant certainement reçu une valeur à l'endroit analysé
   private Set<Symbol> initialized = new HashSet<>();
   ```
   `Symbol` ne redéfinit pas `equals()` : deux variables de même nom déclarées dans deux blocs différents sont donc bien deux éléments différents de l'ensemble.

2. **Cas `ASSIGN`** : analyser d'abord le membre droit, puis marquer la variable de gauche, **sans** passer par le cas `REFERENCE` (ce n'est pas une lecture) :
   ```java
   case 12: // ASSIGN
       Node gauche = N.children.get(0);
       if (gauche.type != ValidNode.ValidTypes.get("REFERENCE")) {
           throw new SemanticException("Cannot assign value to non-reference variable, at line: " + N.lineNumber);
       }

       // Le membre droit d'abord : "a = a + 1;" doit être refusé si a n'a pas encore de valeur
       semnode(N.children.get(1));

       // Puis la variable assignée : ce n'est pas une lecture, on ne vérifie pas qu'elle a une valeur
       Symbol cible = SymbolTable.find(gauche.Ident);
       if (cible.type != ValidSymbol.ValidTypes.get("VARIABLE")) {
           throw new SemanticException("Cannot assign value to non-reference variable, at line: " + N.lineNumber);
       }
       gauche.index = cible.index;
       initialized.add(cible);
       break;
   ```
   Une assignation multiple `a = b = c = 0;` est l'arbre `ASSIGN(a, ASSIGN(b, ASSIGN(c, 0)))`. Le membre droit étant traité en premier, `c`, puis `b`, puis `a` sont marqués : cela reste correct.

3. **Cas `REFERENCE`** (qui n'est plus atteint que pour une lecture) : ajouter la vérification, juste avant `N.index = ...` :
   ```java
   if (!initialized.contains(symbolToFind)) {
       throw new SemanticException("Variable '" + N.Ident + "' used before being assigned, at line: " + N.lineNumber);
   }
   ```

4. **Nouveau cas `COND`** :
   ```java
   case 23: // COND
       // La condition est toujours évaluée
       semnode(N.children.get(0));
       Set<Symbol> avant = new HashSet<>(initialized);

       // Branche "vraie"
       semnode(N.children.get(1));
       Set<Symbol> apresVrai = initialized;

       // Branche "fausse" (ou rien s'il n'y a pas de else), en repartant de l'état d'avant le if
       initialized = new HashSet<>(avant);
       if (N.nbChildren > 2) {
           semnode(N.children.get(2));
       }

       // Après le if : seulement les variables assignées dans les DEUX branches
       initialized.retainAll(apresVrai);
       break;
   ```

Les cas `BLOCK`, `SEQUENCE` et `LOOP` ne changent pas : ils analysent leurs enfants dans l'ordre, ce qui est exactement ce qu'il faut.

### Résultat

```c
{
    int a, b, c;
    b = a;                        // erreur : a n'a pas de valeur
    a = a + 1;                    // erreur : a n'a pas de valeur (membre droit)
    a = 5;
    b = a;                        // correct
    if (b > 0) c = 1;
    debug c;                      // erreur : c n'est assigné que si b > 0
    if (b > 0) c = 1; else c = 2;
    debug c;                      // correct : c est assigné dans les deux branches
    while (b < 10) { int d; d = b; b = b + 1; }   // correct
}
```

À savoir :
- Comme nos `&&` et `||` évaluent toujours leurs deux membres (pas d'évaluation paresseuse), une assignation dans le membre droit est bien exécutée. La compter comme certaine est donc correct pour **notre** compilateur, mais ne le serait pas en C.
- **Branche `functions`** : les paramètres d'une fonction reçoivent une valeur à l'appel. Il faut donc les ajouter à `initialized` au début de l'analyse de la fonction, et vider l'ensemble au début de chaque nouvelle fonction.

---

## Après les corrections : ce qu'il faut mettre à jour

### Les tests de `tests_Claud`

| Test | Directive actuelle | Nouvelle directive |
|---|---|---|
| `2_91_limite_non_binaire_accepte.c` | `ATTENDU : 0` | `ERREUR_COMPILATION : Token 'SEMI' expected, but 'NOT' found` |
| `3_13_variable_non_initialisee.c` | `ATTENDU : 0` | `ERREUR_COMPILATION : used before being assigned` |
| `3_23_variable_non_initialisee_valeur_residuelle.c` | `ATTENDU : 5 5` | `ERREUR_COMPILATION : used before being assigned` |
| `3_20_declaration_hors_bloc.c` | `ERREUR_COMPILATION : NoSuchElementException` | `ERREUR_COMPILATION : A declaration must be placed directly inside a block` |
| `4_11_imbrication_du_rapport.c` | `ATTENDU : 2 3 5` | remplacer `else int i ;` par `else { int i ; }` (même résultat attendu) |
| `4_12_else_declaration.c` | `ATTENDU : 7` | `ERREUR_COMPILATION : A declaration must be placed directly inside a block` |
| `4_90_limite_instruction_vide.c` | `ERREUR_COMPILATION : Constant, identifier or '(' expected` | `ATTENDU :` (rien n'est affiché) |
| `4_91_limite_division_par_zero.c` | `ERREUR_EXECUTION :` | avec la partie 2.b : `ATTENDU : Erreur : division par zero` ; sans : inchangé |

À ajouter :
- `debug 1 / 0;`, `debug 1 % 0;` et `debug 10 / (5 - 5);` : `ERREUR_COMPILATION : Division by zero` ;
- `if (a == 1) ; else debug 2;` : l'instruction vide dans un `if ... else`.

Ces programmes doivent être écrits dans un bloc `{ ... }` : une déclaration en dehors d'un bloc est maintenant refusée.

Il faut aussi vérifier que **les autres tests passent toujours**. En particulier, aucun test « correct » ne doit lire une variable avant de lui avoir donné une valeur.

### Le rapport

- **2.1.2** : retirer `a ! b` et la division par une constante nulle des problèmes. Garder la division par une variable nulle si la partie 2.b n'est pas faite.
- **3.1.1 / 3.1.2** : « L'impossibilité de l'utilisation d'une variable n'ayant pas de valeur assignée » devient vrai. Préciser que l'analyse se fait par branche (`if` / `else`).
- **3.1.2** : la déclaration en dehors de tout bloc lève une erreur explicite au lieu de faire planter le compilateur.
- **4.1.1** : l'exemple d'imbrication finit par `else int i ;`, qui devient une erreur. Le remplacer par `else { int i ; }`, et ajouter l'instruction vide (`if (...) ;`).
- **4.1.2** : retirer l'instruction vide des problèmes.
