// RAPPORT : 2.1.2 - LIMITATION : les constantes supérieures à 2147483647 font planter le compilateur
// ERREUR_COMPILATION : NumberFormatException
int main() {
    debug 2147483648;
}
