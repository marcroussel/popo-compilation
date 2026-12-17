// RAPPORT : 5.1.2 (commentaire) - CORRIGÉ : le corps du do ... while n'est exécuté qu'une fois par test
// ATTENDU : 1 2 3 4
int main() {
    int x;
    x = 0;
    do { x = x + 1 ; debug x ; } while (x < 4);
}
