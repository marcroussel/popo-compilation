// RAPPORT : 3.1.1 - Le masquage d'une variable d'un bloc parent par une variable de même nom déclarée dans un bloc enfant,
// comme en C. Le a du bloc enfant est une nouvelle variable : le a du bloc parent garde sa valeur.
// ATTENDU : 2 1
int main() {
    int a;
    a = 1;
    {
        int b; // correct
        int a; // accepté : masque le a du bloc parent
        a = 2;
        debug a;
    }
    debug a;
}
