// RAPPORT : 5.1.1 - while (x < 5) { ... }  -> correct
// ATTENDU : 0 1 2 3 4 100
int main() {
    int x;
    x = 0;
    while (x < 5) { debug x ; x = x + 1 ; }
    debug 100;
}
