// CORRECTION : 9 - modulo par une variable nulle : message et arrêt du programme (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 1 Runtime error: division by zero
int main() {
    int b;
    b = 3;
    debug 7 % b;
    b = b - 3;
    debug 7 % b;
}
