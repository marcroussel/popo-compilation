// RAPPORT : 5.1.2 (commentaire) - CORRIGÉ : deux for imbriqués fonctionnent
// ATTENDU : 0 1 10 11
int main() {
    int i, j;
    for (i = 0; i < 2; i = i + 1)
        for (j = 0; j < 2; j = j + 1)
            debug i * 10 + j;
}
