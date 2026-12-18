// RAPPORT : 5.1.1 - for (x = 1; x <= 3; x = x + 1) s = s + x ;  -> correct
// ATTENDU : 6 4
int main() {
    int x, s;
    s = 0;
    for (x = 1; x <= 3; x = x + 1) s = s + x ;
    debug s;
    debug x;
}
