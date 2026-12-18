// RAPPORT : 4.1.1 - L'imbrication successive de conditionnelles (exemple du rapport, "..." remplacés par des debug)
// ATTENDU : 2 3 5
int main() {
    int a , b;
    a = b = 0;
    if (a == b)  // correct
    {
        if (a == b)
        {
            if (!a == b){ debug 1; }     // (!0) == 0 est faux
            else { debug 2; }
            a = b ;
            b = a ;
            debug 3;
        }
        else {a = b + 1 ; b = a ; debug 4;}
    }
    else a = 3 ;
    debug 5;
}
