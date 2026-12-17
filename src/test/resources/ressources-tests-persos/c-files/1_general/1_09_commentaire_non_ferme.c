// RAPPORT : 1.2.2 - Un commentaire /* non fermé n'est pas signalé comme tel : il avale la fin du fichier,
// et l'erreur obtenue ne parle pas du commentaire.
// ERREUR_COMPILATION : SyntaxException | Constant, identifier or '(' expected
int main() {
    debug 1;
    /* commentaire jamais fermé
    debug 2;
}
