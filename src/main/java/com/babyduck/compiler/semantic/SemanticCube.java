package com.babyduck.compiler.semantic;

import java.util.HashMap;
import java.util.Map;

/**
 * Cubo Semántico para el compilador Baby_Duck
 * 
 * Esta clase implementa las reglas de compatibilidad entre tipos de datos
 * para cada operador del lenguaje. Permite determinar el tipo resultante
 * de una operación o si la operación es inválida.
 * 
 * @author MasterZendika
 * @version 1.0.0
 */
public class SemanticCube {
    
    // Constantes para tipos de datos
    public static final String INT = "int";
    public static final String FLOAT = "float";
    public static final String STRING = "string";
    public static final String ERROR = "error";
    
    // Constantes para operadores
    public static final String PLUS = "+";
    public static final String MINUS = "-";
    public static final String TIMES = "*";
    public static final String DIV = "/";
    public static final String GT = ">";
    public static final String LT = "<";
    public static final String NE = "!=";
    public static final String ASSIGN = "=";
    
    // Estructura del cubo semántico: Map<operador, Map<tipo1, Map<tipo2, resultado>>>
    private static final Map<String, Map<String, Map<String, String>>> semanticCube;
    
    static {
        semanticCube = new HashMap<>();
        initializeSemanticCube();
    }
    
    /**
     * Inicializa el cubo semántico con todas las reglas de compatibilidad
     */
    private static void initializeSemanticCube() {
        // Operadores aritméticos
        initializeArithmeticOperators();
        
        // Operadores relacionales
        initializeRelationalOperators();
        
        // Operador de asignación
        initializeAssignmentOperator();
    }
    
    /**
     * Inicializa las reglas para operadores aritméticos (+, -, *, /)
     */
    private static void initializeArithmeticOperators() {
        // Operador +
        addRule(PLUS, INT, INT, INT);
        addRule(PLUS, INT, FLOAT, FLOAT);
        addRule(PLUS, FLOAT, INT, FLOAT);
        addRule(PLUS, FLOAT, FLOAT, FLOAT);
        addRule(PLUS, STRING, STRING, STRING);
        
        // Operador -
        addRule(MINUS, INT, INT, INT);
        addRule(MINUS, INT, FLOAT, FLOAT);
        addRule(MINUS, FLOAT, INT, FLOAT);
        addRule(MINUS, FLOAT, FLOAT, FLOAT);
        
        // Operador *
        addRule(TIMES, INT, INT, INT);
        addRule(TIMES, INT, FLOAT, FLOAT);
        addRule(TIMES, FLOAT, INT, FLOAT);
        addRule(TIMES, FLOAT, FLOAT, FLOAT);
        
        // Operador /
        addRule(DIV, INT, INT, FLOAT);
        addRule(DIV, INT, FLOAT, FLOAT);
        addRule(DIV, FLOAT, INT, FLOAT);
        addRule(DIV, FLOAT, FLOAT, FLOAT);
    }
    
    /**
     * Inicializa las reglas para operadores relacionales (>, <, !=)
     */
    private static void initializeRelationalOperators() {
        // Operador >
        addRule(GT, INT, INT, INT);
        addRule(GT, INT, FLOAT, INT);
        addRule(GT, FLOAT, INT, INT);
        addRule(GT, FLOAT, FLOAT, INT);
        
        // Operador <
        addRule(LT, INT, INT, INT);
        addRule(LT, INT, FLOAT, INT);
        addRule(LT, FLOAT, INT, INT);
        addRule(LT, FLOAT, FLOAT, INT);
        
        // Operador !=
        addRule(NE, INT, INT, INT);
        addRule(NE, INT, FLOAT, INT);
        addRule(NE, FLOAT, INT, INT);
        addRule(NE, FLOAT, FLOAT, INT);
        addRule(NE, STRING, STRING, INT);
    }
    
    /**
     * Inicializa las reglas para el operador de asignación (=)
     */
    private static void initializeAssignmentOperator() {
        addRule(ASSIGN, INT, INT, INT);
        addRule(ASSIGN, FLOAT, FLOAT, INT);
        addRule(ASSIGN, STRING, STRING, INT);
        // Permitir asignación de int a float (promoción de tipo)
        addRule(ASSIGN, FLOAT, INT, INT);
    }
    
    /**
     * Agrega una regla al cubo semántico
     * 
     * @param operator Operador
     * @param leftType Tipo del operando izquierdo
     * @param rightType Tipo del operando derecho
     * @param resultType Tipo resultante
     */
    private static void addRule(String operator, String leftType, String rightType, String resultType) {
        semanticCube.computeIfAbsent(operator, k -> new HashMap<>())
                   .computeIfAbsent(leftType, k -> new HashMap<>())
                   .put(rightType, resultType);
    }
    
    /**
     * Obtiene el tipo resultante de una operación
     * 
     * @param operator Operador
     * @param leftType Tipo del operando izquierdo
     * @param rightType Tipo del operando derecho
     * @return Tipo resultante o "error" si la operación es inválida
     */
    public static String getResultType(String operator, String leftType, String rightType) {
        Map<String, Map<String, String>> operatorMap = semanticCube.get(operator);
        if (operatorMap == null) {
            return ERROR;
        }
        
        Map<String, String> leftTypeMap = operatorMap.get(leftType);
        if (leftTypeMap == null) {
            return ERROR;
        }
        
        String result = leftTypeMap.get(rightType);
        return result != null ? result : ERROR;
    }
    
    /**
     * Verifica si una operación es válida
     * 
     * @param operator Operador
     * @param leftType Tipo del operando izquierdo
     * @param rightType Tipo del operando derecho
     * @return true si la operación es válida, false en caso contrario
     */
    public static boolean isValidOperation(String operator, String leftType, String rightType) {
        return !getResultType(operator, leftType, rightType).equals(ERROR);
    }
    
    /**
     * Obtiene el tipo de una constante basado en su valor
     * 
     * @param value Valor de la constante
     * @return Tipo de la constante
     */
    public static String getConstantType(String value) {
        if (value.startsWith("\"") && value.endsWith("\"")) {
            return STRING;
        }
        
        if (value.contains(".")) {
            try {
                Float.parseFloat(value);
                return FLOAT;
            } catch (NumberFormatException e) {
                return ERROR;
            }
        } else {
            try {
                Integer.parseInt(value);
                return INT;
            } catch (NumberFormatException e) {
                return ERROR;
            }
        }
    }
    
    /**
     * Imprime el cubo semántico completo (para debugging)
     */
    public static void printSemanticCube() {
        System.out.println("=== CUBO SEMÁNTICO ===");
        for (Map.Entry<String, Map<String, Map<String, String>>> operatorEntry : semanticCube.entrySet()) {
            String operator = operatorEntry.getKey();
            System.out.println("Operador: " + operator);
            
            for (Map.Entry<String, Map<String, String>> leftEntry : operatorEntry.getValue().entrySet()) {
                String leftType = leftEntry.getKey();
                
                for (Map.Entry<String, String> rightEntry : leftEntry.getValue().entrySet()) {
                    String rightType = rightEntry.getKey();
                    String resultType = rightEntry.getValue();
                    
                    System.out.printf("  %s %s %s = %s%n", leftType, operator, rightType, resultType);
                }
            }
            System.out.println();
        }
    }
}
