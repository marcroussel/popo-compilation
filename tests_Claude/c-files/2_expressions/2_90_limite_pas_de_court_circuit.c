// RAPPORT : 2.1.2 (commentaire) - LIMITATION : && et || évaluent toujours leurs deux membres
// En C, on obtiendrait 0 puis 0 (le membre droit ne serait pas évalué).
// ATTENDU : 5 7
int main() {
    int a, b;
    a = 0;
    b = 0;
    (a = 0) && (b = 5);
    debug b;
    b = 0;
    (a = 1) || (b = 7);
    debug b;
}
