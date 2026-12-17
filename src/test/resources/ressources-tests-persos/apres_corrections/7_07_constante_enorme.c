// CORRECTION : 10 - constante trop grande : erreur au lieu de NumberFormatException (cf. COORECTIONS_CLAUD.md)
// ERREUR_COMPILATION : LexicalException | Integer constant too large: 99999999999999999999999
int main() {
    debug 99999999999999999999999;
}
