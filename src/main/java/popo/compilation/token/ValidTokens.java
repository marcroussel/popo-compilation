package popo.compilation.token;

public enum ValidTokens {

    // Fin de flux
    EOS,

    // Constantes et identificateurs
    CONST,      // ex: 42
    IDENT,      // ex: nomDeVariable

    // Opérateurs arithmétiques
    PLUS,       // +
    MINUS,      // -
    MUL,        // *  
    DIV,        // /  
    MOD,        // % 
    AMP,        // &  (ET binaire)

    // Comparateurs
    LT,         // <
    GT,         // >
    LE,         // <=
    GE,         // >=
    EQ,         // ==
    NEQ,        // !=
    ASSIGN,     // =  

    // Portes logiques
    AND,        // &&
    OR,         // ||
    NOT,        // !

    // Repérages / délimiteurs
    LPAREN,     // (
    RPAREN,     // )
    LBRACKET,   // [
    RBRACKET,   // ]
    LBRACE,     // {
    RBRACE,     // }
    DQOT,       // "
    SQOT,       // '
    SEMI,       // ;
    COMMA,      // ,
    COLON,      // :
    DOT,        // .

    // Mots-clés
    IF,
    ELSE,
    FOR,
    WHILE,
    DO,
    VOID,
    CONTINUE,
    BREAK,
    RETURN,
    DEBUG,
    DROP,

    // Type de déclaration
    INT
}