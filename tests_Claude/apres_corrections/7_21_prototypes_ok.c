// CORRECTION : 17 - prototypes : fonctions mutuellement récursives (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 1 0 1 0 1
int pair(int n);
int impair(int n);
int main() {
    debug pair(4);
    debug pair(7);
    debug impair(7);
    debug impair(4);
    debug pair(0);
}
int pair(int n) {
    if (n == 0) return 1;
    return impair(n - 1);
}
int impair(int n) {
    if (n == 0) return 0;
    return pair(n - 1);
}
