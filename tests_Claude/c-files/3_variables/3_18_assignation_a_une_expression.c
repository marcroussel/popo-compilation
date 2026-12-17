// RAPPORT : 3.1.1 - L'impossibilité d'assigner une valeur à autre chose qu'une variable
// ERREUR_COMPILATION : SemanticException
int main() {
    int a;
    a = 1;
    a + 1 = 5;
}
