// RAPPORT : 6.1.1 - Deux fonctions ne peuvent pas avoir le même nom
// ERREUR_COMPILATION : SymbolException | Symbol already declared: f
int f() {
    return 1;
}
int f() {
    return 2;
}
int main() {
    debug f();
}
