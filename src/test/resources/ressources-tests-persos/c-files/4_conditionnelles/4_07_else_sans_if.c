// RAPPORT : 4.1.1 - else ...;  -> erreur : pas de bloc if précédant le else
// ERREUR_COMPILATION : SyntaxException | Constant, identifier or '(' expected
int main() {
    int a , b;
    a = b = 0;
    else a = b;
}
