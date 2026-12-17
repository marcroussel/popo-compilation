// RAPPORT : 5.1.1 - do x = x + 1; while (x < 5)  -> erreur : point-virgule manquant
// ERREUR_COMPILATION : LexicalException | Token 'SEMI' expected
int main() {
    int x;
    x = 0;
    do x = x + 1; while (x < 5)
    debug x;
}
