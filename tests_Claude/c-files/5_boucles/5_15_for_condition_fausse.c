// RAPPORT : 5.1.1 - for dont la condition est fausse dès le départ : seule l'initialisation est exécutée
// ATTENDU : 9
int main() {
    int x;
    for (x = 9; x < 5; x = x + 1) debug 999;
    debug x;
}
