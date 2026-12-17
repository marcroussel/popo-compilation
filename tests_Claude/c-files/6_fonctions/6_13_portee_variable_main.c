// RAPPORT : 6.1.1 - Une fonction ne voit pas les variables des autres fonctions
// ERREUR_COMPILATION : Unknown symbol: x
int f() {
    return x;
}
int main() {
    int x;
    x = 1;
    debug f();
}
