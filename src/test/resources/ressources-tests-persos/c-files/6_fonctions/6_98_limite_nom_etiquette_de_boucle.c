// RAPPORT : 6.1.2 - LIMITATION : une fonction nommée loop0, loopend0, ifend0 ou skipelse0 a la même étiquette
// qu'une boucle ou une conditionnelle générée par le compilateur
// ERREUR_EXECUTION : invalid label
int loop0() {
    return 3;
}
int main() {
    int i;
    i = 0;
    while (i < 1) i = i + 1;
    debug loop0();
}
