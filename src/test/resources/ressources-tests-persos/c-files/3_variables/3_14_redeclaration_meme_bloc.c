// RAPPORT : 3.1.1 - L'impossibilité de déclarer deux fois une variable dans le même bloc
// ERREUR_COMPILATION : SymbolException | Symbol already declared: b
int main() {
    int a;
    {
        int b; // correct
        int b; // erreur : b est déjà déclaré dans ce bloc
    }
}
