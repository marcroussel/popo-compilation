// RAPPORT : 5.1.1 - En dehors d'une boucle, break est refusé par l'analyse sémantique
// ERREUR_COMPILATION : SemanticException | 'break' outside of a loop
int main() {
    int x;
    x = 3;
    while (1) {
        if (x == 3) break;              // correct : sortie de la boucle
        x = x + 1;
    }
    if (x == 3) break;                  // erreur : 'break' outside of a loop
}
