// RAPPORT : 6.1.2 - LIMITATION : une variable locale peut avoir le même nom qu'un paramètre (refusé en C) ;
// elle masque alors le paramètre.
// ATTENDU : 5
int f(int a) {
    int a;
    a = 5;
    return a;
}
int main() {
    debug f(1);
}
