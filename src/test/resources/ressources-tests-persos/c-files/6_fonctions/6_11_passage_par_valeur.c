// RAPPORT : 6.1.1 - Les arguments sont passés par valeur : modifier un paramètre ne modifie pas la variable de l'appelant
// ATTENDU : 10 5
int f(int a) {
    a = a * 2;
    return a;
}
int main() {
    int x;
    x = 5;
    debug f(x);
    debug x;
}
