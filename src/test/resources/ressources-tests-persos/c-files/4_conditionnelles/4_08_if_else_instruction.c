// RAPPORT : 4.1.1 - if (a == b) { a = b ; b = a ;} else a = b + 1 ;  -> correct
// ATTENDU : 1 0 8
int main() {
    int a , b;
    a = b = 0;
    if (a == b) { a = b ; b = a ; debug 1 ;} else a = b + 1 ;   // branche if
    debug a;
    b = 7;
    if (a == b) { a = b ; b = a ;} else a = b + 1 ;             // branche else
    debug a;
}
