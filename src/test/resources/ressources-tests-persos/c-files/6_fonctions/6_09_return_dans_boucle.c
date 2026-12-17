// RAPPORT : 6.1.1 - Un return au milieu d'une boucle ou d'une conditionnelle quitte immédiatement la fonction
// ATTENDU : 40 2
int f(int n) {
    int i;
    i = 0;
    while (1) {
        if (i == n) return i * 10;
        i = i + 1;
    }
}
int main() {
    debug f(4);
    debug 2;
}
