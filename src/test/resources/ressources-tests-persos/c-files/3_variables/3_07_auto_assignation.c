// RAPPORT : 3.1.1 - L'utilisation d'une même variable locale dans sa propre assignation
// ATTENDU : 9 81
int main() {
    int a;
    a = 8;
    a = a + 1;
    debug a;
    a = a * a;
    debug a;
}
