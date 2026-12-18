# Tests du rapport

Ce dossier contient les tests qui vérifient chaque point écrit dans `../../../../RAPPORT.md`, parties 1 à 6.
Chaque fichier `.c` correspond à un point du rapport, indiqué dans son en-tête.

## Lancer les tests

Les tests ne sont plus lancés par un script à part : ils sont dans `` (dossiers `c-files/` et `apres_corrections/`), et c'est la classe JUnit `../../java/popo/compilation/CompileTestsPersos.java` qui les lance. Depuis la racine du projet :

```bash
mvn test                                  # CompileTests (compil-tests-resources), puis CompileTestsPersos (ces tests)
mvn test -Dtest=CompileTestsPersos        # seulement ces tests
mvn test -Dpersos.filter=boucles          # seulement les tests dont le chemin contient "boucles"
mvn test -DapresCorrections=true          # ajoute les tests du dossier apres_corrections
```

Il faut :
- un JDK et Maven (voir `../../../../pom.xml`) ;
- l'exécutable `../../../../msm/msm.exe` (celui du dépôt est un exécutable macOS ARM : il ne fonctionne pas sous Windows ni sous Linux, comme pour `CompileTests`).

`CompileTestsPersos` :
1. compile chaque fichier `.c` avec notre compilateur (`popo.compilation.Main`, dans une JVM séparée, car le compilateur a des champs statiques) ;
2. exécute le code obtenu sur `msm` (15 secondes au plus) ;
3. compare le résultat avec ce qui est attendu dans l'en-tête du test.

## Organisation

| Dossier | Partie du rapport |
|---|---|
| `c-files/1_general/` | 1. Organisation générale du projet |
| `c-files/2_expressions/` | 2. Les expressions |
| `c-files/3_variables/` | 3. Les variables |
| `c-files/4_conditionnelles/` | 4. Les conditionnelles |
| `c-files/5_boucles/` | 5. Les boucles |
| `c-files/6_fonctions/` | 6. Les fonctions |

Dans chaque dossier :
- les tests `X_01` à `X_89` vérifient les points des sections "Ce qui fonctionne" (et les erreurs que le compilateur doit détecter) ;
- les tests `X_90` et suivants, dont le nom contient `limite`, vérifient les points des sections "Ce qui ne fonctionne pas". Ils testent le comportement **actuel** du compilateur, même quand il est incorrect : quand un défaut sera corrigé (cf. `../../../../COORECTIONS_CLAUD.md`), le test correspondant échouera, et il faudra le mettre à jour en même temps que le rapport.

Le dossier `apres_corrections/` (en dehors de `c-files/`, donc pas lancé par défaut : il faut `-DapresCorrections=true`) contient 31 tests qui vérifient les corrections proposées dans `../../../../COORECTIONS_CLAUD.md`. Presque tous échouent sur le code actuel : une fois les corrections appliquées, il faut les déplacer dans `c-files/` et mettre à jour les tests listés à la fin de `../../../../COORECTIONS_CLAUD.md`.

Depuis l'ajout des fonctions, un programme est une suite de fonctions : chaque test contient donc une fonction `int main()`, qui est appelée au lancement du programme.

## Écrire un test

Les deux premières lignes de commentaire (l'en-tête) décrivent le test :

```c
// RAPPORT : 2.1.1 - Les priorités : 1 + 2 * 3 vaut 7
// ATTENDU : 7
int main() {
    debug 1 + 2 * 3;
}
```

| Directive | Signification |
|---|---|
| `// RAPPORT : ...` | le point du rapport vérifié par le test (description seulement) |
| `// ATTENDU : 1 2 3` | la compilation et l'exécution réussissent, et `debug` affiche 1, puis 2, puis 3 |
| `// ATTENDU :` | la compilation et l'exécution réussissent, et rien n'est affiché |
| `// ERREUR_COMPILATION : SyntaxException \| texte` | le compilateur doit échouer en levant une exception de ce type (nom simple de la classe, obligatoire), et le **message** de cette exception doit contenir `texte` (le texte n'est pas cherché dans la pile d'appels Java) |
| `// ERREUR_EXECUTION : texte` | la compilation réussit, mais `msm` doit échouer (refus du programme ou plantage), et son message doit contenir `texte` (peut être vide) |
| `// DIFFERENT_DE : 1 2 3` | la compilation réussit, et l'exécution ne doit **pas** afficher exactement `1 2 3` (le test est aussi réussi si l'exécution échoue) |

Attention : les numéros de ligne des messages d'erreur comptent aussi les lignes de l'en-tête, donc le type de l'exception se met sur la ligne `ERREUR_COMPILATION`, pas sur une ligne à part.
