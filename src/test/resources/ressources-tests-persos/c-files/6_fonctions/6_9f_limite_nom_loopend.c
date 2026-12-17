// RAPPORT : 6.1.2 - LIMITATION : une fonction nommée loopend0 a la même étiquette que la fin de la première boucle
// ERREUR_EXECUTION : invalid label
int loopend0() {
    return 3;
}
int main() {
    int i;
    i = 0;
    while (i < 1) i = i + 1;
    debug loopend0();
}
