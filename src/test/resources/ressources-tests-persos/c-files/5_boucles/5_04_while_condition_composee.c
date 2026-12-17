// RAPPORT : 5.1.1 - while avec une condition composée (&&, !, ...)
// ATTENDU : 0 1 2 3
int main() {
    int x;
    x = 0;
    while (x < 10 && !(x == 3)) { debug x ; x = x + 1 ; }
    debug x;
}
