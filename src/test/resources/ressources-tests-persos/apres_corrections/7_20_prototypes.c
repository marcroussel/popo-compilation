// CORRECTION : 17 - appel avant toute déclaration (même avec un prototype plus bas) : refusé (cf. COORECTIONS_CLAUD.md)
// ERREUR_COMPILATION : SymbolException | Unknown symbol: triple
int pair(int n);
int impair(int n);
int main() {
    debug pair(4);
    debug pair(7);
    debug impair(7);
    debug impair(4);
    debug pair(0);
    debug triple(2);
}
int pair(int n) {
    if (n == 0) return 1;
    return impair(n - 1);
}
int impair(int n) {
    if (n == 0) return 0;
    return pair(n - 1);
}
int triple(int x);
int triple(int x) { return 3 * x; }
