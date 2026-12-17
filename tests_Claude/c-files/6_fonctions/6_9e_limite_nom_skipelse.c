// RAPPORT : 6.1.2 - LIMITATION : une fonction nommée skipelse0 a la même étiquette que le else du premier if
// ERREUR_EXECUTION : invalid label
int skipelse0() {
    return 3;
}
int main() {
    if (1) debug 1; else debug 2;
    debug skipelse0();
}
