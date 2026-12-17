// RAPPORT : 3.1.1 - La destruction des variables locales à la sortie du bloc (partie correcte de l'exemple)
// ATTENDU : 7
int main() {
    int a , c;
    a = c = 0;      // correct
    {
        int b;
        a = 5;
        b = 10;
    }
    c = 2;          // correct
    c = c + a;      // correct
    debug c;
}
