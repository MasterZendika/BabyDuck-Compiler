grammar BabyDuck;

// ========== REGLAS DEL PARSER (sintaxis) ==========

// Regla inicial del programa
programa : PROGRAM ID SEMICOLON vars? funcs? mainBlock EOF ;

// Bloque principal
mainBlock : MAIN LBRACE statementList? RBRACE END ;

// Declaración de variables
vars : VAR declVar+ ;

declVar : ID (COMMA ID)* COLON type SEMICOLON ;

type : INT | FLOAT | STRING ;

// Declaración de funciones
funcs : funcion+ ;

funcion : (VOID | type) ID LPAREN parametros? RPAREN LBRACE vars? (statementList | block)? RBRACE ;

parametros : ID COLON type (COMMA ID COLON type)* ;

// Lista de sentencias
statementList : statement SEMICOLON (statement SEMICOLON)* ;

// Tipos de sentencias
statement : assign
          | condition
          | cycle
          | fCallStmt
          | print
          | returnStmt
          ;

// Asignación
assign : ID ASSIGN expresion ;

// Sentencia print
print : PRINT LPAREN printArg (COMMA printArg)* RPAREN ;

printArg : expresion | CTE_STRING ;

// Ciclo while
cycle : WHILE LPAREN expresion RPAREN DO block ;

// Condicional if-else
condition : IF LPAREN expresion RPAREN block (ELSE block)? ;

// Bloque de código
block : LBRACE statementList? RBRACE ;

// Llamada a función como sentencia
fCallStmt : ID LPAREN argumentos? RPAREN ;

argumentos : expresion (COMMA expresion)* ;

// Llamada a función en expresión
fCall : ID LPAREN argumentos? RPAREN ;

// Sentencia return
returnStmt : RETURN expresion? ;

// Expresiones
expresion : exp (opRelacional exp)? ;

opRelacional : GT | LT | NE ;

exp : termino (opAditivo termino)* ;

opAditivo : PLUS | MINUS ;

termino : factor (opMultiplicativo factor)* ;

opMultiplicativo : TIMES | DIV ;

factor : LPAREN expresion RPAREN
       | signoOpcional? varCte
       | fCall
       ;

signoOpcional : PLUS | MINUS ;

varCte : ID | cte ;

cte : CTE_INT | CTE_FLOAT ;

// ========== REGLAS DEL LEXER (tokens) ==========

// Palabras reservadas
PROGRAM : 'program' ;
MAIN    : 'main' ;
END     : 'end' ;
VAR     : 'var' ;
INT     : 'int' ;
FLOAT   : 'float' ;
STRING  : 'string' ;
VOID    : 'void' ;
BODY    : 'body' ;
PRINT   : 'print' ;
WHILE   : 'while' ;
DO      : 'do' ;
IF      : 'if' ;
ELSE    : 'else' ;
RETURN  : 'return' ;

// Operadores y símbolos
ASSIGN  : '=' ;
GT      : '>' ;
LT      : '<' ;
NE      : '!=' ;
PLUS    : '+' ;
MINUS   : '-' ;
TIMES   : '*' ;
DIV     : '/' ;

// Separadores
COLON     : ':' ;
SEMICOLON : ';' ;
COMMA     : ',' ;
LPAREN    : '(' ;
RPAREN    : ')' ;
LBRACE    : '{' ;
RBRACE    : '}' ;

// Identificadores y constantes
ID         : [a-zA-Z_] [a-zA-Z0-9_]* ;
CTE_INT    : [0-9]+ ;
CTE_FLOAT  : [0-9]+ '.' [0-9]+ ;
CTE_STRING : '"' (~["\r\n])* '"' ;

// Espacios en blanco (ignorar)
WS : [ \t\r\n]+ -> skip ;

// Comentarios (opcional - no estaba en la especificación original)
COMMENT : '//' ~[\r\n]* -> skip ;
