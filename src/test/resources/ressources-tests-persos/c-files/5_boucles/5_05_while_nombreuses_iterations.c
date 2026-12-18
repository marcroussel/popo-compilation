// RAPPORT : 5.1.1 - Un grand nombre de tours de boucle avec le while (testé jusqu'à 100 000 tours)
// ATTENDU : 100000
int main() {
    int x;
    x = 0;
    while (x < 100000) x = x + 1;
    debug x;
}
