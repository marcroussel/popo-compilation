// RAPPORT : 5.1.1 - Plusieurs boucles (de tous types) les unes à la suite des autres
// ATTENDU : 3 6 5 -1
int main() {
    int x, s;
    x = 0;
    s = 0;
    while (x < 3) x = x + 1;
    debug x;
    for (x = 0; x < 4; x = x + 1) s = s + x;
    debug s;
    do { s = s - 1 ; } while (s > 10);
    debug s;
    while (s > 0) s = s - 2;
    debug s;
}
