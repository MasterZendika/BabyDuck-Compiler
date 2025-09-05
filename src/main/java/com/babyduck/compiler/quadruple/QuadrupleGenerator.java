package com.babyduck.compiler.quadruple;

import com.babyduck.compiler.semantic.SemanticCube;
import com.babyduck.compiler.memory.VirtualAddressManager;

import java.util.*;

// Generador de cuádruplos para Baby_Duck
public class QuadrupleGenerator {

    private final Stack<String> operatorStack;
    private final Stack<String> operandStack;
    private final Stack<String> typeStack;
    private final List<Quadruple> quadrupleList;
    private final VirtualAddressManager addressManager;
    private final AddressNameMapper nameMapper;

    private int temporalCounter;
    private int quadrupleCounter;

    // Precedencia de operadores
    private static final Map<String, Integer> PRECEDENCE;

    static {
        PRECEDENCE = new HashMap<>();
        PRECEDENCE.put("(", 0);
        PRECEDENCE.put(")", 0);
        PRECEDENCE.put("!=", 1);
        PRECEDENCE.put(">", 1);
        PRECEDENCE.put("<", 1);
        PRECEDENCE.put("+", 2);
        PRECEDENCE.put("-", 2);
        PRECEDENCE.put("*", 3);
        PRECEDENCE.put("/", 3);
    }

    public QuadrupleGenerator() {
        this.operatorStack = new Stack<>();
        this.operandStack = new Stack<>();
        this.typeStack = new Stack<>();
        this.quadrupleList = new ArrayList<>();
        this.addressManager = new VirtualAddressManager();
        this.nameMapper = new AddressNameMapper();
        this.temporalCounter = 1;
        this.quadrupleCounter = 0;
    }

    public QuadrupleGenerator(VirtualAddressManager addressManager) {
        this.operatorStack = new Stack<>();
        this.operandStack = new Stack<>();
        this.typeStack = new Stack<>();
        this.quadrupleList = new ArrayList<>();
        this.addressManager = addressManager;
        this.nameMapper = new AddressNameMapper();
        this.temporalCounter = 1;
        this.quadrupleCounter = 0;
    }

    /**
     * Agrega un operando a la pila
     *
     * @param operand Operando a agregar
     * @param type Tipo del operando
     */
    public void pushOperand(String operand, String type) {
        operandStack.push(operand);
        typeStack.push(type);
    }

    /**
     * Agrega un operador a la pila
     *
     * @param operator Operador a agregar
     */
    public void pushOperator(String operator) {
        operatorStack.push(operator);
    }

    /**
     * Procesa operadores con mayor o igual precedencia
     *
     * @param currentOperator Operador actual
     */
    public void processOperator(String currentOperator) {
        int currentPrecedence = PRECEDENCE.getOrDefault(currentOperator, 0);

        while (!operatorStack.isEmpty() &&
               !operatorStack.peek().equals("(") &&
               PRECEDENCE.getOrDefault(operatorStack.peek(), 0) >= currentPrecedence) {
            generateQuadruple();
        }

        operatorStack.push(currentOperator);
    }

    /**
     * Procesa un paréntesis izquierdo
     */
    public void processLeftParenthesis() {
        operatorStack.push("(");
    }

    /**
     * Procesa un paréntesis derecho
     */
    public void processRightParenthesis() {
        while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")) {
            generateQuadruple();
        }

        if (!operatorStack.isEmpty() && operatorStack.peek().equals("(")) {
            operatorStack.pop(); // Remover el paréntesis izquierdo
        }
    }

    /**
     * Finaliza el procesamiento de una expresión
     */
    public void finishExpression() {
        while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")) {
            generateQuadruple();
        }
    }

    /**
     * Genera un cuádruplo para la operación en la cima de las pilas
     */
    private void generateQuadruple() {
        if (operatorStack.isEmpty() || operandStack.size() < 2 || typeStack.size() < 2) {
            return;
        }

        String operator = operatorStack.pop();
        String rightOperand = operandStack.pop();
        String rightType = typeStack.pop();
        String leftOperand = operandStack.pop();
        String leftType = typeStack.pop();

        // Verificar compatibilidad de tipos
        String resultType = SemanticCube.getResultType(operator, leftType, rightType);
        if (resultType.equals(SemanticCube.ERROR)) {
            // En lugar de lanzar excepción, devolver sin generar cuádruplo
            // El error será manejado por el SemanticListener
            operandStack.push("ERROR");
            typeStack.push(SemanticCube.ERROR);
            return;
        }

        // Asignar dirección virtual para la temporal
        int temporalAddress = addressManager.assignTemporalAddress(resultType);

        // Registrar la temporal en el mapper
        nameMapper.registerTemporal(temporalAddress);

        // Crear y agregar cuádruplo con direcciones virtuales
        Quadruple quadruple = new Quadruple(operator,
            Integer.parseInt(leftOperand),
            Integer.parseInt(rightOperand),
            temporalAddress,
            quadrupleCounter++);

        // Asignar nombres legibles al cuádruplo
        quadruple.setOperand1Name(nameMapper.getName(Integer.parseInt(leftOperand)));
        quadruple.setOperand2Name(nameMapper.getName(Integer.parseInt(rightOperand)));
        quadruple.setResultName(nameMapper.getName(temporalAddress));

        quadrupleList.add(quadruple);

        // Empujar la dirección temporal a las pilas
        operandStack.push(String.valueOf(temporalAddress));
        typeStack.push(resultType);
    }

    /**
     * Genera un cuádruplo de asignación
     *
     * @param targetVariable Variable destino
     * @param targetType Tipo de la variable destino
     */
    public void generateAssignment(String targetVariable, String targetType) {
        if (operandStack.isEmpty() || typeStack.isEmpty()) {
            throw new RuntimeException("Error interno: No hay expresión para asignar");
        }

        String sourceOperand = operandStack.pop();
        String sourceType = typeStack.pop();

        // Verificar compatibilidad de tipos para asignación
        String resultType = SemanticCube.getResultType("=", targetType, sourceType);
        if (resultType.equals(SemanticCube.ERROR)) {
            return;
        }

        // Obtener dirección de la variable destino
        // Buscar en el directorio de funciones para obtener la dirección
        int targetAddress = getVariableAddress(targetVariable);

        // Crear cuádruplo de asignación con direcciones virtuales
        Quadruple quadruple = new Quadruple("=", Integer.parseInt(sourceOperand), -1, targetAddress, quadrupleCounter++);
        quadrupleList.add(quadruple);
    }

    /**
     * Genera un cuádruplo de asignación con dirección virtual específica
     *
     * @param targetAddress Dirección virtual de la variable destino
     * @param targetType Tipo de la variable destino
     */
    public void generateAssignmentWithAddress(int targetAddress, String targetType) {
        if (operandStack.isEmpty() || typeStack.isEmpty()) {
            throw new RuntimeException("Error interno: No hay expresión para asignar");
        }

        String sourceOperand = operandStack.pop();
        String sourceType = typeStack.pop();

        // Verificar compatibilidad de tipos para asignación
        String resultType = SemanticCube.getResultType("=", targetType, sourceType);
        if (resultType.equals(SemanticCube.ERROR)) {
            return;
        }

        // Crear cuádruplo de asignación con direcciones virtuales
        Quadruple quadruple = new Quadruple("=", Integer.parseInt(sourceOperand), -1, targetAddress, quadrupleCounter++);

        // Asignar nombres legibles al cuádruplo
        quadruple.setOperand1Name(nameMapper.getName(Integer.parseInt(sourceOperand)));
        quadruple.setResultName(nameMapper.getName(targetAddress));

        quadrupleList.add(quadruple);
    }

    /**
     * Obtiene la dirección virtual de una variable
     */
    private int getVariableAddress(String varName) {
        // Por ahora retornamos -1, esto debería ser manejado por el SemanticListener
        // que ya tiene acceso al FunctionDirectory
        return -1;
    }

    /**
     * Genera un cuádruplo de impresión
     *
     * @param argument Argumento a imprimir (puede ser string literal o dirección)
     */
    public void generatePrint(String argument) {
        // Si es un string literal, asignar dirección de constante
        if (argument.startsWith("\"") && argument.endsWith("\"")) {
            int constAddress = addressManager.assignConstantAddress(argument, "string");
            nameMapper.registerConstant(constAddress, argument);
            Quadruple quadruple = new Quadruple("print", constAddress, -1, -1, quadrupleCounter++);
            quadruple.setOperand1Name(nameMapper.getName(constAddress));
            quadrupleList.add(quadruple);
        } else {
            // Es una dirección virtual
            int address = Integer.parseInt(argument);
            Quadruple quadruple = new Quadruple("print", address, -1, -1, quadrupleCounter++);
            quadruple.setOperand1Name(nameMapper.getName(address));
            quadrupleList.add(quadruple);
        }
    }

    /**
     * Genera un cuádruplo de impresión desde la pila de operandos
     */
    public void generatePrintFromStack() {
        if (operandStack.isEmpty()) {
            throw new RuntimeException("Error interno: No hay argumento para imprimir");
        }

        String argument = operandStack.pop();
        typeStack.pop(); // Remover el tipo también

        generatePrint(argument);
    }

    /**
     * Obtiene el resultado de la expresión actual (cima de la pila de operandos)
     *
     * @return Resultado de la expresión
     */
    public String getExpressionResult() {
        if (operandStack.isEmpty()) {
            return null;
        }
        return operandStack.peek();
    }

    /**
     * Obtiene el tipo del resultado de la expresión actual
     *
     * @return Tipo del resultado
     */
    public String getExpressionResultType() {
        if (typeStack.isEmpty()) {
            return null;
        }
        return typeStack.peek();
    }

    /**
     * Limpia todas las pilas
     */
    public void clearStacks() {
        operatorStack.clear();
        operandStack.clear();
        typeStack.clear();
    }

    /**
     * Obtiene la lista de cuádruplos generados
     *
     * @return Lista de cuádruplos
     */
    public List<Quadruple> getQuadruples() {
        return new ArrayList<>(quadrupleList);
    }

    /**
     * Obtiene el mapper de nombres de direcciones
     *
     * @return AddressNameMapper
     */
    public AddressNameMapper getNameMapper() {
        return nameMapper;
    }

    /**
     * Obtiene los cuádruplos en formato legible
     *
     * @return Lista de strings con cuádruplos legibles
     */
    public List<String> getReadableQuadruples() {
        List<String> readable = new ArrayList<>();
        for (int i = 0; i < quadrupleList.size(); i++) {
            Quadruple quad = quadrupleList.get(i);
            readable.add(String.format("%d: %s", i, quad.toReadableString()));
        }
        return readable;
    }

    /**
     * Obtiene el número de cuádruplos generados
     *
     * @return Número de cuádruplos
     */
    public int getQuadrupleCount() {
        return quadrupleList.size();
    }

    /**
     * Imprime todos los cuádruplos generados
     */
    public void printQuadruples() {
        System.out.println("=== CUÁDRUPLOS GENERADOS ===");
        for (Quadruple quad : quadrupleList) {
            System.out.println(quad);
        }
    }

    /**
     * Verifica si las pilas están vacías
     *
     * @return true si todas las pilas están vacías
     */
    public boolean areStacksEmpty() {
        return operatorStack.isEmpty() && operandStack.isEmpty() && typeStack.isEmpty();
    }

    /**
     * Obtiene información de debug de las pilas
     *
     * @return String con el estado de las pilas
     */
    public String getStacksDebugInfo() {
        return String.format("Operators: %s, Operands: %s, Types: %s",
                           operatorStack, operandStack, typeStack);
    }

    /**
     * Obtiene el gestor de direcciones virtuales
     *
     * @return VirtualAddressManager
     */
    public VirtualAddressManager getAddressManager() {
        return addressManager;
    }

    /**
     * Agrega un operando con dirección virtual
     *
     * @param operand Nombre del operando
     * @param type Tipo del operando
     * @param address Dirección virtual
     */
    public void pushOperandWithAddress(String operand, String type, int address) {
        operandStack.push(String.valueOf(address));
        typeStack.push(type);
    }

    // Método getOrCreateAddress eliminado - no se usa en la implementación actual

    // Método isConstant eliminado - no se usa en la implementación actual

    // ========== ESTRUCTURAS DE CONTROL ==========

    private final Stack<Integer> jumpStack = new Stack<>();
    private final Stack<Integer> loopStack = new Stack<>();

    /**
     * Inicia una estructura condicional (if)
     */
    public void startConditional() {
        // No necesitamos hacer nada especial aquí
        // La expresión se evaluará normalmente
    }

    /**
     * Genera un salto condicional falso después de evaluar la condición
     */
    public void generateConditionalJump() {
        if (operandStack.isEmpty()) {
            return;
        }

        String condition = operandStack.pop();
        typeStack.pop();

        // Generar cuádruplo de salto condicional falso (GOTOF)
        Quadruple quadruple = new Quadruple("GOTOF", Integer.parseInt(condition), -1, -1, quadrupleCounter++);
        quadruple.setOperand1Name(nameMapper.getName(Integer.parseInt(condition)));
        quadrupleList.add(quadruple);

        // Guardar la posición del salto para resolverlo después
        jumpStack.push(quadrupleList.size() - 1);
    }

    /**
     * Genera un salto condicional verdadero después de evaluar la condición
     */
    public void generateConditionalJumpTrue() {
        if (operandStack.isEmpty()) {
            return;
        }

        String condition = operandStack.pop();
        typeStack.pop();

        // Generar cuádruplo de salto condicional verdadero (GOTOV)
        Quadruple quadruple = new Quadruple("GOTOV", Integer.parseInt(condition), -1, -1, quadrupleCounter++);
        quadruple.setOperand1Name(nameMapper.getName(Integer.parseInt(condition)));
        quadrupleList.add(quadruple);

        // Guardar la posición del salto para resolverlo después
        jumpStack.push(quadrupleList.size() - 1);
    }

    /**
     * Genera salto incondicional para la parte else
     */
    public void generateElseJump() {
        // Generar salto incondicional (GOTO)
        Quadruple quadruple = new Quadruple("GOTO", -1, -1, -1, quadrupleCounter++);
        quadrupleList.add(quadruple);

        // Resolver el salto del if (apunta al else)
        if (!jumpStack.isEmpty()) {
            int ifJumpPos = jumpStack.pop();
            Quadruple ifJump = quadrupleList.get(ifJumpPos);
            ifJump.setResultAddr(quadrupleCounter);
        }

        // Guardar posición del salto del else
        jumpStack.push(quadrupleList.size() - 1);
    }

    /**
     * Finaliza una estructura condicional
     */
    public void endConditional() {
        // Resolver saltos pendientes
        if (!jumpStack.isEmpty()) {
            int jumpPos = jumpStack.pop();
            Quadruple jump = quadrupleList.get(jumpPos);
            jump.setResultAddr(quadrupleCounter);
        }
    }

    /**
     * Inicia un ciclo (while)
     */
    public void startLoop() {
        // Guardar la posición de retorno del ciclo
        loopStack.push(quadrupleCounter);
    }

    /**
     * Genera salto condicional para el ciclo
     */
    public void generateLoopCondition() {
        if (operandStack.isEmpty()) {
            return;
        }

        String condition = operandStack.pop();
        typeStack.pop();

        // Generar cuádruplo de salto condicional falso (GOTOF) para salir del ciclo
        Quadruple quadruple = new Quadruple("GOTOF", Integer.parseInt(condition), -1, -1, quadrupleCounter++);
        quadruple.setOperand1Name(nameMapper.getName(Integer.parseInt(condition)));
        quadrupleList.add(quadruple);

        // Guardar la posición del salto para resolverlo después
        jumpStack.push(quadrupleList.size() - 1);

        System.out.println("🔄 DEBUG CYCLE: Generando GOTOF en posición " + (quadrupleList.size() - 1) +
                          " para condición " + nameMapper.getName(Integer.parseInt(condition)));
    }

    /**
     * Finaliza un ciclo
     */
    public void endLoop() {
        // Generar salto de retorno al inicio del ciclo
        if (!loopStack.isEmpty()) {
            int loopStart = loopStack.pop();
            Quadruple gotoQuad = new Quadruple("GOTO", -1, -1, loopStart, quadrupleCounter++);
            quadrupleList.add(gotoQuad);

            System.out.println("🔄 DEBUG CYCLE: Generando GOTO de retorno a posición " + loopStart);
        }

        // Resolver el salto condicional del ciclo
        if (!jumpStack.isEmpty()) {
            int jumpPos = jumpStack.pop();
            Quadruple jump = quadrupleList.get(jumpPos);
            jump.setResultAddr(quadrupleCounter);

            System.out.println("🔄 DEBUG CYCLE: Resolviendo GOTOF en posición " + jumpPos +
                              " para saltar a " + quadrupleCounter);
        }
    }

    /**
     * Genera cuádruplo para llamada a función
     *
     * @param functionName Nombre de la función
     */
    public void generateFunctionCall(String functionName) {
        Quadruple quadruple = new Quadruple("CALL", -1, -1, -1, quadrupleCounter++);
        quadruple.setOperand1Name(functionName);
        quadrupleList.add(quadruple);
    }

    /**
     * Genera cuádruplo de inicio de función
     *
     * @param functionName Nombre de la función
     */
    public void generateFunctionStart(String functionName) {
        Quadruple quadruple = new Quadruple("FUNC", -1, -1, -1, quadrupleCounter++);
        quadruple.setOperand1Name(functionName);
        quadrupleList.add(quadruple);
    }

    /**
     * Genera cuádruplo de fin de función
     */
    public void generateFunctionEnd() {
        Quadruple quadruple = new Quadruple("ENDFUNC", "", "", "", quadrupleCounter++);
        quadrupleList.add(quadruple);
    }

    /**
     * Genera cuádruplo para parámetro de función
     *
     * @param paramName Nombre del parámetro
     * @param paramType Tipo del parámetro
     * @param address Dirección virtual del parámetro
     */
    public void generateParameter(String paramName, String paramType, int address) {
        Quadruple quadruple = new Quadruple("PARAM", address, -1, -1, quadrupleCounter++);
        quadrupleList.add(quadruple);
    }

    /**
     * Genera cuádruplo para argumento en llamada a función
     *
     * @param argAddress Dirección virtual del argumento
     */
    public void generateArgument(int argAddress) {
        Quadruple quadruple = new Quadruple("ARG", argAddress, -1, -1, quadrupleCounter++);
        quadrupleList.add(quadruple);
    }

    /**
     * Genera cuádruplo de retorno de función
     */
    public void generateReturn() {
        if (!operandStack.isEmpty()) {
            // Return con valor
            String returnValue = operandStack.pop();
            typeStack.pop();

            Quadruple quadruple = new Quadruple("RETURN", Integer.parseInt(returnValue), -1, -1, quadrupleCounter++);
            quadruple.setOperand1Name(nameMapper.getName(Integer.parseInt(returnValue)));
            quadrupleList.add(quadruple);

            System.out.println("🔄 DEBUG: Generando RETURN con valor " + nameMapper.getName(Integer.parseInt(returnValue)));
        } else {
            // Return sin valor (void)
            Quadruple quadruple = new Quadruple("RETURN", -1, -1, -1, quadrupleCounter++);
            quadrupleList.add(quadruple);

            System.out.println("🔄 DEBUG: Generando RETURN sin valor");
        }
    }

    /**
     * Verifica si el stack de operandos está vacío
     */
    public boolean isOperandStackEmpty() {
        return operandStack.isEmpty();
    }

    /**
     * Extrae un operando del stack
     */
    public String popOperand() {
        return operandStack.isEmpty() ? null : operandStack.pop();
    }

    /**
     * Extrae un tipo del stack
     */
    public String popType() {
        return typeStack.isEmpty() ? null : typeStack.pop();
    }

    /**
     * Agrega un tipo al stack
     */
    public void pushType(String type) {
        typeStack.push(type);
    }

    /**
     * Genera cuádruplo para asignar el valor de retorno de una función
     */
    public void generateAssignReturn(int resultAddress) {
        Quadruple quadruple = new Quadruple("ASSIGN_RETURN", -1, -1, resultAddress, quadrupleCounter++);
        quadrupleList.add(quadruple);
    }
}
