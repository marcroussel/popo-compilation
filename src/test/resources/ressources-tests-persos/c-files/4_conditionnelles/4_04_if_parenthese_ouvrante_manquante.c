// RAPPORT : 4.1.1 - if a == b) a = b;  -> erreur : parenthèse manquante
// ERREUR_COMPILATION : LexicalException | Token 'LPAREN' expected
int main() {
    int a , b;
    a = b = 0;
    if a == b) a = b;
}
