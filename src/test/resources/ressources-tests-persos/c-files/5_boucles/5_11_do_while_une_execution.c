// RAPPORT : 5.1.1 - do ... while : le corps est exécuté une fois même si la condition est fausse
// ATTENDU : 11
int main() {
    int x;
    x = 10;
    do { x = x + 1 ; debug x ; } while (x < 4);
}
