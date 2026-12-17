// RAPPORT : 5.1.2 (commentaire) - CORRIGÉ : deux while imbriqués fonctionnent (étiquettes .loopN distinctes)
// ATTENDU : 0 1 10 11
int main() {
    int i, j;
    i = 0;
    while (i < 2) {
        j = 0;
        while (j < 2) {
            debug i * 10 + j;
            j = j + 1;
        }
        i = i + 1;
    }
}
