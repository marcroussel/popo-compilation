# Rapport de Projet : Compilation

## Sommaire
- [Introduction](#introduction)

- [1. Organisation générale du projet](#1-organisation-générale-du-projet)

- [2. Fonctionnalité 1 : Les expressions mathématiques](#2-fonctionnalité-1--les-expressions-mathématiques)
    - [2.1. Etat d'avancement](#21-etat-davancement)
        - [2.1.1. Ce qui fonctionne](#211-ce-qui-fonctionne)
        - [2.1.2. Ce qui ne fonctionne pas](#212-ce-qui-ne-fonctionne-pas)
    - [2.2. Difficultés rencontrées](#22-difficultés-rencontrés)

- [3. Fonctionnalité 2 : Les variables](#3-fonctionnalité-2--les-variables)
    - [3.1. Etat d'avancement](#31-etat-davancement)
        - [3.1.1. Ce qui fonctionne](#311-ce-qui-fonctionne)
        - [3.1.2. Ce qui ne fonctionne pas](#312-ce-qui-ne-fonctionne-pas)
    - [3.2. Difficultés rencontrées](#32-difficultés-rencontrés)

- [4. Fonctionnalité 3 : Les conditionnelles](#4-fonctionnalité-3--les-conditionnelles)
    - [4.1 Etat d'avancement](#41-etat-davancement)
        - [4.1.1. Ce qui fonctionne](#411-ce-qui-fonctionne)
        - [4.1.2. Ce qui ne fonctionne pas](#412-ce-qui-ne-fonctionne-pas)
    - [4.2. Difficultés rencontrées](#42-difficultés-rencontrés)
- [5. Fonctionnalité 4 : Les boucles](#5-fonctionnalité-4--les-boucles)
    - [5.1 Etat d'avancement](#51-etat-davancement)
        - [5.1.1. Ce qui fonctionne](#511-ce-qui-fonctionne)
        - [5.1.2. Ce qui ne fonctionne pas](#512-ce-qui-ne-fonctionne-pas)
    - [5.2. Difficultés rencontrées](#52-difficultés-rencontrés)
- [6. Fonctionnalité 5 : Les fonctions](#6-fonctionnalité-5--les-fonctions)
    - [6.1 Etat d'avancement](#61-etat-davancement)
        - [6.1.1. Ce qui fonctionne](#611-ce-qui-fonctionne)
        - [6.1.2. Ce qui ne fonctionne pas](#612-ce-qui-ne-fonctionne-pas)
    - [6.2. Difficultés rencontrées](#62-difficultés-rencontrés)

## Introduction

## 1. Organisation générale du projet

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
- Le symbole `!` est aussi déclaré comme opérateur binaire dans la table des opérateurs (`ValidNode.OP`, priorité 3) :
    - `5 ! 3;` est accepté au lieu de lever une erreur
- Les constantes supérieures à `2147483647` font planter le compilateur

### 2.2. Difficultés rencontrées
Au niveau de la génération des tokens, le plus difficile était de différencier les opérateurs arithmétiques et logiques. En effet, certains symboles sont utilisés pour les deux types d'opérations, comme le symbole `!` qui peut être utilisé pour l'opération logique `!=` ou pour l'opération unaire `!` ou alors l'opération de soustraction `2-1` qu'il faut différencier du "moins unaire" `-1`. Il a fallu mettre en place une logique pour différencier ces deux cas.

## 3. Fonctionnalité 2 : Les variables
### 3.1. Etat d'avancement
Ici, que ce soit le fonctionnement de la table des symboles, la création, le stockage, l'utilisation de la valeur et la destruction des noms des variables, tout fonctionne correctement, avec quelques exceptions notifiées dans la section `3.1.2`.
<!-- [Claude] Remarques sur ce paragraphe :
- "la destruction des valeurs" est inexact : seuls les noms sont détruits (SymbolTable.end() dépile la table du bloc). Les cases de la pile ne sont jamais libérées ni réutilisées, car SemanticAnalysis.nbVar n'est jamais décrémenté.
- Tous les exemples de cette partie doivent être écrits à l'intérieur d'un bloc { ... } : une déclaration en dehors de tout bloc fait planter le compilateur (j'ai ajouté ce point dans 3.1.2).
-->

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
            int a; // erreur : a est déjà déclaré dans le bloc parent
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
    <!-- [Claude] ERREUR partielle : le second "int b;" est bien refusé (SymbolException "Symbol already declared"), mais le "int a;" est ACCEPTÉ. SymbolTable.declare() ne cherche que dans la table du bloc courant (symbolTableStack.getLast()) : le a du bloc enfant masque celui du bloc parent, comme en C (test 3_15 : il affiche 2 puis 1). Il faudrait donc :
    - remplacer ce point par "L'impossibilité de déclarer deux fois une même variable dans un même bloc" (sans la ligne int a;)
    - et ajouter "Le masquage d'une variable d'un bloc parent par une variable de même nom déclarée dans un bloc enfant, comme en C"
    -->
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
- Les constantes supérieures à `2147483647` (le plus grand `int` en Java) font planter le compilateur (`NumberFormatException`) au lieu de lever une erreur propre :
    - `a = 2147483648;`
    - `a = -2147483648;` (le nombre `2147483648` est lu avant que le moins unaire ne soit appliqué)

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
- La détection de la Règle `Block(IF) + Token(ELSE) Instruction`, pour tout bloc `IF` et toute instruction valide :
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
- L'instruction vide `;` n'est pas supportée (elle est valide en C) :
    - `if (a == 1) ;` lève une erreur
- Comme `&&` et `||` évaluent toujours leurs membres, une condition qui protège un calcul ne le protège pas :
    - `if (b != 0 && a / b > 1) ...` fait planter la machine msm (division par zéro) quand `b` vaut `0`

### 4.2. Difficultés rencontrées
La principale difficulté a été la gestion du `else` qui est facultatif, il donc a fallu le traiter comme un troisième fils facultatif du nœud `COND`, et faire attention au cas du "else pendant" (`if (a) if (b) ... else ...`), où le `else` doit se rattacher au `if` le plus proche, comme en C.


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
- Toute combinaison des fonctionnalités ci-dessus fonctionne correctement (sauf si notifié dans la section "[5.1.2. Ce qui ne fonctionne pas](#512-ce-qui-ne-fonctionne-pas)")

#### 5.1.2 Ce qui ne fonctionne pas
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


## 6. Fonctionnalité 5 : Les fonctions
### 6.1. Etat d'avancement

#### 6.1.1 Ce qui fonctionne

#### 6.1.2 Ce qui ne fonctionne pas

### 6.2. Difficultés rencontrées

