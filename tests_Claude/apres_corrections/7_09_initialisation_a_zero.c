// CORRECTION : 12 - une variable non initialisée vaut 0 (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 0 0 0 0 0
int f() { int t; t = 42; return t; }
int g() { int u; return u; }
int main() {
    int i, x;
    debug f() - 42;
    debug g();
    i = 0;
    while (i < 2) { int y; debug y; y = 9; i = i + 1; }
    debug x;
}
