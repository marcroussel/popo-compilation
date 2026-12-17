// CORRECTION : combinaison de plusieurs corrections (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 2 3 5 7 11 13 17 19 23 29 10 1
int est_premier(int n) {
    if (n < 2) return 0;
    for (int d = 2; d * d <= n; d++)
        if (n % d == 0) return 0;
    return 1;
}
void afficher_premiers(int max) {
    int compte = 0;
    for (int i = 0; compte < max; i++) {
        if (!est_premier(i)) continue;
        debug i;
        compte += 1;
    }
}
int main() {
    int n = 0, i = 0;
    afficher_premiers(10);
    while (1) {
        if (i >= 30) break;
        if (est_premier(i) && i > 0) n++;
        i++;
    }
    debug n;
    debug n == 10 || 1 / (n - 10);
}
