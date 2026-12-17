// RAPPORT : 3.1.1 - L'impossibilité de l'utilisation d'une variable non déclarée
// ERREUR_COMPILATION : SymbolException | Unknown symbol: c
int main() {
    int a;
    {
        int b;
        a = 5; // correct
        b = 10; // correct
        c = 15; // erreur : c n'est pas déclaré
    }
}
