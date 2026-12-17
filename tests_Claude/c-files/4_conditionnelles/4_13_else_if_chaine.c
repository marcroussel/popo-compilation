// RAPPORT : 4.1.1 - Les chaînes de else if
// ATTENDU : 3 4
int main() {
    int x;
    x = 5;
    if (x == 1) { debug 1; }
    else if (x == 2) { debug 2; }
    else if (x == 5) { debug 3; }
    else { debug 4; }
    x = 9;
    if (x == 1) debug 1;
    else if (x == 2) debug 2;
    else if (x == 5) debug 3;
    else debug 4;
}
