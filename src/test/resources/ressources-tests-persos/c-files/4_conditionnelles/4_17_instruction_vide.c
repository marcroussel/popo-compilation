// RAPPORT : 4.1.1 - L'instruction vide ";" (par exemple "if (...) ;")
// ATTENDU : 2 1
int main() {
    int a;
    a = 1;
    if (a == 1) ;
    if (a == 2) ; else debug 2;
    ;;
    debug a;
}
