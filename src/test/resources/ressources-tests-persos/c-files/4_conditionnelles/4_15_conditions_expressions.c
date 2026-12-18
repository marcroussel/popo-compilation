// RAPPORT : 4.1.1 - Toute expression supportée peut servir de condition (toute valeur non nulle est vraie)
// ATTENDU : 30 40 50 60 70 80 0
int main() {
    int x, y;
    x = 5;
    y = 3;
    if (x > 0 && y > 0) debug 30;
    if (x < 0 || y == 3) debug 40;
    if (!(x == 0)) debug 50;
    if (0) debug 666; else debug 60;
    if (-7) debug 70;
    if (x = 0) debug 666; else debug 80;   // une assignation est aussi une expression
    debug x;
}
