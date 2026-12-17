// CORRECTION : 14 - déclaration comme instruction d'un if : refusée (cf. COORECTIONS_CLAUD.md)
// ERREUR_COMPILATION : SyntaxException | Declaration not allowed here
int main() {
    int a;
    a = 1;
    if (a) int b;
}
