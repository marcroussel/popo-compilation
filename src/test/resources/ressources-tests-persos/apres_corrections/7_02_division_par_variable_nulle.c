// CORRECTION : 9 - division par une variable nulle : message et arrêt du programme (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 5 Runtime error: division by zero
int main() {
    int a, b;
    a = 10; b = 2;
    debug a / b;
    b = 0;
    debug a / b;
    debug 999;
}
