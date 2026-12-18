// RAPPORT : 5.1.2 - LIMITATION : break est reconnu par l'analyse lexicale mais pas par l'analyse syntaxique
// ERREUR_COMPILATION : SyntaxException | Constant, identifier or '(' expected
int main() {
    int x;
    x = 0;
    while (x < 5) {
        x = x + 1;
        if (x == 3) break;
    }
}
