// RAPPORT : 6.1.1 - Un appel de fonction utilisé comme instruction (sa valeur de retour est ignorée)
// ATTENDU : 4 1
int afficher(int a) {
    debug a;
    return 9;
}
int main() {
    afficher(4);
    debug 1;
}
