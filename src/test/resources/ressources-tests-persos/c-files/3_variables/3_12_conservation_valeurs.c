// RAPPORT : 3.1.1 - La conservation des valeurs des variables au cours du temps d'exécution
// ATTENDU : 15 30 1
int main() {
    int a, b, c;
    a = 5;
    b = 10;
    c = a + b;          // correct : c vaut 15
    debug c;
    a = 20;
    {
        c = a + b;      // correct : c vaut 30
        debug c;
    }
    b = (c == 30);      // correct : b vaut 1 (true)
    debug b;
}
