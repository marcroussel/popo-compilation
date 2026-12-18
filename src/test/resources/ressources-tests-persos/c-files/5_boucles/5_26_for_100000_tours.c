// RAPPORT : 5.1.2 (commentaire) - CORRIGÉ : le for ne laisse plus de valeur sur la pile, 100 000 tours fonctionnent
// ATTENDU : 100000
int main() {
    int x, n;
    n = 0;
    for (x = 0; x < 100000; x = x + 1) n = n + 1;
    debug n;
}
