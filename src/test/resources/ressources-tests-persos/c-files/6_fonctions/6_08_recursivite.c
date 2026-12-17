// RAPPORT : 6.1.1 - La récursivité (une fonction qui s'appelle elle-même)
// ATTENDU : 120 3628800 55
int fact(int n) {
    if (n <= 1) return 1;
    return n * fact(n - 1);
}
int fib(int n) {
    if (n < 2) return n;
    return fib(n - 1) + fib(n - 2);
}
int main() {
    debug fact(5);
    debug fact(10);
    debug fib(10);
}
