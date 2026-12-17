// RAPPORT : 3.1.2 - LIMITATION : une variable sans valeur assignée récupère ce qui restait dans sa case de la pile.
// Ici, u (dans g) occupe la même case que t (dans f, appelée juste avant) : u vaut 42.
// ATTENDU : 42
int f() {
    int t;
    t = 42;
    return 0;
}
int g() {
    int u;
    return u;
}
int main() {
    f();
    debug g();
}
