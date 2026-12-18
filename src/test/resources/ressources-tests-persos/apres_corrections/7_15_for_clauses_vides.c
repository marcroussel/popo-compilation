// CORRECTION : 16 - for avec des clauses vides (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 3 3 3
int main() {
    int x;
    x = 0;
    for (;;) { x = x + 1; if (x == 3) break; }
    debug x;
    for (x = 0; x < 3;) x = x + 1;
    debug x;
    x = 0;
    for (; x < 3; x = x + 1) ;
    debug x;
}
