// RAPPORT : 6.1.1 - Chaque appel a ses propres variables : les variables de deux fonctions (ou de deux appels) ne se mélangent pas
// ATTENDU : 3 100 6 100
int f(int n) {
    int x;
    x = n * 3;
    return x;
}
int main() {
    int x;
    x = 100;
    debug f(1);
    debug x;
    debug f(2);
    debug x;
}
