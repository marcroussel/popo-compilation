// CORRECTION : 8 - && et || : évaluation paresseuse, résultat 0 ou 1 (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 0 0 0 1 1 0 2 1 1
int main() {
    int a, b;
    b = 0;
    a = 0 && (b = 5);           debug a; debug b;
    a = 1 || (b = 7);           debug b; debug a;
    debug 5 && 3;               // 1 (et non 3)
    debug 0 || 0;
    b = 0;
    if (b == 0 || 10 / b > 1) debug 2;
    debug 7 || 0;
    debug -4 && -4;
}
