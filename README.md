# Compilateur C-- 
Mathéo Romano & Marc Roussel - APP4 IIM - 2026-2027 - Polytech Paris-Saclay

## Sommaire
- [I. Comment faire fonctionner notre projet](#i-comment-faire-fonctionner-notre-projet)
    - [1. Prérequis](#1-prérequis)
    - [2. Construire le compilateur](#2-construire-le-compilateur)
    - [3. Lancer les tests sur la machine MSM](#3-lancer-les-tests-sur-la-machine-msm)
    - [4. Interpréter et executer le code](#4-interpréter-et-executer-le-code)

- [II. Ce que contient l'archive `.zip` : Arborescence du projet](#ii-ce-que-contient-larchive-zip--arborescence-du-projet)

## I. Comment faire fonctionner notre projet
### 1. Prérequis

Notre projet est codé en `Java 26` et nécessite `Maven 3.9.x`. Le compilateur `gcc` sera également nécessaire pour compiler et construire la machine MSM
si vous souhaitez lancer les tests depuis ce dépôt. 

Pour installer les dépendances nécessaires : 
- Sous Linux
    - exécuter les commandes suivantes dans un terminal : 
    ```bash
  
    # Installer le gestionnaire de paquets SDKMAN!
    # pour faciliter l'installation de Java 
    curl -s "https://get.sdkman.io" | bash
    source ~/.sdkman/bin/sdkman-init.sh
  
    # Commande optionnelle pour visualiser les différentes version de Java et Maven
    # sdk list java 
    # sdk list maven
  
    # Installer Java et Maven
    sdk install java 26-tem
    sdk install maven 3.9.16
  
    # Vérifier la présence de Java et Maven
    java -version && mvn -v
  
    # Installer gcc (et make) selon votre distribution :
    # - Debian, Ubuntu, Mint...
    sudo apt update && sudo apt install -y build-essential
    # - Red Hat, Fedora, CentOS, Rocky...
    sudo dnf install -y gcc make
    # - Arch, Manjaro...
    sudo pacman -S --needed base-devel
    # - openSUSE
    sudo zypper install -y gcc make
    # - Alpine
    sudo apk add build-base

    # Vérifier la présence de gcc
    gcc --version
    ```
- Sous Windows 11
    - exécuter la commande suivantes dans un PowerShell pour installer `Java 26`:
    ```shell
    winget install EclipseAdoptium.Temurin.26.JDK
    ```
    - Puis télécharger le zip adéquat depuis ce lien : `https://maven.apache.org/download.cgi` et l'extraire dans `C:\Tools\maven`.
    - Puis mettre à jour les variables d'environnement de votre machine, depuis PowerShell :
    ```shell
    setx MAVEN_HOME "C:\Tools\maven"
    setx PATH "$env:PATH;C:\Tools\maven\bin"
    ```

    - Puis installer `gcc` (via MinGW-w64) depuis PowerShell :
    ```shell
    winget install BrechtSanders.WinLibs.POSIX.UCRT
    ```
    - Enfin, fermer puis rouvrir PowerShell (pour que le `PATH` soit rechargé) et vérifier l'installation :
    ```shell
    java -version
    mvn -v
    gcc --version
    ```
  
### 2. Construire le compilateur

Une fois que toutes les dépendances ont été installées, se placer à la racine du projet, puis taper la commande suivante :
```shell
mvn clean compile
```


### 3. Lancer les tests sur la machine MSM
Notre compilateur génère des instructions pour une machine de type MSM. Pour mener à bien l'exécution de l'ensemble des tests, 
nous vous suggérons de construire votre machine MSM, grâce au code C fourni dans le répertoire `msm/`, à la racine du projet, 
en exécutant les commandes suivantes sur un terminal :

```shell
# Compiler la machine
cd msm/
gcc msm.c -o msm.exe

# Revenir au répertoire précédent
cd ../

# Lancer les tests
mvn test
```

### 4. Interpréter et executer le code

Pour compiler fichier `test.c` et générer un exécutable (*avec les inst) `test.txt` avec notre projet, lancer la commande suivante dans un terminal :
```bash
java -cp target/classes popo.compilation.Main /chemin/vers/le/fichier/test.c > test.txt
```
> Le projet doit avoir été compilé au préalable (`mvn clean compile`). Seules les instructions machine sont écrites dans `test.txt` : les erreurs restent affichées dans le terminal.
> On n'utilise pas `mvn exec:exec` ici, car Maven réécrit les erreurs du programme sur sa sortie standard, et elles finiraient dans `test.txt`.

Puis pour lancer l'exécutable :
```bash
cd ./msm
gcc msm.c -o msm.exe # Optionnel, si besoin de recompiler la machine 
./msm.exe /chemin/vers/le/fichier/test.txt
```

**Exemple :**
```bash
java -cp target/classes popo.compilation.Main src/main/resources/samples/test_functions.c > test.txt

./msm/msm.exe ./test.txt
```

## II. Ce que contient l'archive `.zip` : Arborescence du projet
```
Folder/
├── README.md                           # Ce fichier : informations générales sur le projet
├── RAPPORT.md                          # Rapport du projet
├── CORRECTIONS_BOUCLES.md              # Corrections apportées : boucles
├── CORRECTIONS_INSTRUCTIONS_ILLEGALES.md  # Corrections apportées : instructions illégales
├── COORECTIONS_CLAUD.md                # Autres corrections
├── pom.xml                             # Build Maven 3.9 : Java 26, compiler 3.14.0, JUnit 5.12.2, Surefire 3.5.4, exec-maven-plugin 3.8.0
├── run.sh                              # Compile un exemple vers test.txt, puis l'exécute sur la machine msm
├── mktests.sh                          # Récupère les tests de référence dans src/test/resources/ressources-tests/
│
├── msm/                                # Machine virtuelle sur laquelle lancer les exécutables
│   ├── msm.c                           # Code source de la machine (à compiler avec gcc, voir I.3)
│   └── Makefile
│
└── src/                                # Le code et nos tests
    ├── main/
    │   ├── java/popo/compilation/
    │   │   ├── Main.java
    │   │   │
    │   │   ├── lexicalAnalysis/
    │   │   │   ├── LexicalAnalysis.java
    │   │   │   └── LexicalException.java
    │   │   ├── token/
    │   │   │   ├── Token.java
    │   │   │   └── ValidTokens.java
    │   │   │
    │   │   ├── syntaxAnalysis/
    │   │   │   ├── SyntaxAnalysis.java
    │   │   │   └── SyntaxException.java
    │   │   ├── node/
    │   │   │   ├── Node.java
    │   │   │   ├── NodeInfo.java
    │   │   │   └── ValidNode.java
    │   │   │
    │   │   ├── semanticAnalysis/
    │   │   │   ├── SemanticAnalysis.java
    │   │   │   └── SemanticException.java
    │   │   ├── symbol/
    │   │   │   ├── Symbol.java
    │   │   │   ├── SymbolTable.java
    │   │   │   ├── SymbolException.java
    │   │   │   └── ValidSymbol.java
    │   │   │
    │   │   ├── codeGenerator/
    │   │   │   ├── CodeGenerator.java
    │   │   │   ├── SimpleInstruction.java
    │   │   │   └── CodeGenException.java
    │   │   │
    │   │   └── debug/
    │   │       └── DebugLogger.java
    │   │
    │   └── resources/samples/          # Exemples de programmes C
    │       ├── petit_test.c
    │       ├── test.c
    │       ├── test_functions.c
    │       ├── test_loops_conds.c
    │       ├── test_semantic.c
    │       └── test_with_comments.c
    │
    └── test/
        ├── java/popo/compilation/
        │   ├── CompileTests.java       # Lance les tests de référence (ressources-tests/) sur msm
        │   └── CompileTestsPersos.java # Lance nos tests (ressources-tests-persos/)
        │
        └── resources/
            ├── ressources-tests/       # Tests de référence (dépôt compil-tests-resources, récupéré par mktests.sh)
            │   ├── c-files/            # Programmes C à compiler
            │   ├── outputs/            # Sorties attendues (.log)
            │   ├── results/
            │   └── temp/
            │
            └── ressources-tests-persos/    # Nos tests, un par point du rapport (voir son README.md)
                ├── README.md
                ├── c-files/
                │   ├── 1_general/              # Programme minimal, commentaires, erreurs lexicales
                │   ├── 2_expressions/          # Arithmétique, logique, comparaisons
                │   ├── 3_variables/            # Déclarations, affectations, portée
                │   ├── 4_conditionnelles/      # if / else
                │   ├── 5_boucles/              # while, do-while, for, break, continue
                │   └── 6_fonctions/            # Paramètres, appels, récursivité, prototypes
                └── apres_corrections/          # Tests ajoutés après les corrections (lancés avec -DapresCorrections=true)
```
