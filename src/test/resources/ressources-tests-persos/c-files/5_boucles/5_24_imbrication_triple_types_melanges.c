// RAPPORT : 5.1.1 - L'imbrication de boucles, quel que soit leur type : un do ... while dans un while dans un for (3 * 4 * 5 = 60 tours, exemple du rapport)
// ATTENDU : 0 1 2 60 0
int main() {
    int i, j, k, n;
    n = 0;
    for (i = 0; i < 3; i = i + 1) {
        j = 0;
        while (j < 4) {
            k = 0;
            do { n = n + 1; k = k + 1; } while (k < 5);
            j = j + 1;
        }
        debug i;
    }
    debug n;
    while (i > 0) { do i = i - 1; while (i > 100); }
    debug i;
}
