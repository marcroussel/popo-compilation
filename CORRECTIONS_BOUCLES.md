# Corriger les trois défauts des boucles

Ce document explique comment corriger les trois défauts décrits dans la partie 5.1.2 du rapport :

1. [Les boucles imbriquées](#1-les-boucles-imbriquées) : msm refuse le programme (`invalid label`).
2. [Le `do ... while`](#2-le-do--while-exécute-deux-fois-son-corps) : le corps est exécuté deux fois à chaque fois que la condition est vraie.
3. [Le `for`](#3-le-for-laisse-des-valeurs-sur-la-pile) : il laisse des valeurs sur la pile, et la pile déborde après environ 65 000 tours.

Au total, il faut modifier une dizaine de lignes dans deux fichiers : `CodeGenerator.java` et `SyntaxAnalysis.java`.

Les trois corrections ont été appliquées sur une copie du code de la branche `functions` (commit `b9e653f`), puis testées :
- tous les tests de boucles de `tests_Claud` donnent le même résultat qu'avant, à part les tests de limitations, qui sont maintenant corrects ;
- un programme qui imbrique un `do ... while` dans un `while` dans un `for` donne le bon résultat.

---

## 1. Les boucles imbriquées

### Symptôme

```c
int main() {
    int i, j;
    i = 0;
    while (i < 2) {
        j = 0;
        while (j < 2) { debug i * 10 + j; j = j + 1; }
        i = i + 1;
    }
}
```

La compilation réussit, mais msm refuse le code produit avec `error[17]: invalid label`. Le problème est le même pour toutes les combinaisons de `while`, `for` et `do ... while`.

### Cause

Dans `CodeGenerator.java`, `case 24: // LOOP` :

```java
int nbB = nbBreak++ ;
int save = nbBreak;
nbBreak = nbB;
```

La variable `nbBreak` sert à deux choses en même temps :
- **c'est le compteur** qui donne un numéro unique à chaque boucle (`nbBreak++`) ;
- **c'est le numéro de la boucle courante**, utilisé par `BREAK` (`jump e` + `nbBreak`).

La troisième ligne remet donc le compteur en arrière. Voici ce qui se passe avec deux boucles imbriquées :

| Étape | `nbB` | `nbBreak` après l'étape |
|---|---|---|
| début de la boucle externe | 0 | 1, puis remis à 0 |
| début de la boucle interne | **0** | 1, puis remis à 0 |

Les deux boucles reçoivent le numéro 0 : le code contient deux fois `.b0` et deux fois `.e0`. msm refuse une étiquette définie deux fois (`if (l->addr != -1) error(lno, "invalid label");` dans `msm.c`).

Deux boucles **à la suite** fonctionnent, parce que `nbBreak = save` remet le compteur à 1 après la première boucle. Le problème n'apparaît donc qu'avec l'imbrication.

### Correction

Il faut **deux variables distinctes** : un compteur qui ne fait qu'augmenter (`nbLoop`), et le numéro de la boucle courante (`nbBreak`, qui garde son rôle pour `BREAK`).

Dans `CodeGenerator.java`, ajouter le champ et l'initialiser :

```java
public int nbLabel;
public int nbBreak;   // numéro de la boucle courante (utilisé par BREAK)
public int nbLoop;    // compteur de boucles : donne un numéro unique à chaque boucle
```

```java
this.nbLabel = 0;
this.nbBreak = 0;
this.nbLoop = 0;
```

Puis, dans `case 24: // LOOP`, ne changer **que la première ligne** :

```java
int nbB = nbLoop++ ;      // avant : nbBreak++
int save = nbBreak;       // sauvegarde de la boucle englobante
nbBreak = nbB;            // la boucle courante devient celle-ci
```

Le reste ne change pas. `nbBreak = save;`, à la fin, restaure la boucle englobante : un `BREAK` généré après la boucle interne saute bien à la fin de la boucle externe.

### Résultat

Sur l'exemple ci-dessus, le programme affiche `0 1 10 11`. Avec trois boucles imbriquées, les étiquettes sont bien uniques et emboîtées :

```
.b0 .b1 .b2 ... .e2 .e1 .e0
```

> Remarque (facultative) : `System.out.println(".b" + nbB + "\n");` écrit une ligne vide inutile dans le code produit. Le `+ "\n"` peut être retiré.

---

## 2. Le `do ... while` exécute deux fois son corps

### Symptôme

```c
x = 0;
do { x = x + 1 ; debug x ; } while (x < 4);   // affiche 1 2 3 4 5 au lieu de 1 2 3 4
```

C'est aussi ce qui se passe dans `src/main/resources/samples/test_loops_conds.c` : `100000001` est affiché 5 fois, alors que le commentaire du fichier en attend 4.

### Cause

Dans `SyntaxAnalysis.java`, le `do ... while` construit l'arbre suivant :

```java
c.addNode(e);
c.addNode(i);     // <- le corps est ajouté dans la branche "vraie" du COND...
c.addNode(b);
l.addNode(i);     // <- ...et aussi avant le COND
l.addNode(c);
```

Soit `LOOP( i , COND( e , i , BREAK ) )`, ce qui donne le code :

```
.b0
<corps>           ; 1re copie du corps
<e>
jumpf 0
<corps>           ; 2e copie : exécutée si e est vraie
jump 1
.0
jump e0           ; BREAK
.1
jump b0           ; retour au début : la 1re copie est exécutée à nouveau
.e0
```

Quand la condition est vraie, on exécute la 2e copie, puis on revient au début et on exécute la 1re copie **avant de refaire le test**. Le corps est donc exécuté deux fois entre deux tests. Avec `x < 4`, le test a lieu pour x = 1 (vrai), puis x passe à 2 et 3, test pour x = 3 (vrai), puis x passe à 4 et **5**, test pour x = 5 (faux).

Effet secondaire : comme le même noeud `i` apparaît deux fois dans l'arbre, l'analyse sémantique le parcourt deux fois. Une variable déclarée dans le corps réserve alors deux cases de pile au lieu d'une.

### Correction

Le corps ne doit apparaître **qu'une seule fois**, avant le test. Après le corps, il suffit de sortir de la boucle si la condition est fausse : `LOOP( i , COND( !e , BREAK ) )`.

Dans `SyntaxAnalysis.java`, remplacer la construction des noeuds du `do ... while` par :

```java
Node l = new Node(ValidNode.ValidTypes.get("LOOP"));
Node b = new Node(ValidNode.ValidTypes.get("BREAK"));
Node notE = new Node(ValidNode.ValidTypes.get("NOT"), e);           // !e
Node c = new Node(ValidNode.ValidTypes.get("COND"), notE, b);       // if (!e) break;

l.addNode(i);
l.addNode(c);

return l;
```

Le code produit devient :

```
.b0
<corps>           ; une seule copie
<e>
not
jumpf 0           ; si !e est faux (donc e vraie) : on continue la boucle
jump e0           ; sinon BREAK
.0
jump b0
.e0
```

Il n'y a rien à changer dans la génération de code : un `COND` à deux enfants (sans `else`) et le noeud `NOT` sont déjà gérés.

> Variante possible, sans `NOT` : `COND( e , SEQUENCE vide , BREAK )`. Une `SEQUENCE` sans enfant ne génère aucun code, donc la branche « vraie » ne fait rien et la branche « fausse » sort de la boucle. Cette version produit une instruction `jump` de plus.

### Résultat

`do { x = x + 1 ; debug x ; } while (x < 4);` affiche `1 2 3 4`. Le cas où la condition est fausse dès le départ (corps exécuté une seule fois) fonctionne toujours.

---

## 3. Le `for` laisse des valeurs sur la pile

### Symptôme

```c
n = 0;
for (x = 0; x < 100000; x = x + 1) n = n + 1;
debug n;          // n'affiche pas 100000 (rien n'est affiché)
```

La même boucle écrite avec un `while` fonctionne.

### Cause

Une assignation est une expression : `x = x + 1` génère `... dup set 0`, et laisse donc la nouvelle valeur de `x` sur la pile. Quand l'assignation est une instruction (`x = x + 1;`), `I()` l'entoure d'un noeud `DROP`, qui retire cette valeur (`drop 1`). C'est pour cela que le `while` fonctionne.

Le `for`, lui, place directement les expressions `e1` (initialisation) et `e3` (incrémentation) dans les séquences, **sans `DROP`** :

```java
s2.addNode(i);
s2.addNode(e3);   // pas de DROP
...
s1.addNode(e1);   // pas de DROP
```

Chaque tour de boucle laisse donc une valeur de plus sur la pile :

```
push 0
dup
set 0             ; x = 0 : la valeur 0 reste sur la pile
.b0
...
get 0
push 1
add
dup
set 0             ; x = x + 1 : la nouvelle valeur reste sur la pile, à chaque tour
jump 1
```

La mémoire de msm fait 65 536 cases (`N = 1 << 16` dans `msm.c`). La pile part de la fin de la mémoire et descend vers le code du programme, rangé au début. Après environ 65 000 tours, la pile écrase le programme, et le résultat n'a plus de sens.

### Correction

Entourer `e1` et `e3` d'un noeud `DROP`, exactement comme le fait `I()` pour une instruction-expression. Dans `SyntaxAnalysis.java` (partie `for`) :

```java
s2.addNode(i);
s2.addNode(new Node(ValidNode.ValidTypes.get("DROP"), e3));   // avant : s2.addNode(e3);
...
s1.addNode(new Node(ValidNode.ValidTypes.get("DROP"), e1));   // avant : s1.addNode(e1);
```

`e2` (la condition) ne doit **pas** être entourée d'un `DROP` : sa valeur est consommée par le `jumpf` du `COND`.

Le code produit contient maintenant un `drop 1` après chaque `set`. La pile garde la même hauteur à chaque tour.

### Résultat

La boucle de 100 000 tours affiche bien `100000`, comme avec un `while`.

---

## Après les corrections : ce qu'il faut mettre à jour

### Le rapport (partie 5)

- **Retirer de 5.1.2** les trois points : boucles imbriquées, `do ... while` et `for`.
- **Ajouter en 5.1.1** l'imbrication de boucles, par exemple :
  ```c
      for (i = 0; i < 3; i = i + 1) {
          j = 0;
          while (j < 4) {
              k = 0;
              do { n = n + 1; k = k + 1; } while (k < 5);   // correct : n vaut 60 à la fin
              j = j + 1;
          }
      }
  ```
- **Mettre à jour la fin de la partie 5.2**, qui dit que la gestion des étiquettes « pose encore problème pour les boucles imbriquées ».

### Les tests de `tests_Claud`

Les tests de limitations testent le comportement actuel, même quand il est incorrect. Après les corrections, ils vont donc échouer, et c'est normal. Il faut changer leur directive :

| Test | Directive actuelle | Nouvelle directive |
|---|---|---|
| `5_90_limite_boucles_imbriquees_while.c` | `ERREUR_EXECUTION : invalid label` | `ATTENDU : 0 1 10 11` |
| `5_91_limite_boucles_imbriquees_for.c` | `ERREUR_EXECUTION : invalid label` | `ATTENDU : 0 1 10 11` |
| `5_92_limite_boucles_imbriquees_do_while.c` | `ERREUR_EXECUTION : invalid label` | `ATTENDU :` (rien n'est affiché) |
| `5_93_limite_do_while_double_execution.c` | `ATTENDU : 1 2 3 4 5` | `ATTENDU : 1 2 3 4` |
| `5_94_limite_for_fuite_de_pile.c` | `DIFFERENT_DE : 100000` | `ATTENDU : 100000` |

Comme ces tests ne décrivent plus des limitations, ils peuvent aussi être renommés (sans `limite` dans le nom).

**Attention, sur la branche `functions` :** un programme doit maintenant être une suite de fonctions, avec une fonction `main`. Les tests de `tests_Claud` ont été écrits avant ce changement : ils commencent par `{`, et **tous échouent** sur cette branche (`Token 'INT' expected`). Pour qu'ils passent, il faut remplacer le premier `{` de chaque test par `int main() {`. Les tests écrits sans bloc englobant (`debug 5;` seul, comme `2_01`) doivent être entièrement placés dans un `int main() { ... }`.
