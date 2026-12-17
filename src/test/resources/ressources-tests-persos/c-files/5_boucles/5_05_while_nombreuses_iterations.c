// RAPPORT : 5.1.1 - while avec un grand nombre de tours (pas de débordement de pile)
// ATTENDU : 100000
int main() {
    int x;
    x = 0;
    while (x < 100000) x = x + 1;
    debug x;
}
