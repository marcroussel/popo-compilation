// RAPPORT : 6.1.2 - LIMITATION : le corps d'une fonction peut être une instruction sans accolades (refusé en C)
// ATTENDU : 2
int f(int a) return a + 1;
int main() {
    debug f(1);
}
