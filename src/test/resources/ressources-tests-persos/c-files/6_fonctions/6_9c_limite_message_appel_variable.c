// RAPPORT : 6.1.2 - LIMITATION : le message d'erreur d'un appel de variable ne donne ni le nom ni la ligne
// ('null' is not a function, at line: 0)
// ERREUR_COMPILATION : SemanticException | 'null' is not a function, at line: 0
int main() {
    int a;
    a = 1;
    a();
}
