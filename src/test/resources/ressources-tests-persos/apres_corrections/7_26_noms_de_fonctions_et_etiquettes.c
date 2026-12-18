// CORRECTION : 20 - noms de fonctions égaux aux étiquettes générées (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 1 2 3 4 5 6 7 0
int start() { return 1; }
int loop0() { return 2; }
int loopend0() { return 3; }
int ifend0() { return 4; }
int skipelse0() { return 5; }
int f_main() { return 6; }
int divzero() { return 7; }
int main() {
    int i;
    for (i = 0; i < 1; i++) if (i) debug 0; else debug start();
    debug loop0(); debug loopend0(); debug ifend0(); debug skipelse0(); debug f_main(); debug divzero();
    debug 0 && 1;
}
