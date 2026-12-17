// RAPPORT : 3.1.1 - CONTREDIT LE RAPPORT (cf. commentaire) : redéclarer dans un bloc enfant une variable
// du bloc parent est accepté (masquage, comme en C). Le a du bloc enfant est une nouvelle variable.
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
