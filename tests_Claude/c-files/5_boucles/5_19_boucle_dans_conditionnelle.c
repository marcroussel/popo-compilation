// RAPPORT : 5.1.1 - Une boucle dans une conditionnelle
// ATTENDU : 3
int main() {
    int x;
    x = 0;
    if (x == 0) {
        while (x < 3) x = x + 1;
    }
    else debug 99;
    debug x;
}
