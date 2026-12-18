// RAPPORT : 6.1.1 - Un appel de fonction est une expression : il peut être utilisé comme argument ou dans un calcul
// ATTENDU : 15 31 1
int add(int a, int b) {
    return a + b;
}
int main() {
    debug add(add(1, 2), add(3, add(4, 5)));
    debug add(1, 2) * 10 + 1;
    debug add(1, 1) == 2;
}
