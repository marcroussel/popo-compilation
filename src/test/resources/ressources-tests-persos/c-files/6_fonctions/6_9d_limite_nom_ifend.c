// RAPPORT : 6.1.2 - LIMITATION : une fonction nommée ifend0 a la même étiquette que la fin du premier if
// ERREUR_EXECUTION : invalid label
int ifend0() {
    return 3;
}
int main() {
    if (1) debug 1;
    debug ifend0();
}
