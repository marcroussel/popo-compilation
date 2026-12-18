// RAPPORT : 6.1.1 - Toute combinaison des fonctionnalités ci-dessus (fonctions, boucles, conditions, variables)
// ATTENDU : 1 0 1 0 1 4 25
int est_premier(int n) {
    int d;
    if (n < 2) return 0;
    for (d = 2; d * d <= n; d = d + 1) {
        if (n % d == 0) return 0;
    }
    return 1;
}
int nb_premiers(int max) {
    int i, n;
    n = 0;
    i = 0;
    while (i <= max) {
        if (est_premier(i)) n = n + 1;
        i = i + 1;
    }
    return n;
}
int main() {
    debug est_premier(2);
    debug est_premier(9);
    debug est_premier(13);
    debug est_premier(1);
    debug est_premier(97);
    debug nb_premiers(10);
    debug nb_premiers(100);
}
