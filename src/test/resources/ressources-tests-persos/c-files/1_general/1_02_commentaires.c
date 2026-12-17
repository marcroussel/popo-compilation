// RAPPORT : 1.2.1 - Les commentaires sur une ligne (//) et sur plusieurs lignes (/* ... */) sont ignorés
// ATTENDU : 1 2 3
/* commentaire
   sur plusieurs
   lignes */
int main() {          // commentaire en fin de ligne
    debug 1;          /* commentaire */ debug 2;
    // debug 999;
    /* debug 999; */
    debug /* au milieu d'une instruction */ 3;
}
// commentaire à la fin du fichier
