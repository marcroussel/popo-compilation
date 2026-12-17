// RAPPORT : 5.1.1 - Toute combinaison des fonctionnalités ci-dessus
// ATTENDU : 20 21 25
int main() {
    int x, n;
    x = 15;
    n = 0;
    if (x < 20) {
        while (x < 10) { x = x + 1 ; debug 300 ; }
        while (x < 20) { x = x + 1 ; n = n + 1 ; }
        debug x;
        do { x = x + 1 ; } while (x < 20);
        debug x;
        for (x = 0; x < 5; x = x + 1) { if (x % 2) n = n + 10 ; }
        debug n;
    }
    else debug 666;
}
