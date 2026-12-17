// RAPPORT : 5.1.1 - for (x = 0, x < 3, x = x + 1)  -> erreur : ';' attendus
// ERREUR_COMPILATION : LexicalException | Token 'SEMI' expected
int main() {
    int x;
    for (x = 0, x < 3, x = x + 1) debug x;
}
