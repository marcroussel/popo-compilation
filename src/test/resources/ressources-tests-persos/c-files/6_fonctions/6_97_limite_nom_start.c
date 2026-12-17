// RAPPORT : 6.1.2 - LIMITATION : une fonction nommée start a la même étiquette que le point d'entrée du programme
// ERREUR_EXECUTION : invalid label
int start() {
    return 3;
}
int main() {
    debug start();
}
