// RAPPORT : 5.1.1 - while () x = x + 1;  -> erreur : expression manquante
// ERREUR_COMPILATION : SyntaxException | Constant, identifier or '(' expected
int main() {
    int x;
    x = 0;
    while () x = x + 1;
}
