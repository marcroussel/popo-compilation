// RAPPORT : 3.1.2 - Une constante supérieure à 2147483647 fait planter le compilateur
// ERREUR_COMPILATION : NumberFormatException | For input string
int main() {
    int a;
    a = 2147483648;
}
