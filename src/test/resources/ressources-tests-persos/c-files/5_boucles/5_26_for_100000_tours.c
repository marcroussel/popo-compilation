// RAPPORT : 5.1.1 - Un grand nombre de tours de boucle avec le for (testé jusqu'à 100 000 tours)
// ATTENDU : 100000
int main() {
    int x, n;
    n = 0;
    for (x = 0; x < 100000; x = x + 1) n = n + 1;
    debug n;
}
