// RAPPORT : 6.1.2 - LIMITATION : le nombre d'arguments n'est pas vérifié. Ici, f attend 2 arguments mais en reçoit 1 :
// le programme compile, et b prend une valeur indéterminée (ici 0).
// ATTENDU : 0
int f(int a, int b) {
    int c;
    c = 7;
    return b;
}
int main() {
    debug f(1);
}
