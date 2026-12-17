// RAPPORT : 5.1.1 - Une conditionnelle dans une boucle
// ATTENDU : 0 -1 2 -3
int main() {
    int x;
    x = 0;
    while (x < 4) {
        if (x % 2 == 0) debug x;
        else debug -x;
        x = x + 1;
    }
}
