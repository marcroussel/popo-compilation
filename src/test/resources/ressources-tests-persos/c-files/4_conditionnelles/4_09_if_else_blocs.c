// RAPPORT : 4.1.1 - if (a == b) { a = b ; b = a ;} else {a = b + 1 ; b = a ;}  -> correct
// ATTENDU : 5 5 1
int main() {
    int a , b;
    a = 0;
    b = 4;
    if (a == b) { a = b ; b = a ;} else {a = b + 1 ; b = a ;}   // branche else
    debug a;
    debug b;
    if (a == b) { a = b ; b = a ; debug 1 ;} else {a = b + 1 ; b = a ; debug 2 ;}   // branche if
}
