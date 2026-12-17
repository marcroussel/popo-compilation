// RAPPORT : 4.1.1 - if (a == b) a = b ;  -> correct (entrée ou non selon la condition)
// ATTENDU : 5 5
int main() {
    int a , b;
    a = b = 0;
    if (a == b) a = b + 5 ;     // condition vraie : a vaut 5
    debug a;
    if (a == b) a = 100 ;       // condition fausse : a reste à 5
    debug a;
}
