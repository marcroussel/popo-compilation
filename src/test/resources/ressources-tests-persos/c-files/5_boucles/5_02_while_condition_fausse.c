// RAPPORT : 5.1.1 - while dont la condition est fausse dès le départ : le corps n'est jamais exécuté
// ATTENDU : 7
int main() {
    int x;
    x = 7;
    while (x < 5) { debug 999 ; x = x + 1 ; }
    debug x;
}
