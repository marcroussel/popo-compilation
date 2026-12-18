// RAPPORT : 5.1.1 - L'instruction break, dans les trois types de boucles, y compris imbriquées (elle ne fait sortir que de la boucle la plus proche)
// ATTENDU : 3 4 2 1 11 21
int main() {
    int x, i, j;
    x = 0;
    while (1) {
        if (x == 3) break;              // sortie du while
        x = x + 1;
    }
    debug x;
    for (i = 0; i < 10; i = i + 1) {
        if (i == 4) break;              // sortie du for
    }
    debug i;
    x = 0;
    do {
        x = x + 1;
        if (x == 2) break;              // sortie du do ... while
    } while (x < 10);
    debug x;
    for (i = 0; i < 3; i = i + 1) {
        for (j = 0; j < 10; j = j + 1) {
            if (j == 1) break;          // ne sort que du for intérieur
        }
        debug i * 10 + j;
    }
}
