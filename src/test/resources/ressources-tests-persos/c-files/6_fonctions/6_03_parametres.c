// RAPPORT : 6.1.1 - La déclaration et l'appel d'une fonction à un ou plusieurs paramètres
// ATTENDU : 7 5 10 -1
int identite(int a) {
    return a;
}
int somme(int a, int b) {
    return a + b;
}
int somme4(int a, int b, int c, int d) {
    return a + b + c + d;
}
int main() {
    debug identite(7);
    debug somme(2, 3);
    debug somme4(1, 2, 3, 4);
    debug somme(2, -3);
}
