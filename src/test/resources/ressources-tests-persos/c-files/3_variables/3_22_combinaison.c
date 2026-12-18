// RAPPORT : 3.1.1 - Toute combinaison des fonctionnalités ci-dessus
// ATTENDU : 4 4 4 1
int main() {
    int x, y;
    x = y = 3 * (2 + 1);        // x = y = 9
    {
        int z;
        z = x = x - y + 4;      // x = z = 4
        {
            int w;
            w = z * x + y;      // w = 25
            y = w % 7;          // y = 4
        }
        debug z;
    }
    debug x;
    debug y;
    debug (x == y) && (x != 0);
}
