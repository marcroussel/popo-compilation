// RAPPORT : 2.1.1 - Toutes les instructions écrites telles quelles dans le rapport
// (instructions-expressions sans debug : elles doivent compiler et s'exécuter sans rien afficher)
// ATTENDU :
int main() {
    5 + 3;
    2 * 4;
    10 / 2;
    7 % 3;
    5 + 3 * 2;
    (5 + 3) * 2;
    10 / (2 + 3);
    1 && 0;
    1 || 0;
    !1;
    1 && (0 || 1);
    !(1 && 0);
    5 == 3;
    5 != 3;
    5 < 3;
    5 > 3;
    5 <= 3;
    5 >= 3;
    (5 + 3) == (2 * 4);
    (5 + 3) != (2 * 4);
    (5 + 3) < (2 * 4);
    (5 + 3) > (2 * 4);
    (5 + 3) <= (2 * 4);
    (5 + 3) >= (2 * 4);
    (5 + 3) == (2 * 4) && (5 != 3);
    (5 + 3) != (2 * 4) || (5 < 3);
    !(5 + 3) < (2 * 4);
}
