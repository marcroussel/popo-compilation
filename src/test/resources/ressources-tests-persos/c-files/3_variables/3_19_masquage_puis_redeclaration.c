// RAPPORT : 3.1.1 - Exemple du rapport sur le masquage : int a masque le a du bloc parent, mais redéclarer b dans le même bloc est une erreur
// ERREUR_COMPILATION : SymbolException | Symbol already declared: b
int main() {
    int a;
    {
        int b; // correct
        int a; // compile sans erreur : masque le premier a
        int b; // erreur : b est déjà déclaré dans ce bloc
    }
}
