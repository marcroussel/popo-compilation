// RAPPORT : 6.1.1 - On ne peut pas utiliser une fonction comme une variable (sans l'appeler)
// ERREUR_COMPILATION : SemanticException
int f() {
    return 1;
}
int main() {
    debug f;
}
