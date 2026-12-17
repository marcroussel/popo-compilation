// RAPPORT : 5.1.2 - LIMITATION : les trois expressions du for sont obligatoires
// ERREUR_COMPILATION : SyntaxException | Constant, identifier or '(' expected
int main() {
    int x;
    x = 0;
    for (;;) x = x + 1;
}
