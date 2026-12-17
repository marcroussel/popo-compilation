// RAPPORT : 5.1.1 - do { ... } sans while  -> erreur
// ERREUR_COMPILATION : LexicalException | Token 'WHILE' expected
int main() {
    int x;
    x = 0;
    do { x = x + 1 ; } (x < 5);
}
