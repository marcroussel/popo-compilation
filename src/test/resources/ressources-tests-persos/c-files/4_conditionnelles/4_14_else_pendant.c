// RAPPORT : 4.1.1 - Le else se rattache au if le plus proche (comme en C)
// ATTENDU : 20 30
int main() {
    int a;
    a = 1;
    if (a == 1)
        if (a == 2) debug 10;
        else debug 20;
    debug 30;
}
