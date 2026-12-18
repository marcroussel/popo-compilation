// RAPPORT : 2.1.2 / 4.1 - LIMITATION : pas d'évaluation paresseuse de && dans une condition.
// En C, a / b n'est pas évalué quand b vaut 0 et le programme afficherait 2.
// Ici a / b est quand même calculé : division par zéro, msm plante.
// ERREUR_EXECUTION :
int main() {
    int a, b;
    a = 10;
    b = 0;
    if (b != 0 && a / b > 1) debug 1;
    else debug 2;
}
