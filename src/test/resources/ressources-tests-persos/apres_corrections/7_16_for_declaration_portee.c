// CORRECTION : 16 - variable déclarée dans un for : visible seulement dans la boucle (cf. COORECTIONS_CLAUD.md)
// ERREUR_COMPILATION : SymbolException | Unknown symbol: i
int main() {
    for (int i = 0; i < 3; i = i + 1) debug i;
    debug i;
}
