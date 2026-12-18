// RAPPORT : 2.1.2 - LIMITATION : les constantes supérieures à 2147483647 font planter le compilateur
// ERREUR_COMPILATION : NumberFormatException | For input string
int main() {
    debug 2147483648;
}
