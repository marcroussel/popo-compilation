// RAPPORT : 3.1.2 - LIMITATION : l'utilisation d'une variable sans valeur assignée n'est pas détectée
// Le programme compile et a vaut 0 (case de la pile encore jamais utilisée).
// ATTENDU : 0
int main() {
    int a;
    int b;
    b = a;
    debug b;
}
