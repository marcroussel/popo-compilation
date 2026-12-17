// CORRECTION : 21 - fonction void dans une expression : refusée (cf. COORECTIONS_CLAUD.md)
// ERREUR_COMPILATION : Void function 'f' used in an expression
void f() { }
int main() {
    debug f() + 1;
}
