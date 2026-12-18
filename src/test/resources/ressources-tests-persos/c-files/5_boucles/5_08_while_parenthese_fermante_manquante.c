// RAPPORT : 5.1.1 - while (x < 3 x = x + 1;  -> erreur : parenthèse manquante
// ERREUR_COMPILATION : LexicalException | Token 'RPAREN' expected
int main() {
    int x;
    x = 0;
    while (x < 3 x = x + 1;
}
