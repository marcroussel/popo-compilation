// RAPPORT : 5.1.1 - Déclaration de variables locales dans le corps d'une boucle
// ATTENDU : 0 2 4
int main() {
    int x;
    x = 0;
    while (x < 3) {
        int t;
        t = x * 2;
        debug t;
        x = x + 1;
    }
}
