// CORRECTION : 15 - break et continue dans les trois types de boucles (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 1 3 5 0 1 2 10 11 20 21 4 2 6 4
int main() {
    int i, j;
    for (i = 0; i < 10; i++) {
        if (i % 2 == 0) continue;
        if (i > 5) break;
        debug i;
    }
    i = 0;
    while (1) {
        if (i == 3) break;
        debug i;
        i++;
    }
    for (i = 1; i <= 2; i++)
        for (j = 0; j < 5; j++) {
            if (j == 2) break;
            debug i * 10 + j;
        }
    i = 0;
    do {
        i++;
        if (i < 4) continue;
        debug i;
    } while (i < 4);
    i = 0;
    do { i = i + 2; if (i == 4) continue; debug i; } while (i < 6);
    debug 4;
}
