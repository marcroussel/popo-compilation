// CORRECTION : 21 - fonctions void et return sans valeur (cf. COORECTIONS_CLAUD.md)
// ATTENDU : 1 2 3 9
void afficher(int a) {
    if (a > 2) return;
    debug a;
}
void rien() { }
int main() {
    afficher(1);
    afficher(2);
    afficher(5);
    rien();
    debug 3;
    debug 9;
}
