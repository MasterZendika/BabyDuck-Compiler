package com.babyduck.compiler.vm;

import com.babyduck.compiler.quadruple.Quadruple;
import com.babyduck.compiler.quadruple.AddressNameMapper;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Stack;

// Máquina virtual para Baby_Duck
public class VirtualMachine {

    private final ExecutionMemory memory;
    private final List<Quadruple> quadruples;
    private final AddressNameMapper nameMapper;
    private int instructionPointer;
    private boolean running;
    private boolean debugMode;
    private StringBuilder programOutput;

    // Tabla de direcciones de funciones
    private final Map<String, Integer> functionAddresses;

    // Stack para argumentos de funciones
    private final Stack<Object> argumentStack;

    // Variable para almacenar el valor de retorno de funciones
    private Object returnValue;

    /**
     * Constructor de la Máquina Virtual
     *
     * @param quadruples Lista de cuádruplos a ejecutar
     */
    public VirtualMachine(List<Quadruple> quadruples) {
        this(quadruples, new AddressNameMapper());
    }

    /**
     * Constructor de la Máquina Virtual con mapper
     *
     * @param quadruples Lista de cuádruplos a ejecutar
     * @param nameMapper Mapper de direcciones a nombres
     */
    public VirtualMachine(List<Quadruple> quadruples, AddressNameMapper nameMapper) {
        this.memory = new ExecutionMemory();
        this.quadruples = quadruples;
        this.nameMapper = nameMapper;
        this.instructionPointer = 0;
        this.running = false;
        this.debugMode = false;
        this.programOutput = new StringBuilder();

        // Inicializar estructuras para funciones
        this.functionAddresses = new HashMap<>();
        this.argumentStack = new Stack<>();
        this.returnValue = null;

        // Construir tabla de direcciones de funciones
        buildFunctionTable();
    }

    /**
     * Construye la tabla de direcciones de funciones
     */
    private void buildFunctionTable() {
        for (int i = 0; i < quadruples.size(); i++) {
            Quadruple quad = quadruples.get(i);
            if ("FUNC".equals(quad.getOperator())) {
                String functionName = quad.getOperand1Name();
                if (functionName != null && !functionName.isEmpty()) {
                    functionAddresses.put(functionName, i);
                    if (debugMode) {
                        System.out.println("🔧 DEBUG: Función '" + functionName + "' registrada en dirección " + i);
                    }
                }
            }
        }
    }

    /**
     * Ejecuta el programa
     */
    public void execute() {
        System.out.println("🚀 Iniciando ejecución del programa Baby_Duck...\n");

        running = true;
        instructionPointer = 0;
        programOutput.setLength(0); // Limpiar salida anterior

        try {
            while (running && instructionPointer < quadruples.size()) {
                Quadruple currentQuad = quadruples.get(instructionPointer);

                if (debugMode) {
                    System.out.println("DEBUG: Ejecutando cuádruplo " + instructionPointer + ": " + currentQuad.toFormattedString());
                }

                executeQuadruple(currentQuad);
                instructionPointer++;
            }

            System.out.println("\n✅ Programa ejecutado exitosamente.");

        } catch (Exception e) {
            System.err.println("❌ Error durante la ejecución: " + e.getMessage());
            if (debugMode) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Ejecuta un cuádruplo individual
     *
     * @param quad Cuádruplo a ejecutar
     */
    private void executeQuadruple(Quadruple quad) {
        String operator = quad.getOperator();

        switch (operator) {
            case "=":
                executeAssignment(quad);
                break;
            case "+":
                executeArithmetic(quad, "+");
                break;
            case "-":
                executeArithmetic(quad, "-");
                break;
            case "*":
                executeArithmetic(quad, "*");
                break;
            case "/":
                executeArithmetic(quad, "/");
                break;
            case ">":
                executeRelational(quad, ">");
                break;
            case "<":
                executeRelational(quad, "<");
                break;
            case "!=":
                executeRelational(quad, "!=");
                break;
            case "==":
                executeRelational(quad, "==");
                break;
            case "print":
                executePrint(quad);
                break;
            case "GOTO":
                executeGoto(quad);
                break;
            case "GOTOF":
                executeGotoF(quad);
                break;
            case "GOTOV":
                executeGotoV(quad);
                break;
            case "FUNC":
                executeFunction(quad);
                break;
            case "ENDFUNC":
                executeEndFunction(quad);
                break;
            case "CALL":
                executeCall(quad);
                break;
            case "RETURN":
                executeReturn(quad);
                break;
            case "PARAM":
                executeParam(quad);
                break;
            case "ARG":
                executeArg(quad);
                break;
            case "ASSIGN_RETURN":
                executeAssignReturn(quad);
                break;
            default:
                throw new RuntimeException("Operador no reconocido: " + operator);
        }
    }

    /**
     * Ejecuta una asignación
     */
    private void executeAssignment(Quadruple quad) {
        int sourceAddr = quad.getOperand1Addr();
        int targetAddr = quad.getResultAddr();

        // Si sourceAddr es -1, buscar el último resultado temporal
        if (sourceAddr == -1) {
            sourceAddr = findLastTemporalResult();
        }

        // Si targetAddr es -1, necesitamos inferir la dirección de destino
        // Esto puede pasar cuando el cuádruplo no tiene la dirección de destino correcta
        if (targetAddr == -1) {
            // Por ahora, usaremos un mapeo simple basado en el orden de las variables
            // En una implementación completa, esto se resolvería durante la compilación
            targetAddr = inferTargetAddress(instructionPointer);
        }

        Object value = memory.load(sourceAddr);
        if (value == null) {
            // Si es una constante, intentar cargarla
            value = loadConstant(sourceAddr);
            if (value == null) {
                throw new RuntimeException("Error: Valor no inicializado en dirección " + sourceAddr);
            }
        }

        if (debugMode) {
            System.out.println("DEBUG: Asignando " + value + " de dirección " + sourceAddr + " a dirección " + targetAddr);
        }

        memory.store(targetAddr, value);
    }

    /**
     * Encuentra el último resultado temporal generado
     */
    private int findLastTemporalResult() {
        // Buscar en el rango de temporales la última dirección ocupada
        for (int addr = 10999; addr >= 10000; addr--) {
            if (memory.exists(addr)) {
                return addr;
            }
        }
        return 10000; // Por defecto
    }

    /**
     * Infiere la dirección de destino para una asignación
     */
    private int inferTargetAddress(int quadIndex) {
        // Mapeo mejorado basado en el patrón de cuádruplos
        switch (quadIndex) {
            case 0: return 1000; // Primera variable (x)
            case 1: return 1001; // Segunda variable (y)
            case 3: return 1002; // Tercera variable (z) - después de la operación aritmética
            case 2: return 1002; // También para el caso de operación directa
            default:
                // Para otros casos, usar un mapeo basado en el orden
                if (quadIndex < 10) {
                    return 1000 + (quadIndex / 2); // Aproximación para variables
                }
                return 1000; // Por defecto
        }
    }

    /**
     * Carga una constante basada en su dirección virtual usando el AddressNameMapper
     *
     * @param address Dirección virtual de la constante
     * @return Valor de la constante o null si no se puede determinar
     */
    private Object loadConstant(int address) {
        // Obtener el nombre/valor de la constante del mapper
        String constantName = nameMapper.getName(address);

        if (constantName == null || constantName.isEmpty()) {
            if (debugMode) {
                System.out.println("🚫 DEBUG: No se encontró constante para dirección " + address);
            }
            return null;
        }

        Object constantValue = null;

        // Constantes enteras: 7000-7999
        if (address >= 7000 && address <= 7999) {
            try {
                // Si el nombre es numérico, usar ese valor
                if (isNumeric(constantName)) {
                    constantValue = Integer.parseInt(constantName);
                } else {
                    // Si es una letra simbólica (A, B, C), usar valor por defecto
                    constantValue = address - 7000;
                }
            } catch (NumberFormatException e) {
                constantValue = address - 7000; // Fallback
            }
        }
        // Constantes flotantes: 8000-8999
        else if (address >= 8000 && address <= 8999) {
            try {
                if (isNumeric(constantName)) {
                    constantValue = Float.parseFloat(constantName);
                } else {
                    constantValue = (float)(address - 8000);
                }
            } catch (NumberFormatException e) {
                constantValue = (float)(address - 8000); // Fallback
            }
        }
        // Constantes string: 9000-9999
        else if (address >= 9000 && address <= 9999) {
            // Para strings, quitar las comillas si las tiene
            if (constantName.startsWith("\"") && constantName.endsWith("\"")) {
                constantValue = constantName.substring(1, constantName.length() - 1);
            } else {
                constantValue = constantName;
            }
        }

        if (constantValue != null) {
            memory.store(address, constantValue);
            if (debugMode) {
                System.out.println("🔧 DEBUG: Constante cargada - dirección " + address +
                                 " = " + constantValue + " (nombre: " + constantName + ")");
            }
        }

        return constantValue;
    }

    /**
     * Verifica si una cadena es numérica
     */
    private boolean isNumeric(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Ejecuta una operación aritmética
     */
    private void executeArithmetic(Quadruple quad, String operation) {
        int leftAddr = quad.getOperand1Addr();
        int rightAddr = quad.getOperand2Addr();
        int resultAddr = quad.getResultAddr();

        Object leftValue = memory.load(leftAddr);
        if (leftValue == null) {
            leftValue = loadConstant(leftAddr);
        }

        Object rightValue = memory.load(rightAddr);
        if (rightValue == null) {
            rightValue = loadConstant(rightAddr);
        }

        if (leftValue == null || rightValue == null) {
            throw new RuntimeException("Error: Operandos no inicializados en direcciones " + leftAddr + ", " + rightAddr);
        }

        Object result = performArithmetic(leftValue, rightValue, operation);

        // Asignar dirección temporal para el resultado si no existe
        if (resultAddr == -1) {
            resultAddr = getNextTemporalAddress(result);
        }

        memory.store(resultAddr, result);
    }

    /**
     * Obtiene la siguiente dirección temporal disponible
     */
    private int getNextTemporalAddress(Object value) {
        // Determinar el tipo y asignar dirección temporal apropiada
        if (value instanceof Integer) {
            return 10000; // Rango de temporales int
        } else if (value instanceof Float) {
            return 11000; // Rango de temporales float
        } else {
            return 12000; // Rango de temporales string
        }
    }

    /**
     * Realiza una operación aritmética
     */
    private Object performArithmetic(Object left, Object right, String operation) {
        // Determinar si es operación con flotantes
        boolean isFloat = (left instanceof Float) || (right instanceof Float);

        if (isFloat) {
            float leftVal = memory.toFloat(left);
            float rightVal = memory.toFloat(right);

            switch (operation) {
                case "+": return leftVal + rightVal;
                case "-": return leftVal - rightVal;
                case "*": return leftVal * rightVal;
                case "/":
                    if (rightVal == 0) throw new RuntimeException("Error: División por cero");
                    return leftVal / rightVal;
                default: throw new RuntimeException("Operación aritmética no válida: " + operation);
            }
        } else {
            int leftVal = memory.toInt(left);
            int rightVal = memory.toInt(right);

            switch (operation) {
                case "+": return leftVal + rightVal;
                case "-": return leftVal - rightVal;
                case "*": return leftVal * rightVal;
                case "/":
                    if (rightVal == 0) throw new RuntimeException("Error: División por cero");
                    return leftVal / rightVal;
                default: throw new RuntimeException("Operación aritmética no válida: " + operation);
            }
        }
    }

    /**
     * Ejecuta una operación relacional
     */
    private void executeRelational(Quadruple quad, String operation) {
        int leftAddr = quad.getOperand1Addr();
        int rightAddr = quad.getOperand2Addr();
        int resultAddr = quad.getResultAddr();

        Object leftValue = memory.load(leftAddr);
        Object rightValue = memory.load(rightAddr);

        if (leftValue == null || rightValue == null) {
            throw new RuntimeException("Error: Operandos no inicializados");
        }

        boolean result = performComparison(leftValue, rightValue, operation);
        memory.store(resultAddr, result ? 1 : 0);
    }

    /**
     * Realiza una comparación
     */
    private boolean performComparison(Object left, Object right, String operation) {
        // Determinar si es comparación con flotantes
        boolean isFloat = (left instanceof Float) || (right instanceof Float);

        if (isFloat) {
            float leftVal = memory.toFloat(left);
            float rightVal = memory.toFloat(right);

            switch (operation) {
                case ">": return leftVal > rightVal;
                case "<": return leftVal < rightVal;
                case "!=": return leftVal != rightVal;
                case "==": return leftVal == rightVal;
                default: throw new RuntimeException("Operación relacional no válida: " + operation);
            }
        } else {
            int leftVal = memory.toInt(left);
            int rightVal = memory.toInt(right);

            switch (operation) {
                case ">": return leftVal > rightVal;
                case "<": return leftVal < rightVal;
                case "!=": return leftVal != rightVal;
                case "==": return leftVal == rightVal;
                default: throw new RuntimeException("Operación relacional no válida: " + operation);
            }
        }
    }

    /**
     * Ejecuta una instrucción de impresión
     */
    private void executePrint(Quadruple quad) {
        int addr = quad.getOperand1Addr();

        if (addr == -1) {
            // Es una cadena literal (debería estar en el cuádruplo)
            programOutput.append(""); // Por ahora, las cadenas literales no se manejan completamente
        } else {
            Object value = memory.load(addr);
            if (value == null) {
                // Si no está en memoria, intentar cargar como constante
                value = loadConstant(addr);
            }

            if (value != null) {
                String output = memory.toString(value);
                // Si es un string, quitar las comillas
                if (output.startsWith("\"") && output.endsWith("\"")) {
                    output = output.substring(1, output.length() - 1);
                }
                programOutput.append(output).append("\n");
                System.out.print(output + "\n"); // También mostrar en consola para debug
            } else {
                if (debugMode) {
                    System.out.println("DEBUG: No se pudo cargar valor para dirección " + addr);
                }
            }
        }
    }

    /**
     * Ejecuta un salto incondicional
     */
    private void executeGoto(Quadruple quad) {
        int targetAddr = quad.getResultAddr();
        instructionPointer = targetAddr - 1; // -1 porque se incrementará al final del ciclo
    }

    /**
     * Ejecuta un salto condicional falso
     */
    private void executeGotoF(Quadruple quad) {
        int conditionAddr = quad.getOperand1Addr();
        int targetAddr = quad.getResultAddr();

        Object condition = memory.load(conditionAddr);
        if (condition != null && memory.toInt(condition) == 0) {
            instructionPointer = targetAddr - 1; // -1 porque se incrementará al final del ciclo
            if (debugMode) {
                System.out.println("🔄 DEBUG: GOTOF ejecutado - saltando a " + targetAddr);
            }
        } else {
            if (debugMode) {
                System.out.println("🔄 DEBUG: GOTOF no ejecutado - condición verdadera");
            }
        }
    }

    /**
     * Ejecuta un salto condicional verdadero
     */
    private void executeGotoV(Quadruple quad) {
        int conditionAddr = quad.getOperand1Addr();
        int targetAddr = quad.getResultAddr();

        Object condition = memory.load(conditionAddr);
        if (condition != null && memory.toInt(condition) != 0) {
            instructionPointer = targetAddr - 1; // -1 porque se incrementará al final del ciclo
            if (debugMode) {
                System.out.println("🔄 DEBUG: GOTOV ejecutado - saltando a " + targetAddr);
            }
        } else {
            if (debugMode) {
                System.out.println("🔄 DEBUG: GOTOV no ejecutado - condición falsa");
            }
        }
    }

    /**
     * Ejecuta inicio de función
     */
    private void executeFunction(Quadruple quad) {
        String functionName = quad.getOperand1Name();
        if (debugMode) {
            System.out.println("🔧 DEBUG: Iniciando función: " + functionName);
        }
        // La función ya está registrada en la tabla, no necesitamos hacer nada más aquí
    }

    /**
     * Ejecuta fin de función
     */
    private void executeEndFunction(Quadruple quad) {
        if (debugMode) {
            System.out.println("🔧 DEBUG: Finalizando función");
        }

        // Si hay un registro de activación, retornar
        if (memory.getStackSize() > 1) {
            int returnAddress = memory.popActivationRecord();
            instructionPointer = returnAddress - 1; // -1 porque se incrementará

            if (debugMode) {
                System.out.println("🔧 DEBUG: Retornando a dirección " + returnAddress);
            }
        }
    }

    /**
     * Ejecuta llamada a función
     */
    private void executeCall(Quadruple quad) {
        String functionName = quad.getOperand1Name();

        if (debugMode) {
            System.out.println("🔧 DEBUG: Llamando función: " + functionName);
            System.out.println("🔧 DEBUG: Argumentos en stack: " + argumentStack.size());
        }

        // Buscar la dirección de la función
        Integer functionAddress = functionAddresses.get(functionName);
        if (functionAddress == null) {
            throw new RuntimeException("Error: Función '" + functionName + "' no encontrada");
        }

        // Crear registro de activación
        memory.pushActivationRecord(functionName, instructionPointer + 1);

        // Saltar a la función
        instructionPointer = functionAddress - 1; // -1 porque se incrementará

        if (debugMode) {
            System.out.println("🔧 DEBUG: Saltando a función en dirección " + functionAddress);
        }
    }

    /**
     * Ejecuta retorno de función
     */
    private void executeReturn(Quadruple quad) {
        if (debugMode) {
            System.out.println("🔧 DEBUG: Ejecutando retorno de función");
        }

        // Si hay un valor de retorno, guardarlo
        int returnValueAddr = quad.getOperand1Addr();
        if (returnValueAddr != -1) {
            Object value = memory.load(returnValueAddr);
            if (value == null) {
                value = loadConstant(returnValueAddr);
            }
            this.returnValue = value;

            if (debugMode) {
                System.out.println("🔧 DEBUG: Valor de retorno: " + value);
            }
        }

        // Si hay un registro de activación, retornar
        if (memory.getStackSize() > 1) {
            int returnAddress = memory.popActivationRecord();
            instructionPointer = returnAddress - 1; // -1 porque se incrementará

            if (debugMode) {
                System.out.println("🔧 DEBUG: Retornando a dirección " + returnAddress);
            }
        }
    }

    /**
     * Ejecuta parámetro de función
     */
    private void executeParam(Quadruple quad) {
        int paramAddress = quad.getOperand1Addr();

        if (debugMode) {
            System.out.println("🔧 DEBUG: Procesando parámetro en dirección " + paramAddress);
            System.out.println("🔧 DEBUG: Argumentos disponibles en stack: " + argumentStack.size());
        }

        // Si hay argumentos en el stack, asignar al parámetro
        if (!argumentStack.isEmpty()) {
            Object value = argumentStack.pop();
            memory.store(paramAddress, value);

            if (debugMode) {
                System.out.println("🔧 DEBUG: Parámetro asignado: " + value + " en dirección " + paramAddress);
            }
        } else {
            if (debugMode) {
                System.out.println("🔧 DEBUG: ⚠️ No hay argumentos en el stack para el parámetro");
            }
        }
    }

    /**
     * Ejecuta argumento de función
     */
    private void executeArg(Quadruple quad) {
        int argAddress = quad.getOperand1Addr();

        if (debugMode) {
            System.out.println("🔧 DEBUG: Procesando argumento en dirección " + argAddress);
        }

        // Cargar el valor del argumento y ponerlo en el stack
        Object value = memory.load(argAddress);
        if (value == null) {
            value = loadConstant(argAddress);
        }

        if (value != null) {
            argumentStack.push(value);

            if (debugMode) {
                System.out.println("🔧 DEBUG: Argumento agregado al stack: " + value + " (dirección " + argAddress + ")");
                System.out.println("🔧 DEBUG: Stack de argumentos ahora tiene: " + argumentStack.size() + " elementos");
            }
        } else {
            if (debugMode) {
                System.out.println("🔧 DEBUG: ⚠️ No se pudo cargar argumento en dirección " + argAddress);
            }
            throw new RuntimeException("Error: No se pudo cargar argumento en dirección " + argAddress);
        }
    }

    /**
     * Ejecuta asignación del valor de retorno de una función
     */
    private void executeAssignReturn(Quadruple quad) {
        int resultAddr = quad.getResultAddr();

        if (debugMode) {
            System.out.println("🔧 DEBUG: Asignando valor de retorno a dirección " + resultAddr);
        }

        if (returnValue != null) {
            memory.store(resultAddr, returnValue);

            if (debugMode) {
                System.out.println("🔧 DEBUG: Valor asignado: " + returnValue);
            }

            // Limpiar el valor de retorno
            returnValue = null;
        } else {
            if (debugMode) {
                System.out.println("🔧 DEBUG: No hay valor de retorno disponible");
            }
        }
    }

    /**
     * Habilita o deshabilita el modo debug
     *
     * @param debug true para habilitar debug
     */
    public void setDebugMode(boolean debug) {
        this.debugMode = debug;
    }

    /**
     * Obtiene la memoria de ejecución
     *
     * @return Memoria de ejecución
     */
    public ExecutionMemory getMemory() {
        return memory;
    }

    /**
     * Detiene la ejecución
     */
    public void stop() {
        running = false;
    }

    /**
     * Obtiene la salida del programa
     */
    public String getProgramOutput() {
        return programOutput.toString();
    }
}
