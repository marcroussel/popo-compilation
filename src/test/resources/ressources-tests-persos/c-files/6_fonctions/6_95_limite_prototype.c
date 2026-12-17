// RAPPORT : 6.1.2 - LIMITATION : "int f();" n'est pas un prototype mais une fonction au corps vide (elle renvoie 0)
// ATTENDU : 0
int f();
int main() {
    debug f();
}
