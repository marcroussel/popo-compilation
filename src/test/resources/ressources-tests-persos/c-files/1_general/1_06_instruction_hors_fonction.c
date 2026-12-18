// RAPPORT : 1.2.2 - Une instruction en dehors de toute fonction est refusée
// ERREUR_COMPILATION : LexicalException | Token 'INT' expected, but 'DEBUG' found
debug 5;
int main() {
    debug 1;
}
