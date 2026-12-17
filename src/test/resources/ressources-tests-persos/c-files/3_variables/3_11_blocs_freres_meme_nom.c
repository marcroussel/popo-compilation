// RAPPORT : 3.1.1 - La destruction des variables : un même nom peut être redéclaré dans un bloc frère
// ATTENDU : 1 2
int main() {
    {
        int a;
        a = 1;
        debug a;
    }
    {
        int a;
        a = 2;
        debug a;
    }
}
