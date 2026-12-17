// CORRECTION : 21 - fonction void qui retourne une valeur : refusée (cf. COORECTIONS_CLAUD.md)
// ERREUR_COMPILATION : SemanticException | Void function 'f' cannot return a value
void f() { return 1; }
int main() { f(); }
