// RAPPORT : 3.1.1 - La destruction des variables locales : b n'est plus accessible hors de son bloc
// ERREUR_COMPILATION : SymbolException | Unknown symbol: b
int main() {
    int a , c;
    a = c = 0;
    {
        int b;
        a = 5;
        b = 10;
    }
    c = 2;
    c = c + a;
    c = a + b;      // erreur : b n'est plus accessible
}
