// RAPPORT : 5.1.1 - while (x < 3) x = x + 1 ;  -> correct
// ATTENDU : 3
int main() {
    int x;
    x = 0;
    while (x < 3) x = x + 1 ;
    debug x;
}
