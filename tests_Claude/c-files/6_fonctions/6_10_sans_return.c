// RAPPORT : 6.1.1 - Une fonction qui se termine sans return renvoie 0
// ATTENDU : 0
int f(int a) {
    a = a + 1;
}
int main() {
    debug f(3);
}
