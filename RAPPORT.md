# Rapport de Projet : Compilation

## Sommaire
- [Introduction](#introduction)

- [1. Organisation générale du projet](#1-organisation-générale-du-projet)

- [2. Fonctionnalité 1 : Les expressions mathématiques](#2-fonctionnalité-1--les-expressions-mathématiques)
    - [2.1. Etat d'avancement](#21-etat-davancement)
        - [2.1.1. Ce qui fonctionne](#211-ce-qui-fonctionne)
        - [2.1.2. Ce qui ne fonctionne pas](#212-ce-qui-ne-fonctionne-pas)
    - [2.2. Difficultés rencontrés](#22-difficultés-rencontrés)

- [3. Fonctionnalité 2 : Les variables](#3-fonctionnalité-2--les-variables)
    - [3.1. Etat d'avancement](#31-etat-davancement)
        - [3.1.1. Ce qui fonctionne](#311-ce-qui-fonctionne)
        - [3.1.2. Ce qui ne fonctionne pas](#312-ce-qui-ne-fonctionne-pas)
    - [3.2. Difficultés rencontrés](#32-difficultés-rencontrés)

- [4. Fonctionnalité 3 : Les conditionnelles](#4-fonctionnalité-3--les-conditionnelles)
    - [4.1 Etat d'avancement](#41-etat-davancement)
        - [4.1.1. Ce qui fonctionne](#411-ce-qui-fonctionne)
        - [4.1.2. Ce qui ne fonctionne pas](#412-ce-qui-ne-fonctionne-pas)
    - [4.2. Difficultés rencontrés](#42-difficultés-rencontrés)
- [5. Fonctionnalité 4 : Les boucles](#5-fonctionnalité-4--les-boucles)
    - [5.1 Etat d'avancement](#51-etat-davancement)
        - [5.1.1. Ce qui fonctionne](#511-ce-qui-fonctionne)
        - [5.1.2. Ce qui ne fonctionne pas](#512-ce-qui-ne-fonctionne-pas)
    - [5.2. Difficultés rencontrés](#52-difficultés-rencontrés)
- [6. Fonctionnalité 5 : Les fonctions](#6-fonctionnalité-5--les-fonctions)
    - [6.1 Etat d'avancement](#61-etat-davancement)
        - [6.1.1. Ce qui fonctionne](#611-ce-qui-fonctionne)
        - [6.1.2. Ce qui ne fonctionne pas](#612-ce-qui-ne-fonctionne-pas)
    - [6.2. Difficultés rencontrés](#62-difficultés-rencontrés)

## Introduction

## 1. Organisation générale du projet

## 2. Fonctionnalité 1 : Les expressions mathématiques
### 2.1. Etat d'avancement
Tout types d'expressions mathématiques avec les symboles suivants sont supportés par le compilateur :
- Opération arithmétique : `+`, `-`, `*`, `/` , `%`.
- Opération logique : `&&`, `||`, `!`.
- Comparaison : `==`, `!=`, `<`, `>`, `<=`, `>=`.
- Priorité des opérations : les parenthèses `(` et `)` sont supportées pour gérer la priorité des opérations.

#### 2.1.1. Ce qui fonctionne :
- Lutilisation de toutes les valeurs possibles pour les expressions mathématiques : 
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
Auccuns problèmes détectés pour cette fonctionnalité.

### 2.2. Difficultés rencontrés
Au niveau de la génération des tokens, le plus difficile était de différencier les opérateurs arithmétiques et logiques. En effet, certains symboles sont utilisés pour les deux types d'opérations, comme le symbole `!` qui peut être utilisé pour l'opération logique `!=` ou pour l'opération binaire `!` ou alors l'opération de soustraction `2-1` qu'il faut différencier du "moins unaire" `-1`. Il a fallu mettre en place une logique pour différencier ces deux cas.



## 3. Fonctionnalité 2 : Les variables
### 3.1. Etat d'avancement
Ici, que ce soit le fonctionnement de la table des symbole, la création, le stokage, l'utilisation de la valeur et la destruction des valeurs et des noms des variables, tout fonctionne correctement, avec quelques exceptions notifiées dans la section.

#### 3.1.1. Ce qui fonctionne
- La déclaration des variables de type `int` (*integer*) locales uniques et multiples :
    - `int a;`
    - `int b, c, d;`
- L'assignation des valeurs (positives ou négatives) aux variables locales :
    - `a = 5;`
    - `b = -10;`
    - `c = 0;`
- L'assignation de valeurs démesurément grandes aux variables locales :
    - `a = 1000000000;`
    - `b = -1000000000;`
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
- La concervation des valeurs des variables au cours du temps d'exécution du programme :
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
- L'impossibilité de l'utilisation d'une variable n'ayant pas de valeur assignée :
    ```c
        int a;
        int b;
        b = a; // erreur : a n'a pas de valeur assignée
    ```
- L'impossibilité de déclaration d'une variable préexistante dans un bloc parent :
    ```c
        int a;
        {
            int b; // correct
            int a; // erreur : a est déjà déclaré dans le bloc parent
            int b; // erreur : b est déjà déclaré dans ce bloc
        }
    ```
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
- Toute combinaison des fonctionnalités ci-dessus fonctionne correctement (sauf si notifié dans la section "[3.1.2. Ce qui ne fonctionne pas](#312-ce-qui-ne-fonctionne-pas)").


#### 3.1.2. Ce qui ne fonctionne pas
- Déclarer une variable tout en leur assignant une valeur sur la même ligne :
    - `int a = 5;` n'est pas supporté par le compilateur

### 3.2. Difficultés rencontrés
La partie variables a été l'une des fonctionnalités les plus difficiles à implémenter. En effet, comprendre le fonctionnement de la table des symboles et comment gérer la suppression des variables locales à la sortie du bon bloc a été un défi.


## 4. Fonctionnalité 3 : Les conditionnelles 
### 4.1. Etat d'avancement
Notre compilateur est capable de détecter et de comprendre les blocs conditionnels. Les fonctionnalités suivantes marchent sans erreur dans notre projet :
- La détection du token `IF`, ainsi que de l'expression logique et du bloc qui le suivent
- L'entrée ou non dans ce bloc selon la valeur de l'expression logique
- La sortie de ce bloc
- La détection du token `ELSE` et du bloc qui le suit

#### 4.1.1 Ce qui fonctionne
- La detection de la RegExp `Bock(IF) = Token(IF) '(' Exppression ')' Instruction`, pour toutes expressions arithmetiques et instructions valide :
    ```c
        {
            ...
            int a , b;
            a = b = 0;
            if () a = b;                         // erreur : expression manquante
            if a == b                            // erreur : parentèse manquante
            if (a == b a = b;                    // erreur : parentèse manquante
            if a == b) a = b;                    // erreur : parentèse manquante
            if (a == b) a = b ;                  // correct
            if (a == b) { a = b ; b = a ; }      // correct
            ...
        }
    ```
- La detection de la RegExp `Block(IF) + Token(ELSE) Instruction`, pour tout bloque `IF` toutes instructions valide :
    ```c
        {
            ...
            int a , b;
            a = b = 0;
            else ...;                                                  // erreur : pas de bloque if précédents le else 
            if (a == b) { a = b ; b = a ;} else a = b + 1 ;            // correct
            if (a == b) { a = b ; b = a ;} else {a = b + 1 ; b = a ;}  // correct
            {
                if (a == b) { a = b ; b = a ;} 
                else {a = b + 1 ; b = a ;}                             // correct 
            }
            ...
        }
    ```
- L'imbrication succéssive de conditionnelles :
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
        else int i ;
    ```
- Toute combinaison des fonctionnalités ci-dessus fonctionne correctement (sauf si notifié dans la section "[4.1.2. Ce qui ne fonctionne pas](#412-ce-qui-ne-fonctionne-pas)")

#### 4.1.2 Ce qui ne fonctionne pas
Auccuns problèmes supplémentaires détectés pour cette fonctionnalité.

### 4.2. Difficultés rencontrés


## 5. Fonctionnalité 4 : Les boucles
### 5.1. Etat d'avancement

#### 5.1.1 Ce qui fonctionne

#### 5.1.2 Ce qui ne fonctionne pas

### 5.2. Difficultés rencontrés


## 6. Fonctionnalité 5 : Les fonctions
### 6.1. Etat d'avancement

#### 6.1.1 Ce qui fonctionne

#### 6.1.2 Ce qui ne fonctionne pas

### 6.2. Difficultés rencontrés

