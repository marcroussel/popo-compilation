// RAPPORT : 6.1.1 - On ne peut pas appeler une variable comme une fonction
// ERREUR_COMPILATION : SemanticException | is not a function
int main() {
    int a;
    a = 1;
    a();
}
