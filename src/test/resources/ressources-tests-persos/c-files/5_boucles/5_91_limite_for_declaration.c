// RAPPORT : 5.1.2 - LIMITATION : pas de déclaration dans l'initialisation du for
// ERREUR_COMPILATION : SyntaxException | Constant, identifier or '(' expected
int main() {
    for (int i = 0; i < 3; i = i + 1) debug i;
}
