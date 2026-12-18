// RAPPORT : 3.1.1 - L'assignation des valeurs d'expressions arithmétiques aux variables locales
// ATTENDU : 8 16 12 1
int main() {
    int a, b, c, d;
    a = 5 + 3;
    b = a * 2;
    c = (a + b) / 2;
    d = !(!( ((b + c) * 2) || (a == 0) && ((c % 4 - 33) >= 0) ));
    debug a;
    debug b;
    debug c;
    debug d;
}
