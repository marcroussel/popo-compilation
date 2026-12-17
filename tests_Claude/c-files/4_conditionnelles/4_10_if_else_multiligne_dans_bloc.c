// RAPPORT : 4.1.1 - if / else sur plusieurs lignes, dans un bloc  -> correct
// ATTENDU : 1 2 4
int main() {
    int a , b;
    a = b = 0;
    {
        if (a == b) { a = b ; b = a ; debug 1 ;}
        else {a = b + 1 ; b = a ; debug 2 ;}
    }
    b = 3;
    {
        if (a == b) { a = b ; b = a ; debug 1 ;}
        else {a = b + 1 ; b = a ; debug 2 ;}
    }
    debug a;
}
