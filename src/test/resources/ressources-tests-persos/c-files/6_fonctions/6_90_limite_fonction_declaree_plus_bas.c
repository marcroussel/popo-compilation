// RAPPORT : 6.1.2 - LIMITATION : on ne peut appeler que des fonctions déclarées plus haut (pas de prototype)
// ERREUR_COMPILATION : SymbolException | Unknown symbol: g
int main() {
    debug g(2);
}
int g(int a) {
    return a;
}
