// RAPPORT : 5.1.1 - do ... while : le corps est exécuté une fois par test, le test ayant lieu après chaque tour
// ATTENDU : 1 2 3 4
int main() {
    int x;
    x = 0;
    do { x = x + 1 ; debug x ; } while (x < 4);
}
