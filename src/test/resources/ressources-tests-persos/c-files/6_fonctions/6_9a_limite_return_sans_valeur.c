// RAPPORT : 6.1.2 - LIMITATION : return doit toujours être suivi d'une expression
// ERREUR_COMPILATION : SyntaxException | Constant, identifier or '(' expected
int f() {
    return;
}
int main() {
    debug 1;
}
