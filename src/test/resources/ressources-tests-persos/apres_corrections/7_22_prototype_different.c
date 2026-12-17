// CORRECTION : 17 - définition différente du prototype : refusée (cf. COORECTIONS_CLAUD.md)
// ERREUR_COMPILATION : SymbolException | Symbol already declared: f
int f(int a);
int f(int a, int b) { return a + b; }
int main() { debug 1; }
