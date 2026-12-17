// CORRECTION : 10 - constantes limites, dont -2147483648 (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 2147483647 -2147483647 -2147483648 -2147483648 -10 7 5
int main() {
    int a;
    debug 2147483647;
    debug -2147483647;
    a = -2147483648;
    debug a;
    debug -2147483647 - 1;
    debug -5 * 2;
    debug 2 - -5;
    debug - -5;
}
