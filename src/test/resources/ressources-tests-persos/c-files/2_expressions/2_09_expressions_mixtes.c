// RAPPORT : 2.1.1 - Les expressions combinées avec des opérateurs arithmétiques, logiques et de comparaison
// Remarque : !(5 + 3) < (2 * 4) est lu (!(5 + 3)) < (2 * 4) = 0 < 8 = 1, comme en C
// ATTENDU : 1 0 1
int main() {
    debug (5 + 3) == (2 * 4) && (5 != 3);
    debug (5 + 3) != (2 * 4) || (5 < 3);
    debug !(5 + 3) < (2 * 4);
}
