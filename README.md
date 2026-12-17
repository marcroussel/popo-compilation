# popo-compilation

## Sommaire 
- [I. Comment faire fonctionner notre projet](#i-comment-faire-fonctionner-notre-projet)
    - [1. Requirements](#1-requirements)
    - [2. Interpréter et executer le code](#2-interpréter-et-executer-le-code)

- [II. Ce que contient l'archive `.zip` : Arboraissance du projet](#ii-ce-que-contient-larchive-zip--arboraissance-du-projet)

## I. Comment faire fonctionner notre projet
### 1. Requirements
Notre projet est codé en `Java 26` et nécessite `Maven 4.0.0`.

Pour installer les ressources nécessaire : 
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
    sdk install maven 4.0.0-rc-6
  
    # Vérifier la présence de Java et Maven
    java -version && mvn -v
    ```
- Sous Windows 11
    - exécuter la commande suivantes dans un PowerShell pour installer `Java 26`:
    ```shell
    winget install EclipseAdoptium.Temurin.26.JDK
    ```
    - Puis telecharger le zip adéquat depuis ce lien : `https://maven.apache.org/download.cgi` et l'extraire dans `C:\Tools\maven`.
    - Puis mettre à jour les variables d'environnement de votre machine, depuis PowerShell :
    ```shell
    setx MAVEN_HOME "C:\Tools\maven"
    setx PATH "$env:PATH;C:\Tools\maven\bin"
    ```
### 2. Interpréter et executer le code

Pour compiler fichier `test.c` et générer un exécutable (*avec les inst) `test.txt` avec notre projet, lancer la commande suivante dans un terminal :
```bash
java -cp target/classes popo.compilation.Main ./chemin/vers/le/fichier/test.c > test.txt
# TO DO : à completer avec les commandes Maven adéquates.
```

Puis pour lancer l'exécutable :
```bash
cd /chemin/vers/la/machine/virtuelle/msm
gcc msm.c -o msm.exe                     # (optiel) pour compiler la machine
./msm.exe /chemin/vers/le/fichier/test.txt
```

## II. Ce que contient l'archive `.zip` : Arboraissance du projet
```
Folder/
|--- README.md                          # Ce fichier : Informations générales sur le projet
|--- pom.xml                            # Build Maven : Java 26, JUnit 5.12.2, Surefire 3.5.4
|--- run.sh                             # Compile un exemple vers test.txt, puis l'exécute sur la machine msm
│
|--- msm/                               # Machine virtuelle ou lancer les exécutables
|   |--- Makefile
|   |--- Main.java
|   |--- Main.java
|   |--- Main.java
|--- src/                               # Le code et nos tests
    |--- main/
    │   |--- java/popo/compilation/
    │   │   |--- Main.java
    │   │   │
    │   │   |--- lexicalAnalysis/
    │   │   │   |--- LexicalAnalysis.java
    │   │   │   |--- LexicalException.java
    │   │   |--- token/
    │   │   │   |--- Token.java
    │   │   │   |--- ValidTokens.java
    │   │   │
    │   │   |--- syntaxAnalysis/
    │   │   │   |--- SyntaxAnalysis.java
    │   │   │   |--- SyntaxException.java
    │   │   |--- node/
    │   │   │   |--- Node.java
    │   │   │   |--- NodeInfo.java
    │   │   │   |--- ValidNode.java
    │   │   │
    │   │   |--- semanticAnalysis/
    │   │   │   |--- SemanticAnalysis.java
    │   │   │   |--- SemanticException.java
    │   │   |--- symbol/
    │   │   │   |--- Symbol.java
    │   │   │   |--- SymbolTable.java
    │   │   │   |--- SymbolException.java
    │   │   │   |--- ValidSymbol.java
    │   │   │
    │   │   |--- codeGenerator/
    │   │   │   |--- CodeGenerator.java
    │   │   │   |--- SimpleInstruction.java
    │   │   │   |--- CodeGenException.java
    │   │   │
    │   │   |--- debug/
    │   │       |--- DebugLogger.java
    │   │
    │   |--- resources/samples/
    │       |--- petit_test.c
    │       |--- test.c
    │       |--- test_loops_conds.c
    │       |--- test_with_comments.c
    │
    |--- test/java/popo/compilation/
        |--- CompileTests.java
        |--- symbol/
            |--- SymbolTableTest.java
```