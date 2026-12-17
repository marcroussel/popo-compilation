// RAPPORT : 6.1.1 - Exemple du rapport : une fonction ne voit pas les variables de main, même déclarée après
// ERREUR_COMPILATION : SymbolException | Unknown symbol: x
int f() { return x; }
int main() { int x; x = 1; debug f(); }
