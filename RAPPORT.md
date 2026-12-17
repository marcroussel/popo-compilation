# Rapport de Projet : Compilation

## Sommaire
- [**1. Organisation générale du projet**](#1-organisation-générale-du-projet)
    - [1.1 Architecture du compilateur](#11-architecture-du-compilateur)
    - [1.2 Fonctionnalités générales du projet](#12-fonctionnalités-générales-du-projet)
        - [1.2.1 Ce qui fonctionne](#121-ce-qui-fonctionne)
        - [1.2.2 Ce qui ne fonctionne pas](#122-ce-qui-ne-fonctionne-pas)
    - [1.3 Compilation, exécution et tests](#13-compilation-exécution-et-tests)
- [**2. Fonctionnalité 1 : Les expressions mathématiques**](#2-fonctionnalité-1--les-expressions-mathématiques)
    - [2.1. Etat d'avancement](#21-etat-davancement)
        - [2.1.1. Ce qui fonctionne](#211-ce-qui-fonctionne)
        - [2.1.2. Ce qui ne fonctionne pas](#212-ce-qui-ne-fonctionne-pas)
    - [2.2. Difficultés rencontrées](#22-difficultés-rencontrés)

- [**3. Fonctionnalité 2 : Les variables**](#3-fonctionnalité-2--les-variables)
    - [3.1. Etat d'avancement](#31-etat-davancement)
        - [3.1.1. Ce qui fonctionne](#311-ce-qui-fonctionne)
        - [3.1.2. Ce qui ne fonctionne pas](#312-ce-qui-ne-fonctionne-pas)
    - [3.2. Difficultés rencontrées](#32-difficultés-rencontrés)

- [**4. Fonctionnalité 3 : Les conditionnelles**](#4-fonctionnalité-3--les-conditionnelles)
    - [4.1 Etat d'avancement](#41-etat-davancement)
        - [4.1.1. Ce qui fonctionne](#411-ce-qui-fonctionne)
        - [4.1.2. Ce qui ne fonctionne pas](#412-ce-qui-ne-fonctionne-pas)
    - [4.2. Difficultés rencontrées](#42-difficultés-rencontrés)
- [**5. Fonctionnalité 4 : Les boucles**](#5-fonctionnalité-4--les-boucles)
    - [5.1 Etat d'avancement](#51-etat-davancement)
        - [5.1.1. Ce qui fonctionne](#511-ce-qui-fonctionne)
        - [5.1.2. Ce qui ne fonctionne pas](#512-ce-qui-ne-fonctionne-pas)
    - [5.2. Difficultés rencontrées](#52-difficultés-rencontrés)
- [**6. Fonctionnalité 5 : Les fonctions**](#6-fonctionnalité-5--les-fonctions)
    - [6.1 Etat d'avancement](#61-etat-davancement)
        - [6.1.1. Ce qui fonctionne](#611-ce-qui-fonctionne)
        - [6.1.2. Ce qui ne fonctionne pas](#612-ce-qui-ne-fonctionne-pas)
    - [6.2. Difficultés rencontrées](#62-difficultés-rencontrés)
<!-- [Claude] Les liens du sommaire vers les sections "Difficultés rencontrées" (2.2, 3.2, 4.2, 5.2 et 6.2) ne fonctionnent pas : les titres ont été corrigés en "rencontrées", mais les liens pointent toujours vers "#22-difficultés-rencontrés". Il faut ajouter un "e" à la fin de chaque lien : "#22-difficultés-rencontrées", etc. -->


## 1. Organisation générale du projet
### 1.1 Architecture du compilateur
Notre compilateur est écrit en `Java`. Il lit un fichier source écrit dans un sous-ensemble du langage C, et écrit sur la sortie standard le code de la machine virtuelle à pile `msm` (fournie dans le dossier `msm/`). La compilation se fait en quatre étapes successives, chacune rangée dans son propre package de `src/main/java/popo/compilation/` :
```
fichier.c --> Analyse lexicale --> Analyse syntaxique --> Analyse sémantique --> Génération de code --> code msm
                  (tokens)              (arbre)            (arbre annoté)         (sortie standard)
```
- **L'analyse lexicale** (`lexicalAnalysis/` et `token/`) découpe le texte du fichier en tokens : mots-clés, identificateurs, constantes, opérateurs et délimiteurs. Elle ignore les espaces et les commentaires.
- **L'analyse syntaxique** (`syntaxAnalysis/` et `node/`) vérifie que la suite de tokens respecte la grammaire du langage, et construit l'arbre syntaxique par descente récursive. La priorité et l'associativité des opérateurs sont décrites dans la table `ValidNode.OP`.
- **L'analyse sémantique** (`semanticAnalysis/` et `symbol/`) parcourt l'arbre avec la table des symboles : elle vérifie que chaque variable ou fonction utilisée a bien été déclarée, et attribue à chaque variable sa case dans la pile.
- **La génération de code** (`codeGenerator/`) parcourt l'arbre annoté et écrit les instructions `msm` qui correspondent à chaque nœud.

Le `Main` traite le fichier fonction par fonction : pour chaque fonction, il enchaîne les quatre étapes, puis passe à la fonction suivante. Une fois toutes les fonctions compilées, il écrit le point d'entrée du programme (`.start`), qui appelle la fonction `main`, puis arrête la machine (`halt`).

Chaque étape lève sa propre exception en cas d'erreur (`LexicalException`, `SyntaxException`, `SemanticException`, `SymbolException` ou `CodeGenException`), ce qui arrête la compilation.


### 1.2 Fonctionnalités générales du projet
#### 1.2.1 Ce qui fonctionne
- La lecture du fichier source à compiler, donné en argument du programme :
    - `java -cp target/classes popo.compilation.Main fichier.c > fichier.txt`
- La reconnaissance de tous les tokens de notre langage :
    - les mots-clés : `int`, `if`, `else`, `while`, `do`, `for`, `return`, `debug`
    - les identificateurs, composés de lettres, de chiffres et de `_` : `a`, `ma_variable`, `x2`
    - les constantes entières : `0`, `42`, `2147483647`
    - les opérateurs d'un ou de deux caractères : `+`, `-`, `*`, `/`, `%`, `=`, `==`, `!=`, `<`, `<=`, `>`, `>=`, `&&`, `||`, `!`
    - les délimiteurs : `(`, `)`, `{`, `}`, `;`, `,`
- Les espaces, tabulations et retours à la ligne sont ignorés, quelle que soit la mise en page du code
- Les commentaires sur une ligne et sur plusieurs lignes :
    ```c
        /* commentaire
           sur plusieurs lignes */
        int main() {                                    // commentaire en fin de ligne
            debug /* au milieu d'une instruction */ 3;  // correct : affiche 3
        }
    ```
- L'instruction `debug`, qui affiche la valeur d'une expression lors de l'exécution sur la machine `msm` :
    - `debug 5;` et `debug(5);` affichent `5`
- La structure d'un programme : une suite de fonctions, dont la fonction `main`, qui est appelée au lancement du programme (cf. "[6. Fonctionnalité 5 : Les fonctions](#6-fonctionnalité-5--les-fonctions)") :
    ```c
        int main() {        // correct : le plus petit programme possible
        }
    ```
- L'arrêt de la compilation à la première erreur, avec un message qui indique la nature de l'erreur et, pour les erreurs lexicales et syntaxiques, sa ligne :
    ```c
        int main() {
            debug 1 @ 2;        // erreur : Unrecognized character: '@' at line 2
        }
    ```
- Toute combinaison des fonctionnalités ci-dessus fonctionne correctement (sauf si notifié dans la section "[1.2.2 Ce qui ne fonctionne pas](#122-ce-qui-ne-fonctionne-pas)")


#### 1.2.2 Ce qui ne fonctionne pas
- Seul le type `int` est supporté : les types `float`, `char` et `void`, les tableaux, les pointeurs et les chaînes de caractères ne sont pas reconnus :
    - `float b;` lève une erreur
- Aucune instruction ni variable ne peut être écrite en dehors d'une fonction (il n'y a pas de variables globales) :
    ```c
        int x;              // erreur : '(' attendue après x
        debug 5;            // erreur : 'int' attendu
        int main() { ... }
    ```
- L'absence de fonction `main` n'est pas détectée par le compilateur : c'est la machine `msm` qui refuse le programme (`undefined label <main>`)
- Les messages d'erreur sont des exceptions Java : ils sont affichés avec toute la pile d'appels Java, et certains n'indiquent pas la ligne de l'erreur (`Unknown symbol: c`, `Symbol already declared: b`)
- Les erreurs de syntaxe détectées par la méthode `accept()` (un token attendu, comme une parenthèse manquante) sont signalées comme des erreurs lexicales (`Lexical Error: Token 'RPAREN' expected ...`), car `accept()` se trouve dans la classe `LexicalAnalysis`
- Un commentaire `/*` qui n'est jamais fermé n'est pas signalé : il ignore toute la fin du fichier, et l'erreur obtenue ne parle pas du commentaire

### 1.3 Compilation, exécution et tests
Pour compiler notre projet, puis un fichier `test.c`, et enfin exécuter le résultat sur la machine virtuelle :
```bash
mvn compile                                                         # compilation du compilateur dans target/classes
java -cp target/classes popo.compilation.Main test.c > test.txt     # compilation de test.c en code msm
gcc msm/msm.c -o msm/msm                                            # compilation de la machine virtuelle (une seule fois)
./msm/msm test.txt                                                  # exécution
```

Chaque fonctionnalité décrite dans ce rapport est vérifiée par au moins un programme de test du dossier `tests_Claud/`, rangé par partie (`1_general`, `2_expressions`, ..., `6_fonctions`). En tête de chaque programme, on trouve la section du rapport qu'il vérifie et le résultat attendu. Pour lancer tous les tests, depuis la racine du projet :
```bash
java tests_Claud/RunTests.java
```
Les tests dont le nom contient `limite` vérifient les points des sections "Ce qui ne fonctionne pas" : ils testent le comportement actuel du compilateur, même quand il est incorrect.


## 2. Fonctionnalité 1 : Les expressions mathématiques
### 2.1. Etat d'avancement
Tous types d'expressions mathématiques avec les symboles suivants sont supportés par le compilateur :
- Opération arithmétique : `+`, `-`, `*`, `/` , `%`.
- Opération logique : `&&`, `||`, `!`.
- Comparaison : `==`, `!=`, `<`, `>`, `<=`, `>=`.
- Priorité des opérations : les parenthèses `(` et `)` sont supportées pour gérer la priorité des opérations.

#### 2.1.1. Ce qui fonctionne
- L'utilisation de toutes les valeurs possibles pour les expressions mathématiques : 
    - Les nombres entiers positifs et négatifs : `5`, `-10`, `0`.
    - Les variables locales déclarées et assignées : `a`, `b`, `c`.
- Les expressions arithmétiques simples :
    - `5 + 3;`
    - `2 * 4;`
    - `10 / 2;`
    - `7 % 3;`
- Les expressions arithmétiques combinées :
    - `5 + 3 * 2;`
    - `(5 + 3) * 2;`
    - `10 / (2 + 3);`
- L'enchaînement de plusieurs opérateurs unaires :
    - `- -5;` vaut `5`
    - `!!7;` vaut `1`
    - `5--3;` vaut `8`
    <!-- [Claude] Attention : en C, l'exemple "5 moins moins 3" écrit sans espace est une erreur de compilation. Le compilateur C lit les deux signes moins collés comme un seul token (la décrémentation), qui ne peut pas s'appliquer à 5. Chez nous, ce token n'existe pas, donc l'exemple est lu 5 - (-3). Ce n'est pas faux pour notre langage, mais c'est différent du C : mieux vaut le préciser, ou écrire les deux signes moins séparés par un espace. -->
- Les expressions logiques simples :
    - `1 && 0;`
    - `1 || 0;`
    - `!1;`
- Les expressions logiques combinées :
    - `1 && (0 || 1);`
    - `!(1 && 0);`
- Les expressions de comparaison simples :
    - `5 == 3;`
    - `5 != 3;`
    - `5 < 3;`
    - `5 > 3;`
    - `5 <= 3;`
    - `5 >= 3;`
- Le respect de la priorité et de l'associativité (de gauche à droite) des opérateurs, comme en C, même sans parenthèses :
    - `10 - 3 - 2;` vaut `5`
    - `100 / 10 / 2;` vaut `5`
    - `2 + 3 * 4 - 6 / 2;` vaut `11`
    - `1 || 0 && 0;` vaut `1` (le `&&` est prioritaire sur le `||`)
    - `1 + 2 == 3;` vaut `1`
- Les expressions de comparaison combinées :
    - `(5 + 3) == (2 * 4);`
    - `(5 + 3) != (2 * 4);`
    - `(5 + 3) < (2 * 4);`
    - `(5 + 3) > (2 * 4);`
    - `(5 + 3) <= (2 * 4);`
    - `(5 + 3) >= (2 * 4);`
- Les expressions combinées avec des opérateurs arithmétiques, logiques et de comparaison :
    - `(5 + 3) == (2 * 4) && (5 != 3);`
    - `(5 + 3) != (2 * 4) || (5 < 3);`
    - `!(5 + 3) < (2 * 4);`
- Toute combinaison des fonctionnalités ci-dessus fonctionne correctement (sauf si notifié dans la section "[2.1.2. Ce qui ne fonctionne pas](#212-ce-qui-ne-fonctionne-pas)") et renvoie les résultats attendus.

#### 2.1.2. Ce qui ne fonctionne pas
- Les opérateurs `&&` et `||` évaluent toujours leurs deux membres :
    - `(a = 0) && (b = 5);` assigne `5` à `b` quand même, chose qui ne devrait pas être permise
- Les divisions par zeros ne sont pas détectées car le calcul se fait à l'exécution de l'exécutable sur la machine virtuelle :
    - `1 / 0` , `1 / (5-5)`, ... sont accepté par le compilateur et font planter la machine virtuelle à l'exécution.
- Les constantes supérieures à `2147483647` font planter le compilateur
<!-- [Claude] Remarques sur cette section :
- "chose qui ne devrait pas être permise" : en C, cette instruction est permise, mais `b = 5` n'y est pas exécuté, car le membre droit d'un `&&` n'est évalué que si le membre gauche est vrai (évaluation paresseuse). Ce qui ne fonctionne pas chez nous, c'est que `b` reçoit quand même 5. Proposition : "assigne quand même `5` à `b`, alors qu'en C le membre droit ne serait pas évalué".
- Fautes : "Les divisions par zeros" devient "Les divisions par zéro", et "sont accepté" devient "sont acceptées".
-->

### 2.2. Difficultés rencontrées
Au niveau de la génération des tokens, le plus difficile était de différencier les opérateurs arithmétiques et logiques. En effet, certains symboles sont utilisés pour les deux types d'opérations, comme le symbole `!` qui peut être utilisé pour l'opération logique `!=` ou pour l'opération unaire `!` ou alors l'opération de soustraction `2-1` qu'il faut différencier du "moins unaire" `-1`. Il a fallu mettre en place une logique pour différencier ces deux cas.
<!-- [Claude] (Je te l'avais déjà signalé, je le remets au cas où.) Seule la différence entre `!` et `!=` est faite au niveau des tokens : LexicalAnalysis regarde le caractère suivant. Pour le moins, l'analyse lexicale produit le même token MINUS dans `2-1` et dans `-1` : c'est l'analyse syntaxique qui fait la différence (P() traite le moins unaire, EE() le moins binaire). -->

## 3. Fonctionnalité 2 : Les variables
### 3.1. Etat d'avancement
Ici, que ce soit le fonctionnement de la table des symboles, la création, le stockage, l'utilisation de la valeur et la destruction des noms des variables, tout fonctionne correctement, avec quelques exceptions notifiées dans la section `3.1.2`.
<!-- [Claude] Remarques sur ce paragraphe :
- "la destruction des valeurs" est inexact : seuls les noms sont détruits (SymbolTable.end() dépile la table du bloc). Les cases de la pile ne sont jamais libérées ni réutilisées, car SemanticAnalysis.nbVar n'est jamais décrémenté.
- Tous les exemples de cette partie doivent être écrits à l'intérieur d'un bloc { ... } : une déclaration en dehors de tout bloc fait planter le compilateur (j'ai ajouté ce point dans 3.1.2).
-->
<!-- [Claude] Le commentaire ci-dessus est maintenant obsolète : tu as corrigé "la destruction des noms", et depuis l'ajout des fonctions, un programme est écrit dans des fonctions, donc le second point ne s'applique plus. Tu peux supprimer les deux commentaires. -->

#### 3.1.1. Ce qui fonctionne
- La déclaration des variables de type `int` (*integer*) locales uniques et multiples :
    - `int a;`
    - `int b, c, d;`
- L'assignation des valeurs (positives ou négatives) aux variables locales :
    - `a = 5;`
    - `b = -10;`
    - `c = 0;`
- L'assignation de valeurs démesurément grandes aux variables locales :
    - `a = 2147483647;`
    - `b = -2147483646;`
- L'assignation d'une valeur à plusieurs variables en une seule ligne :
    - `a = b = c = 0 ;`
    - `d = e = f = 10 + 5;`
- L'utilisation des variables locales dans les expressions arithmétiques :
    - `a + b;`
    - `c * 2;`
- L'assignation des valeurs d'expressions arithmétiques aux variables locales : 
    - `a = 5 + 3;`
    - `b = a * 2;`
    - `c = (a + b) / 2;`
    - L'assignation de toute autre expression arithmétique supportée par le compilateur, par exemple :
        - `d = !(!( ((b + c) * 2) || (a == 0) && ((c % 4 - 33) >= 0) ));`
- L'utilisation d'une même variable locale dans sa propre assignation :
    - `a = a + 1;`
- L'assignation de valeurs à des variables locales dans des blocs imbriqués :
    ```c
        int a;
        {
            int b;
            a = 5;      // correct
            b = 10;     // correct
            {
                int c;
                a = 15; // correct
                b = 20; // correct
                c = 25; // correct
            }
        }
    ```
- La destruction des variables locales à la sortie du bloc dans lequel elles ont été déclarées :
    ```c
        int a , c;
        a = c = 0;      // correct
        {
            int b;
            a = 5;
            b = 10;
        }
        c = 2;          // correct
        c = c + a;      // correct
        c = a + b;      // erreur : b n'est plus accessible
    ```
- La conservation des valeurs des variables au cours du temps d'exécution du programme :
    ```c
        int a, b, c;
        a = 5;
        b = 10;
        c = a + b;          // correct : c vaut 15
        a = 20;
        {
            c = a + b;      // correct : c vaut 30
        }
        b = (c == 30);      // correct : b vaut 1 (true)
    ```
- L'impossibilité de déclaration d'une variable préexistante dans un  même bloc :
    ```c
        {
            int b; // correct
            int b; // erreur : b est déjà déclaré dans ce bloc
        }
    ```
- Le masquage d'une variable d'un bloc parent par une variable de même nom déclarée dans un bloc enfant, comme en C :
    ```c
        {
            int a;
            {
                int b; // correct
                int a; // compile sans erreur : masque le permier a
                int b; // erreur : b est déjà déclaré dans ce bloc
            }
        }
    ```
    <!-- [Claude] Faute : "le permier a" devient "le premier a". -->
- L'impossibilité de l'utilisation d'une variable non déclarée :
    ```c
        int a;
        {
            int b;
            a = 5; // correct
            b = 10; // correct
            c = 15; // erreur : c n'est pas déclaré
        }
    ```
- L'impossibilité d'assigner une valeur à autre chose qu'une variable :
    ```c
        int a;
        a = 1;          // correct
        5 = a;          // erreur : 5 n'est pas une variable
        a + 1 = 5;      // erreur : a + 1 n'est pas une variable
    ```
- La réutilisation d'un même nom de variable dans deux blocs frères :
    ```c
        {
            int a;
            a = 1;      // correct
        }
        {
            int a;      // correct : le premier a a été détruit à la sortie de son bloc
            a = 2;      // correct
        }
    ```
- Toute combinaison des fonctionnalités ci-dessus fonctionne correctement (sauf si notifié dans la section "[3.1.2. Ce qui ne fonctionne pas](#312-ce-qui-ne-fonctionne-pas)").


#### 3.1.2. Ce qui ne fonctionne pas
- Déclarer une variable tout en leur assignant une valeur sur la même ligne :
    - `int a = 5;` n'est pas supporté par le compilateur
- Déclarer une variable en dehors de tout bloc : la table des symboles est vide tant qu'aucun bloc n'a été ouvert, et le compilateur plante (`NoSuchElementException`). Le programme doit donc toujours être écrit dans un bloc `{ ... }` :
    ```c
        int a;          // erreur : aucun bloc ouvert
        {
            int b;      // correct
        }
    ```
    <!-- [Claude] ERREUR : ce point n'est plus vrai depuis l'ajout des fonctions. Le Main ouvre maintenant une portée globale (SymbolTable.begin()), et un programme est une suite de fonctions : "int a;" en dehors d'une fonction est lu comme le début d'une fonction, et lève "Token 'LPAREN' expected, but 'SEMI' found" (test 3_20). Il n'y a plus de NoSuchElementException. Proposition : "Déclarer une variable en dehors d'une fonction (variable globale) n'est pas supporté : `int a;` en dehors d'une fonction lève une erreur".
    Au passage, dans le point précédent : "tout en leur assignant" devient "tout en lui assignant".
    -->
- Les constantes supérieures à `2147483647` et inferieur à `-2147483646` font planter le compilateur (`NumberFormatException`) au lieu de lever une erreur propre :
    - `a = 2147483648;`
    - `a = -2147483648;`
    <!-- [Claude] Erreur : -2147483647 est accepté (test 3_03), seul -2147483648 plante. Il faut écrire "inférieures à `-2147483647`" (avec un accent à "inférieures"). -->

- L'utilisation d'une variable n'ayant pas de valeur assignée n'est pas détectée : sa valeur est alors indéterminée (ce qui restait dans sa case de la pile)
    ```c
        int a;
        int b;
        b = a; // compile sans erreur ce qui devrait être illégal.
    ```
- Les opérateurs spéciaux `+=`,`-=`,`*=`,`/=`,`%=`,`++`,`--`, et tout autres opérateurs du genres ne sont pas supportés par notre compilateur.

### 3.2. Difficultés rencontrées
La partie variables a été l'une des fonctionnalités les plus difficiles à implémenter. En effet, comprendre le fonctionnement de la table des symboles et comment gérer la suppression des variables locales à la sortie du bon bloc a été un défi.


## 4. Fonctionnalité 3 : Les conditionnelles 
### 4.1. Etat d'avancement
Notre compilateur est capable de détecter et de comprendre les blocs conditionnels. Les fonctionnalités suivantes marchent sans erreur dans notre projet :
- La détection du token `IF`, ainsi que de l'expression logique et du bloc qui le suivent
- L'entrée ou non dans ce bloc selon la valeur de l'expression logique
- La sortie de ce bloc
- La détection du token `ELSE` et du bloc qui le suit

#### 4.1.1 Ce qui fonctionne
- La détection de la Règle `Block(IF) = Token(IF) '(' Expression ')' Instruction`, pour toutes expressions arithmétiques et instructions valide :
    ```c
        {
            ...
            int a , b;
            a = b = 0;
            if () a = b;                         // erreur : expression manquante
            if a == b                            // erreur : parenthèse manquante
            if (a == b a = b;                    // erreur : parenthèse manquante
            if a == b) a = b;                    // erreur : parenthèse manquante
            if (a == b) a = b ;                  // correct
            if (a == b) { a = b ; b = a ; }      // correct
            ...
        }
    ```
- La détection de la Règle `Block(IF) + Token(ELSE) Instruction`, pour tout `Block(IF)` et toute instruction valide :
    ```c
        {
            ...
            int a , b;
            a = b = 0;
            else ...;                                                  // erreur : pas de bloc if précédants le else 
            if (a == b) { a = b ; b = a ;} else a = b + 1 ;            // correct
            if (a == b) { a = b ; b = a ;} else {a = b + 1 ; b = a ;}  // correct
            {
                if (a == b) { a = b ; b = a ;} 
                else {a = b + 1 ; b = a ;}                             // correct 
            }
            ...
        }
    ```
    <!-- [Claude] Fautes dans les deux premiers points : "pas de bloc if précédants le else" devient "pas de bloc if précédant le else", et "toutes expressions arithmétiques et instructions valide" devient "toutes expressions arithmétiques et instructions valides". -->
- L'imbrication successive de conditionnelles :
    ```c
        if (a == b)  // correct
        {
            if (a == b) 
            {
                if (!a == b){ ... }
                else { ... }
                a = b ; 
                b = a ;
            } 
            else {a = b + 1 ; b = a ;} 
        }
        else a = 3 ;
    ```
- Les chaînes de `else if` :
    ```c
        x = 5;
        if (x == 1) { ... }
        else if (x == 2) { ... }
        else if (x == 5) { ... }        // correct : seul ce bloc est exécuté
        else { ... }
    ```
- Le rattachement du `else` au `if` le plus proche, comme en C :
    ```c
        a = 1;
        if (a == 1)
            if (a == 2) debug 10;
            else debug 20;              // correct : affiche 20
    ```
- L'utilisation de toute expression supportée comme condition, toute valeur non nulle étant considérée comme vraie :
    ```c
        if (x > 0 && y > 0) ...         // correct
        if (!(x == 0)) ...              // correct
        if (-7) ...                     // correct : la condition est vraie
        if (0) ... else ...             // correct : on passe dans le else
        if (x = 0) ... else ...         // correct : on passe dans le else, et x vaut 0
    ```
- L'instruction vide `;`, par exemple comme instruction d'une conditionnelle :
    ```c
        if (a == 1) ;                   // correct : ne fait rien
        if (a == 2) ; else debug 2;     // correct : affiche 2
        ;;                              // correct : deux instructions vides
    ```
- Toute combinaison des fonctionnalités ci-dessus fonctionne correctement (sauf si notifié dans la section "[4.1.2. Ce qui ne fonctionne pas](#412-ce-qui-ne-fonctionne-pas)")

#### 4.1.2 Ce qui ne fonctionne pas
- `else int i ;` est accepté par notre compilateur, mais ce n'est pas du C valide : en C, une déclaration n'est pas une instruction, il faudrait écrire "else { int i ; }". Chez nous, i est déclaré dans le bloc qui contient le if et reste utilisable après celui-ci :
    ```c
        {
            int a = 0
            if (a == 1){}
            else int i ;    // compile sans erreur alors qu'en C cela ne devrait pas être légal
        }
    ```
    <!-- [Claude] Erreur dans l'exemple : "int a = 0" n'est pas supporté (cf. 3.1.2) et il manque le ";". Il faudrait écrire "int a;" puis "a = 0;". -->

### 4.2. Difficultés rencontrées
La principale difficulté a été la gestion du `else` qui est facultatif, il donc a fallu le traiter comme un troisième fils facultatif du nœud `COND`, et faire attention au cas du "else pendant" (`if (a) if (b) ... else ...`), où le `else` doit se rattacher au `if` le plus proche, comme en C.
<!-- [Claude] Faute : "il donc a fallu" devient "il a donc fallu". -->


## 5. Fonctionnalité 4 : Les boucles
### 5.1. Etat d'avancement
Notre compilateur est capable de détecter et de comprendre les trois types de boucles du C : `while`, `do ... while` et `for`. Les fonctionnalités suivantes marchent dans notre projet (sauf exceptions notifiées dans la section "[5.1.2. Ce qui ne fonctionne pas](#512-ce-qui-ne-fonctionne-pas)") :
- La détection des tokens `WHILE`, `DO` et `FOR`, ainsi que des expressions et de l'instruction (ou du bloc) qui les suivent
- La répétition de l'instruction tant que l'expression est vraie, avec un test avant chaque tour pour le `while` et le `for`, et après le premier tour pour le `do ... while`
- La sortie de la boucle dès que l'expression est fausse

#### 5.1.1 Ce qui fonctionne
- La détection de la Règle `Block(WHILE) = Token(WHILE) '(' Expression ')' Instruction`, pour toute expression et instruction valide :
    ```c
        {
            ...
            int x;
            x = 0;
            while () x = x + 1;                        // erreur : expression manquante
            while x < 3                                // erreur : parenthèse manquante
            while (x < 3 x = x + 1;                    // erreur : parenthèse manquante
            while x < 3) x = x + 1;                    // erreur : parenthèse manquante
            while (x < 3) x = x + 1 ;                  // correct
            while (x < 6) { debug x ; x = x + 1 ; }    // correct
            while (x > 6) { debug x ; }                // correct : condition fausse dès le départ, le corps n'est jamais exécuté
            ...
        }
    ```
- La détection de la Règle `Block(DO) = Token(DO) Instruction Token(WHILE) '(' Expression ')' ';'`, pour toute expression et instruction valide :
    ```c
        {
            ...
            int x;
            x = 10;
            do x = x + 1; while (x < 5)                // erreur : point-virgule manquant
            do { x = x + 1 ; } (x < 5);                // erreur : while manquant
            do { x = x + 1 ; } while (x < 5);          // correct : le corps est exécuté une fois, x vaut 11
            ...
        }
    ```
- La détection de la Règle `Block(FOR) = Token(FOR) '(' Expression ';' Expression ';' Expression ')' Instruction`, pour toutes expressions et instruction valides :
    ```c
        {
            ...
            int x, s;
            s = 0;
            for (x = 0, x < 3, x = x + 1) s = s + x;        // erreur : ';' attendus
            for (x = 1; x <= 3; x = x + 1) s = s + x ;      // correct : s vaut 6
            for (x = 0; x < 5; x = x + 1) { debug x ; }     // correct : affiche 0 1 2 3 4
            for (x = 9; x < 5; x = x + 1) { debug x ; }     // correct : le corps n'est jamais exécuté
            ...
        }
    ```
- La déclaration de variables locales dans le corps d'une boucle :
    ```c
        while (x < 3) {
            int t;              // correct
            t = x * 2;
            x = x + 1;
        }
    ```
- L'enchaînement de plusieurs boucles, de tous types, les unes à la suite des autres :
    ```c
        while (x < 3) x = x + 1;                    // correct
        for (x = 0; x < 4; x = x + 1) s = s + x;    // correct
        do { s = s - 1 ; } while (s > 10);          // correct
    ```
- L'imbrication de boucles dans des conditionnelles, et de conditionnelles dans des boucles :
    ```c
        if (x == 0) {
            while (x < 3) x = x + 1;        // correct
        }
        while (x < 4) {
            if (x % 2 == 0) debug x;        // correct
            else debug -x;
            x = x + 1;
        }
    ```
- Un grand nombre de tours de boucle avec le `while` (testé jusqu'à 100 000 tours)
- Un grand nombre de tours de boucle avec le `for` (testé jusqu'à 100 000 tours)
- L'imbrication de boucles, quel que soit leur type :
    ```c
        n = 0;
        for (i = 0; i < 3; i = i + 1) {
            j = 0;
            while (j < 4) {
                k = 0;
                do { n = n + 1 ; k = k + 1 ; } while (k < 5);
                j = j + 1;
            }
        }
        debug n;                            // correct : affiche 60
    ```
- Toute combinaison des fonctionnalités ci-dessus fonctionne correctement (sauf si notifié dans la section "[5.1.2. Ce qui ne fonctionne pas](#512-ce-qui-ne-fonctionne-pas)")

#### 5.1.2 Ce qui ne fonctionne pas
<!-- [Claude] ERREUR : les trois premiers points ci-dessous ne sont plus vrais. Ils ont été corrigés dans le code actuel (branche main) :
- boucles imbriquées : CodeGenerator utilise maintenant deux compteurs (nbLabelLoop et nbBreak), et les étiquettes .loopN / .loopendN sont uniques (tests 5_22, 5_23 et 5_24) ;
- do ... while : l'arbre est maintenant LOOP(corps, COND(!e, BREAK)), et le corps n'est exécuté qu'une fois par test (test 5_25) ;
- for : l'initialisation et l'incrémentation sont entourées d'un DROP, et 100 000 tours fonctionnent (test 5_26).
Il faut supprimer ces trois points. J'ai ajouté l'imbrication et les 100 000 tours du for dans 5.1.1. -->
- L'imbrication de boucles, quel que soit leur type : les deux boucles reçoivent les mêmes étiquettes `.b0` et `.e0`, et la machine msm refuse le programme (`error: invalid label`) :
    ```c
        while (i < 2) {
            j = 0;
            while (j < 2) j = j + 1;        // erreur à l'exécution : invalid label
            i = i + 1;
        }
    ```
- Le `do ... while` exécute deux fois son corps à chaque fois que la condition est vraie, car le corps est généré à la fois avant le test et dans la branche "vraie" du nœud `COND`. Le résultat n'est donc correct que si la condition est fausse dès le premier test :
    ```c
        x = 0;
        do { x = x + 1 ; debug x ; } while (x < 4);   // affiche 1 2 3 4 5 au lieu de 1 2 3 4
    ```
- Le `for` laisse sur la pile la valeur de son initialisation, puis celle de son incrémentation à chaque tour, car ce sont des expressions qui ne sont pas suivies d'un `drop`. Au-delà d'environ 65 000 tours, la pile de la machine msm déborde et le programme donne un résultat faux, alors que la même boucle écrite avec un `while` fonctionne :
    ```c
        n = 0;
        for (x = 0; x < 100000; x = x + 1) n = n + 1;
        debug n;                                        // n'affiche pas 100000
    ```
- Les mots-clés `break` et `continue` sont reconnus par l'analyse lexicale, mais pas encore par l'analyse syntaxique :
    - `break;` et `continue;` lèvent une erreur
- Les trois expressions du `for` sont obligatoires, et on ne peut pas y déclarer de variable :
    - `for (;;) ...` n'est pas supporté
    - `for (int i = 0; i < 3; i = i + 1) ...` n'est pas supporté

### 5.2. Difficultés rencontrées
TO DO : Reprendre ce paragraphe
<!-- [Claude] Les paragraphes ci-dessous remplacent le TO DO : tu peux supprimer la ligne "TO DO : Reprendre ce paragraphe". -->

Pour les boucles, nous avons choisi de transformer les trois types de boucles en une même structure, dès l'analyse syntaxique : un nœud `LOOP` qui contient un nœud `COND`, dont la branche `else` est un nœud `BREAK`. Cela nous permet de réutiliser le code des conditionnelles, et de n'avoir qu'un seul cas à gérer lors de la génération de code. La traduction de chaque boucle vers cette structure n'a cependant pas été évidente :
- pour le `do ... while`, le corps doit être exécuté une première fois avant le test : il est donc placé avant le `COND`, qui teste `!e` et sort de la boucle si la condition est fausse ;
- pour le `for`, l'initialisation est placée avant la boucle, et l'incrémentation à la fin du corps. Comme ce sont des expressions, leur valeur reste sur la pile : il a fallu les entourer d'un nœud `DROP` pour ne pas saturer la pile de la machine.

La gestion des étiquettes de début (`.loopN`) et de fin (`.loopendN`) de chaque boucle a aussi été une difficulté : chaque boucle doit avoir un numéro unique, et chaque `BREAK` doit sauter à la fin de la boucle qui le contient. Pour que les boucles imbriquées fonctionnent, il a fallu séparer le compteur de boucles (`nbLabelLoop`), qui ne fait qu'augmenter, du numéro de la boucle courante (`nbBreak`), qui est sauvegardé puis restauré autour de chaque boucle.


## 6. Fonctionnalité 5 : Les fonctions
### 6.1. Etat d'avancement
Notre compilateur est capable de détecter et de comprendre la déclaration et l'appel de fonctions. Un programme est une suite de fonctions, dont l'une doit s'appeler `main` : c'est elle qui est appelée au lancement du programme. Les fonctionnalités suivantes marchent dans notre projet (sauf exceptions notifiées dans la section "[6.1.2. Ce qui ne fonctionne pas](#612-ce-qui-ne-fonctionne-pas)") :
- La détection de la déclaration d'une fonction : son type de retour `int`, son nom, ses paramètres et son corps
- L'appel d'une fonction dans une expression, avec ses arguments
- Le retour d'une valeur avec `return`
- La création, à chaque appel, d'une zone de la pile propre à cet appel, qui contient ses paramètres et ses variables locales

#### 6.1.1 Ce qui fonctionne
- La détection de la Règle `Fonction = Token(INT) Token(IDENT) '(' Paramètres ')' Instruction`, avec `Paramètres = [ Token(INT) Token(IDENT) { ',' Token(INT) Token(IDENT) } ]` :
    ```c
        int zero() { return 0; }                        // correct : sans paramètre
        int identite(int a) { return a; }               // correct : un paramètre
        int somme(int a, int b) { return a + b; }       // correct : plusieurs paramètres
        int f(int a int b) { ... }                      // erreur : ',' ou ')' attendu
        int f(int a, int a) { ... }                     // erreur : a est déjà déclaré
        int g() { ... }
        int g() { ... }                                 // erreur : g est déjà déclarée
    ```
- La détection de la Règle `Appel = Token(IDENT) '(' [ Expression { ',' Expression } ] ')'`, à l'intérieur de n'importe quelle expression :
    ```c
        debug somme(2, 3);                              // correct : affiche 5
        debug add(add(1, 2), add(3, add(4, 5)));        // correct : affiche 15
        debug add(1, 2) * 10 + 1;                       // correct : affiche 31
        afficher(4);                                    // correct : la valeur de retour est ignorée
    ```
- La détection de la Règle `Return = Token(RETURN) Expression ';'`, à n'importe quel endroit de la fonction (bloc, conditionnelle, boucle) :
    ```c
        int f(int n) {
            int i;
            i = 0;
            while (1) {
                if (i == n) return i * 10;      // correct : quitte la boucle et la fonction
                i = i + 1;
            }
        }
    ```
- Une fonction qui se termine sans `return` renvoie `0`
- La déclaration de variables locales dans une fonction, en plus de ses paramètres (y compris dans des blocs imbriqués) :
    ```c
        int carre_plus_un(int n) {
            int r;                      // correct
            r = n * n;
            r = r + 1;
            return r;                   // carre_plus_un(4) vaut 17
        }
    ```
- Le passage des arguments par valeur :
    ```c
        int f(int a) { a = a * 2; return a; }
        ...
        x = 5;
        debug f(x);         // correct : affiche 10
        debug x;            // correct : affiche 5, x n'a pas été modifié par f
    ```
- Chaque appel possède ses propres variables, et une fonction ne voit pas les variables des autres fonctions :
    ```c
        int f() { return x; }               // erreur : x n'est pas déclaré dans f
        int main() { int x; x = 1; debug f(); }
    ```
- L'appel d'une fonction déclarée plus haut dans le fichier, et la récursivité :
    ```c
        int fact(int n) {
            if (n <= 1) return 1;
            return n * fact(n - 1);             // correct : fact(10) vaut 3628800
        }
        int fib(int n) {
            if (n < 2) return n;
            return fib(n - 1) + fib(n - 2);     // correct : fib(10) vaut 55
        }
    ```
- L'impossibilité d'utiliser une variable comme une fonction, ou une fonction comme une variable :
    ```c
        int f() { return 1; }
        int main() {
            int a;
            a();            // erreur : a n'est pas une fonction
            f = 3;          // erreur : on ne peut pas assigner une valeur à une fonction
            debug f;        // erreur : f n'est pas une variable
        }
    ```
- Toute combinaison des fonctionnalités ci-dessus, avec celles des parties précédentes, fonctionne correctement (sauf si notifié dans la section "[6.1.2. Ce qui ne fonctionne pas](#612-ce-qui-ne-fonctionne-pas)")

#### 6.1.2 Ce qui ne fonctionne pas
- On ne peut appeler que les fonctions déclarées plus haut dans le fichier, car il n'y a pas de prototypes :
    ```c
        int main() { debug g(2); }      // erreur : g n'est pas encore déclarée
        int g(int a) { return a; }
    ```
    - `int f();` n'est pas un prototype, mais une fonction au corps vide (qui renvoie `0`) : une définition de `f` plus bas dans le fichier est alors refusée, car `f` est déjà déclarée
- Le nombre d'arguments n'est pas vérifié lors d'un appel :
    ```c
        int f(int a, int b) { ... }
        f(1);               // compile sans erreur : b a une valeur indéterminée
        f(1, 2, 3);         // compile sans erreur : les arguments en trop occupent les cases des variables locales
    ```
- Une variable locale peut porter le même nom qu'un paramètre (c'est refusé en C), et elle masque alors ce paramètre :
    - `int f(int a) { int a; ... }` compile sans erreur
- Le corps d'une fonction peut être une instruction sans accolades (c'est refusé en C) :
    - `int f(int a) return a + 1;` compile sans erreur
- L'étiquette `msm` d'une fonction est son nom : une fonction nommée `start`, `loop0`, `loopend0`, `ifend0` ou `skipelse0` (ou avec un autre numéro) a la même étiquette que le point d'entrée du programme ou qu'une étiquette générée pour une boucle ou une conditionnelle, et la machine `msm` refuse le programme (`invalid label`)
- Seul le type de retour `int` est supporté : pas de fonction `void`, ni de `return;` sans valeur
- Si `main` déclare des paramètres, ils prennent une valeur indéterminée, sans erreur, car `main` est toujours appelée sans argument
- Le message d'erreur obtenu quand on appelle une variable ne donne ni son nom ni la ligne de l'erreur : `'null' is not a function, at line: 0`

### 6.2. Difficultés rencontrées
La principale difficulté a été de comprendre le fonctionnement des appels de fonction sur la machine `msm`. L'appelant réserve d'abord deux cases avec `prep` (pour l'adresse de retour et l'ancienne base de la pile), empile les arguments, puis appelle la fonction avec `call n` : la base de la pile (`bp`) est alors placée juste au-dessus des arguments. Dans la fonction, les paramètres sont donc les premières variables (`get 0`, `get 1`, ...), et les variables locales viennent juste après. Il a fallu ne réserver avec `resn` que la place des variables locales, et pas celle des paramètres, qui sont déjà sur la pile.

Il a aussi fallu repenser la gestion des variables : chaque fonction a sa propre numérotation des variables, qui repart de 0 (`nbVar` est remis à zéro au début de chaque fonction), et sa propre portée, dans laquelle les variables des autres fonctions ne sont pas visibles. Les fonctions, elles, sont déclarées dans une portée globale, ouverte par le `Main` avant la lecture du fichier.

Enfin, le `return` peut se trouver n'importe où dans la fonction, y compris au milieu d'une boucle. L'instruction `ret` de `msm` remet la pile dans l'état où elle était avant l'appel, ce qui nous permet de quitter la fonction sans nous soucier de ce qui reste sur la pile. Pour une fonction qui se termine sans `return`, nous ajoutons `push 0` puis `ret` à la fin de son code : elle renvoie donc `0`.

