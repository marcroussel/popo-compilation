// RAPPORT : 3.1.2 (commentaire) - Une variable ne peut plus être déclarée en dehors d'une fonction :
// "int a;" est lu comme le début d'une fonction, et la parenthèse est attendue (pas de variable globale)
// ERREUR_COMPILATION : LexicalException | Token 'LPAREN' expected, but 'SEMI' found
int a;
int main() {
    debug 1;
}
