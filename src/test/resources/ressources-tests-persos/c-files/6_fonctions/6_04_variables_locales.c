// RAPPORT : 6.1.1 - Les variables locales d'une fonction, en plus de ses paramètres (y compris dans des blocs imbriqués)
// ATTENDU : 17 30
int carre_plus_un(int n) {
    int r;
    r = n * n;
    r = r + 1;
    return r;
}
int f(int a, int b) {
    int c, d;
    c = a * 2;
    {
        int e;
        e = b * 2;
        d = c + e;
    }
    return d;
}
int main() {
    debug carre_plus_un(4);
    debug f(5, 10);
}
