// RAPPORT : 6.1.1 - Une fonction peut appeler une fonction déclarée plus haut dans le fichier
// ATTENDU : 20
int somme(int a, int b) {
    return a + b;
}
int double_somme(int a, int b) {
    return somme(a, b) * 2;
}
int main() {
    debug double_somme(4, 6);
}
