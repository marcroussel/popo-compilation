// RAPPORT : 3.1.2 - -2147483648 n'est pas accepté non plus : 2147483648 est lu avant d'appliquer le moins unaire
// ERREUR_COMPILATION : NumberFormatException | For input string
int main() {
    int a;
    a = -2147483648;
}
