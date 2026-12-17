// RAPPORT : 6.1.1 - Deux paramètres d'une même fonction ne peuvent pas avoir le même nom
// ERREUR_COMPILATION : SymbolException | Symbol already declared: a
int f(int a, int a) {
    return a;
}
int main() {
    debug f(1, 2);
}
