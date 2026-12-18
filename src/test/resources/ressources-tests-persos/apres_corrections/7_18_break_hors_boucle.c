// CORRECTION : 15 - break hors boucle : refusé (cf. COORECTIONS_CLAUD.md)
// ERREUR_COMPILATION : SemanticException | 'break' or 'continue' outside of a loop
int main() {
    if (1) break;
}
