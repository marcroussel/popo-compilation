// RAPPORT : 3.1.1 - L'assignation de valeurs démesurément grandes aux variables locales
// (-2147483647 est aussi accepté : c'est la plus petite valeur que l'on peut écrire)
// ATTENDU : 2147483647 -2147483646 -2147483647
int main() {
    int a, b, c;
    a = 2147483647;
    b = -2147483646;
    c = -2147483647;
    debug a;
    debug b;
    debug c;
}
