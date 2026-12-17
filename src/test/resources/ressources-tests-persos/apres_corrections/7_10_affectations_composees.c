// CORRECTION : 13 - +=, -=, *=, /=, %=, ++ et -- (préfixe et suffixe) (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 3 1 10 5 1 5 5 6 6 7 5 1 12
int main() {
    int a, b, c;
    a = 1;
    a += 2;         debug a;
    a -= 2;         debug a;
    a *= 10;        debug a;
    a /= 2;         debug a;
    a %= 4;         debug a;
    b = 5;
    debug b++;      debug b - 1;
    debug b;        debug ++b - 1;
    debug b--;      debug --b;
    c = 1;
    a = b = c += 1;
    debug a + b + c - 5;
    c = 0;
    c += 3 * 4;     debug c;
}
