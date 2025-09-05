package com.babyduck.compiler;

import com.babyduck.compiler.semantic.SemanticCube;
import com.babyduck.compiler.semantic.FunctionDirectory;
import com.babyduck.compiler.semantic.Function;
import com.babyduck.compiler.semantic.Variable;
import com.babyduck.grammar.BabyDuckLexer;
import com.babyduck.grammar.BabyDuckParser;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;

/**
 * Clase de pruebas manuales para el compilador Baby_Duck
 *
 * Esta clase contiene pruebas para verificar el correcto funcionamiento
 * de las fases de análisis léxico, sintáctico y semántico.
 *
 * @author MasterZendika
 * @version 1.0.0
 */
public class TestBabyDuckManual {

    public static void main(String[] args) {
        System.out.println("=== PRUEBAS MANUALES DEL COMPILADOR BABY_DUCK ===\n");

        // Pruebas de análisis léxico y sintáctico
        testLexicalAndSyntactic();

        // Pruebas del cubo semántico
        testSemanticCube();

        // Pruebas del directorio de funciones
        testFunctionDirectory();

        // Pruebas de tabla de variables
        testVariableTable();

        System.out.println("\n=== TODAS LAS PRUEBAS COMPLETADAS ===");
    }

    /**
     * Pruebas de análisis léxico y sintáctico
     */
    private static void testLexicalAndSyntactic() {
        System.out.println("=== PRUEBAS LÉXICAS Y SINTÁCTICAS ===");

        // Prueba de entrada válida
        runTest("Test Valid Input",
                "program test; main { } end",
                false);

        // Prueba de error sintáctico
        runTest("Test Syntax Error",
                "program test main { } end",
                true);

        // Prueba de error léxico
        runTest("Test Lexical Error",
                "program test; main { x = 3.14.5; } end",
                true);

        // Prueba de múltiples declaraciones
        runTest("Test Multiple Declarations",
                "program test; var x, y : int; main { x = 5; y = 10; } end",
                false);

        // Prueba de operación no soportada
        runTest("Test Unsupported Operation",
                "program test; var x : int; main { x = 5 % 2; } end",
                true);
    }

    /**
     * Ejecuta una prueba individual
     *
     * @param testName Nombre de la prueba
     * @param input Entrada a probar
     * @param expectError Si se espera un error
     */
    private static void runTest(String testName, String input, boolean expectError) {
        try {
            CharStream inputStream = CharStreams.fromString(input);
            BabyDuckLexer lexer = new BabyDuckLexer(inputStream);

            // Capturar errores léxicos
            BabyDuckErrorListener lexerErrorListener = new BabyDuckErrorListener("LEXER");
            lexer.removeErrorListeners();
            lexer.addErrorListener(lexerErrorListener);

            CommonTokenStream tokens = new CommonTokenStream(lexer);
            BabyDuckParser parser = new BabyDuckParser(tokens);

            // Capturar errores sintácticos
            BabyDuckErrorListener parserErrorListener = new BabyDuckErrorListener("PARSER");
            parser.removeErrorListeners();
            parser.addErrorListener(parserErrorListener);

            // Forzar tokenización
            tokens.fill();

            // Parsear
            ParseTree tree = parser.programa();

            // Verificar que el árbol se generó correctamente
            boolean hasParseTree = (tree != null);
            boolean hasErrors = lexerErrorListener.hasErrors() || parserErrorListener.hasErrors();

            if (expectError == hasErrors) {
                System.out.println(testName + ": PASSED");
                if (hasParseTree && !hasErrors) {
                    System.out.println("  ✅ Árbol de análisis generado correctamente");
                }
            } else {
                System.out.println(testName + ": FAILED");
                System.out.println("  Expected error: " + expectError + ", Got error: " + hasErrors);
                System.out.println("  Parse tree generated: " + hasParseTree);
                if (hasErrors) {
                    System.out.println("  Errores encontrados:");
                    lexerErrorListener.printErrors();
                    parserErrorListener.printErrors();
                }
            }

        } catch (Exception e) {
            if (expectError) {
                System.out.println(testName + ": PASSED (Exception expected)");
            } else {
                System.out.println(testName + ": FAILED (Unexpected exception: " + e.getMessage() + ")");
            }
        }
    }

    /**
     * Pruebas del cubo semántico
     */
    private static void testSemanticCube() {
        System.out.println("\n=== PRUEBAS DEL CUBO SEMÁNTICO ===");

        // Prueba operación válida: int + int = int
        String result1 = SemanticCube.getResultType("+", "int", "int");
        if ("int".equals(result1)) {
            System.out.println("Test Semantic Cube (int + int): PASSED");
        } else {
            System.out.println("Test Semantic Cube (int + int): FAILED - Expected: int, Got: " + result1);
        }

        // Prueba operación inválida: int + string = error
        String result2 = SemanticCube.getResultType("+", "int", "string");
        if ("error".equals(result2)) {
            System.out.println("Test Semantic Cube (int + string): PASSED");
        } else {
            System.out.println("Test Semantic Cube (int + string): FAILED - Expected: error, Got: " + result2);
        }

        // Prueba operación válida: string + string = string
        String result3 = SemanticCube.getResultType("+", "string", "string");
        if ("string".equals(result3)) {
            System.out.println("Test Semantic Cube (string + string): PASSED");
        } else {
            System.out.println("Test Semantic Cube (string + string): FAILED - Expected: string, Got: " + result3);
        }

        // Prueba operación relacional: int > float = int
        String result4 = SemanticCube.getResultType(">", "int", "float");
        if ("int".equals(result4)) {
            System.out.println("Test Semantic Cube (int > float): PASSED");
        } else {
            System.out.println("Test Semantic Cube (int > float): FAILED - Expected: int, Got: " + result4);
        }

        // Prueba división: int / int = float
        String result5 = SemanticCube.getResultType("/", "int", "int");
        if ("float".equals(result5)) {
            System.out.println("Test Semantic Cube (int / int): PASSED");
        } else {
            System.out.println("Test Semantic Cube (int / int): FAILED - Expected: float, Got: " + result5);
        }
    }

    /**
     * Pruebas del directorio de funciones
     */
    private static void testFunctionDirectory() {
        System.out.println("\n=== PRUEBAS DEL DIRECTORIO DE FUNCIONES ===");

        FunctionDirectory directory = new FunctionDirectory();

        // Prueba agregar función
        try {
            Function testFunc = new Function("testFunction", "void");
            directory.addFunction(testFunc);

            if (directory.hasFunction("testFunction")) {
                System.out.println("Test Function Directory (Add Function): PASSED");
            } else {
                System.out.println("Test Function Directory (Add Function): FAILED");
            }
        } catch (Exception e) {
            System.out.println("Test Function Directory (Add Function): FAILED - " + e.getMessage());
        }

        // Prueba función duplicada
        try {
            Function duplicateFunc = new Function("testFunction", "void");
            directory.addFunction(duplicateFunc);
            System.out.println("Test Function Directory (Duplicate Function): FAILED - Should have thrown exception");
        } catch (RuntimeException e) {
            System.out.println("Test Function Directory (Duplicate Function): PASSED");
        } catch (Exception e) {
            System.out.println("Test Function Directory (Duplicate Function): FAILED - Wrong exception type");
        }
    }

    /**
     * Pruebas de tabla de variables
     */
    private static void testVariableTable() {
        System.out.println("\n=== PRUEBAS DE TABLA DE VARIABLES ===");

        Function testFunction = new Function("testFunc", "void");

        // Prueba agregar variables
        try {
            Variable var1 = new Variable("x", "int", "testFunc");
            Variable var2 = new Variable("y", "float", "testFunc");

            testFunction.addLocalVariable(var1);
            testFunction.addLocalVariable(var2);

            if (testFunction.hasLocalVariable("x") && testFunction.hasLocalVariable("y")) {
                System.out.println("Test Variable Table (Add Variables): PASSED");
            } else {
                System.out.println("Test Variable Table (Add Variables): FAILED");
            }
        } catch (Exception e) {
            System.out.println("Test Variable Table (Add Variables): FAILED - " + e.getMessage());
        }

        // Prueba variable duplicada
        try {
            Variable duplicateVar = new Variable("x", "int", "testFunc");
            testFunction.addLocalVariable(duplicateVar);
            System.out.println("Test Variable Table (Duplicate Variable): FAILED - Should have thrown exception");
        } catch (RuntimeException e) {
            System.out.println("Test Variable Table (Duplicate Variable): PASSED");
        } catch (Exception e) {
            System.out.println("Test Variable Table (Duplicate Variable): FAILED - Wrong exception type");
        }
    }
}
