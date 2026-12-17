// RAPPORT : 2.1 - '!' est uniquement un opérateur unaire : "5 ! 3" est refusé
// ERREUR_COMPILATION : LexicalException | Token 'SEMI' expected, but 'NOT' found
int main() {
    debug 5 ! 3;
}
