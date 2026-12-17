// RAPPORT : 4.1.1 - if (a == b) { a = b ; b = a ; }  -> correct
// ATTENDU : 4 5 0
int main() {
    int a , b;
    a = b = 3;
    if (a == b) { a = b + 1 ; b = a + 1 ; }
    debug a;
    debug b;
    if (a == b) { debug 999 ; }
    debug 0;
}
