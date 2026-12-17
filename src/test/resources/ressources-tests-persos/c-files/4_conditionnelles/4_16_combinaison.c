// RAPPORT : 4.1.1 - Toute combinaison des fonctionnalités ci-dessus
// ATTENDU : 12 6
int main() {
    int n, r;
    n = 0;
    r = 0;
    if (n == 0) {
        n = 12;
        if (n % 2 == 0) {
            if (n % 3 == 0) r = 6;
            else r = 2;
        }
        else if (n % 3 == 0) r = 3;
        else r = 1;
    }
    else {
        r = -1;
    }
    debug n;
    debug r;
}
