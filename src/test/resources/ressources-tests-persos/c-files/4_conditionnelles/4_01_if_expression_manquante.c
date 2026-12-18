// RAPPORT : 4.1.1 - if () a = b;  -> erreur : expression manquante
// ERREUR_COMPILATION : SyntaxException | Constant, identifier or '(' expected
int main() {
    int a , b;
    a = b = 0;
    if () a = b;
}
