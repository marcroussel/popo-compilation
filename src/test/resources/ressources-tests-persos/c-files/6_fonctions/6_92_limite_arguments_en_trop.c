// RAPPORT : 6.1.2 - LIMITATION : trop d'arguments sont aussi acceptés ; les arguments en trop occupent les cases
// des variables locales (ici c écrase le 2e argument).
// ATTENDU : 8
int f(int a) {
    int c;
    c = 7;
    return a + c;
}
int main() {
    debug f(1, 2, 3);
}
