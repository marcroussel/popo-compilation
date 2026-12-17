// RAPPORT : 6.1.1 - Le fichier src/main/resources/samples/test_functions.c (copie)
// ATTENDU : 0 7 5 6 17 9 9 20
// Déclarations de fonctions (seul le type de retour int est reconnu pour le moment)

// sans paramètre
int zero() {
    return 0;
}

// un seul paramètre
int identite(int a) {
    return a;
}

// plusieurs paramètres
int somme(int a, int b) {
    return a + b;
}

int somme3(int a, int b, int c) {
    return a + b + c;
}

// variables locales en plus des paramètres
int carre_plus_un(int n) {
    int r;
    r = n * n;
    r = r + 1;
    return r;
}

// bloc et condition dans le corps
int max(int a, int b) {
    if (a > b) {
        return a;
    }
    return b;
}

// corps sans accolades superflues : return d'une expression composée
int formule(int x, int y) {
    return (x + y) * 2 - 1;
}

// fonction qui en appelle une autre (déclarée plus haut)
int double_somme(int a, int b) {
    return somme(a, b) * 2;
}

// point d'entrée : "prep main / call 0" est généré au démarrage
int main() {
    debug(zero());                  // attendu : 0
    debug(identite(7));             // attendu : 7
    debug(somme(2, 3));             // attendu : 5
    debug(somme3(1, 2, 3));         // attendu : 6
    debug(carre_plus_un(4));        // attendu : 17
    debug(max(3, 9));               // attendu : 9
    debug(formule(2, 3));           // attendu : 9
    debug(double_somme(4, 6));      // attendu : 20
    return 0;
}
