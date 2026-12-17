// RAPPORT : 5.1.1 - for (x = 0; x < 5; x = x + 1) { ... }  -> correct
// ATTENDU : 0 1 2 3 4 100
int main() {
    int x;
    for (x = 0; x < 5; x = x + 1) { debug x ; }
    debug 100;
}
