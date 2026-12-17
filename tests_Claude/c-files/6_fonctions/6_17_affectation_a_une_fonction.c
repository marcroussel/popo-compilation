// RAPPORT : 6.1.1 - On ne peut pas assigner une valeur à une fonction
// ERREUR_COMPILATION : SemanticException
int f() {
    return 1;
}
int main() {
    f = 3;
}
