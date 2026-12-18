// CORRECTION : 9 - division par une expression constante nulle : erreur de compilation (cf. COORECTIONS_CLAUD.md)
// ERREUR_COMPILATION : SemanticException | Division by zero, at line: 5
int main() {
    int a;
    a = 5 / (2 * 3 - 6);
}
