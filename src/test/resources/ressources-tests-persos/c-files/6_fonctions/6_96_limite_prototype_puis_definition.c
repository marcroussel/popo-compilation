// RAPPORT : 6.1.2 - LIMITATION : un prototype suivi de la définition de la fonction est refusé
// ERREUR_COMPILATION : SymbolException | Symbol already declared: f
int f();
int main() {
    debug f();
}
int f() {
    return 1;
}
