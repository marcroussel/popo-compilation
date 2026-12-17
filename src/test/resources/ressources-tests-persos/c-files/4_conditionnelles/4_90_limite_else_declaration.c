// RAPPORT : 4.1.2 - LIMITATION : "else int i ;" est accepté alors que ce n'est pas du C valide.
// i est déclaré dans le bloc qui contient le if, et reste utilisable après celui-ci.
// ATTENDU : 7
int main() {
    int a;
    a = 0;
    if (a == 1) {}
    else int i ;
    i = 7;
    debug i;
}
