// CORRECTION : 11 - déclaration avec initialisation (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 5 0 7 8 3 3
int main() {
    int a = 5, b, c = a + 2;
    debug a; debug b; debug c;
    {
        int a = c + 1;
        debug a;
    }
    int d = a = 3;
    debug a; debug d;
}
