// CORRECTION : 10 - 2147483648 sans moins devant est refusé (cf. COORECTIONS_CLAUD.md)
// ERREUR_COMPILATION : SyntaxException | Integer constant too large: 2147483648
int main() {
    debug 1 - 2147483648;
}
