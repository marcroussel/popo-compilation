// RAPPORT : 3.1.1 - L'assignation de valeurs à des variables locales dans des blocs imbriqués
// ATTENDU : 15 20 25 15 20 15
int main() {
    int a;
    {
        int b;
        a = 5;      // correct
        b = 10;     // correct
        {
            int c;
            a = 15; // correct
            b = 20; // correct
            c = 25; // correct
            debug a;
            debug b;
            debug c;
        }
        debug a;
        debug b;
    }
    debug a;
}
