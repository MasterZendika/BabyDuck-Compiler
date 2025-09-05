package com.babyduck.compiler.quadruple;

/**
 * Representa un cuádruplo en el código intermedio del compilador Baby_Duck
 *
 * Un cuádruplo tiene la forma (operador, operando1, operando2, resultado)
 * donde algunos campos pueden estar vacíos dependiendo del tipo de operación.
 *
 * @author MasterZendika
 * @version 1.0.0
 */
public class Quadruple {

    private final String operator;
    private final int operand1Addr;
    private final int operand2Addr;
    private int resultAddr;
    private final int address;

    // Nombres legibles para mostrar en el IDE
    private String operand1Name;
    private String operand2Name;
    private String resultName;

    /**
     * Constructor completo de Cuádruplo con direcciones virtuales
     *
     * @param operator Operador de la operación
     * @param operand1Addr Dirección virtual del primer operando
     * @param operand2Addr Dirección virtual del segundo operando
     * @param resultAddr Dirección virtual del resultado
     * @param address Dirección del cuádruplo
     */
    public Quadruple(String operator, int operand1Addr, int operand2Addr, int resultAddr, int address) {
        this.operator = operator != null ? operator : "";
        this.operand1Addr = operand1Addr;
        this.operand2Addr = operand2Addr;
        this.resultAddr = resultAddr;
        this.address = address;
    }

    /**
     * Constructor sin dirección del cuádruplo
     *
     * @param operator Operador de la operación
     * @param operand1Addr Dirección virtual del primer operando
     * @param operand2Addr Dirección virtual del segundo operando
     * @param resultAddr Dirección virtual del resultado
     */
    public Quadruple(String operator, int operand1Addr, int operand2Addr, int resultAddr) {
        this(operator, operand1Addr, operand2Addr, resultAddr, -1);
    }

    /**
     * Constructor para operaciones unarias
     *
     * @param operator Operador de la operación
     * @param operand1Addr Dirección virtual del operando
     * @param resultAddr Dirección virtual del resultado
     */
    public Quadruple(String operator, int operand1Addr, int resultAddr) {
        this(operator, operand1Addr, -1, resultAddr, -1);
    }

    /**
     * Constructor de compatibilidad con strings (para migración gradual)
     *
     * @param operator Operador de la operación
     * @param operand1 Primer operando (string)
     * @param operand2 Segundo operando (string)
     * @param result Variable resultado (string)
     * @param address Dirección del cuádruplo
     */
    public Quadruple(String operator, String operand1, String operand2, String result, int address) {
        this.operator = operator != null ? operator : "";
        this.operand1Addr = parseStringToAddr(operand1);
        this.operand2Addr = parseStringToAddr(operand2);
        this.resultAddr = parseStringToAddr(result);
        this.address = address;
    }

    /**
     * Constructor de compatibilidad sin dirección
     */
    public Quadruple(String operator, String operand1, String operand2, String result) {
        this(operator, operand1, operand2, result, -1);
    }

    /**
     * Convierte un string a dirección virtual (para compatibilidad)
     */
    private int parseStringToAddr(String value) {
        if (value == null || value.isEmpty() || value.equals("PENDING")) {
            return -1;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return -1; // Para strings que no son direcciones
        }
    }

    /**
     * Obtiene el operador
     *
     * @return Operador
     */
    public String getOperator() {
        return operator;
    }

    /**
     * Obtiene la dirección virtual del primer operando
     *
     * @return Dirección virtual del primer operando
     */
    public int getOperand1Addr() {
        return operand1Addr;
    }

    /**
     * Obtiene la dirección virtual del segundo operando
     *
     * @return Dirección virtual del segundo operando
     */
    public int getOperand2Addr() {
        return operand2Addr;
    }

    /**
     * Obtiene la dirección virtual del resultado
     *
     * @return Dirección virtual del resultado
     */
    public int getResultAddr() {
        return resultAddr;
    }

    /**
     * Establece la dirección virtual del resultado (usado para resolver saltos)
     *
     * @param resultAddr Nueva dirección virtual del resultado
     */
    public void setResultAddr(int resultAddr) {
        this.resultAddr = resultAddr;
    }

    /**
     * Métodos de compatibilidad que devuelven strings
     */
    public String getOperand1() {
        return operand1Addr == -1 ? "" : String.valueOf(operand1Addr);
    }

    public String getOperand2() {
        return operand2Addr == -1 ? "" : String.valueOf(operand2Addr);
    }

    public String getResult() {
        return resultAddr == -1 ? "" : String.valueOf(resultAddr);
    }

    public void setResult(String result) {
        this.resultAddr = parseStringToAddr(result);
    }

    /**
     * Obtiene la dirección del cuádruplo
     *
     * @return Dirección
     */
    public int getAddress() {
        return address;
    }

    /**
     * Verifica si es una operación binaria
     *
     * @return true si es binaria, false en caso contrario
     */
    public boolean isBinaryOperation() {
        return operand2Addr != -1 &&
               (operator.equals("+") || operator.equals("-") ||
                operator.equals("*") || operator.equals("/") ||
                operator.equals(">") || operator.equals("<") ||
                operator.equals("!="));
    }

    /**
     * Verifica si es una operación unaria
     *
     * @return true si es unaria, false en caso contrario
     */
    public boolean isUnaryOperation() {
        return operand2Addr == -1 && operand1Addr != -1 &&
               (operator.equals("=") || operator.equals("print") ||
                operator.equals("goto") || operator.equals("gotof"));
    }

    /**
     * Verifica si es una operación de asignación
     *
     * @return true si es asignación, false en caso contrario
     */
    public boolean isAssignment() {
        return operator.equals("=");
    }

    /**
     * Verifica si es una operación de impresión
     *
     * @return true si es print, false en caso contrario
     */
    public boolean isPrint() {
        return operator.equals("print");
    }

    /**
     * Verifica si es una operación de salto
     *
     * @return true si es salto, false en caso contrario
     */
    public boolean isJump() {
        return operator.equals("goto") || operator.equals("gotof") || operator.equals("gotot");
    }

    /**
     * Verifica si es una operación aritmética
     *
     * @return true si es aritmética, false en caso contrario
     */
    public boolean isArithmetic() {
        return operator.equals("+") || operator.equals("-") ||
               operator.equals("*") || operator.equals("/");
    }

    /**
     * Verifica si es una operación relacional
     *
     * @return true si es relacional, false en caso contrario
     */
    public boolean isRelational() {
        return operator.equals(">") || operator.equals("<") || operator.equals("!=");
    }

    /**
     * Formatea el cuádruplo para mostrar con direcciones virtuales
     *
     * @return Representación formateada del cuádruplo
     */
    public String toFormattedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("(").append(operator);

        if (operand1Addr != -1) {
            sb.append(", ").append(operand1Addr);
        } else {
            sb.append(", -1");
        }

        if (operand2Addr != -1) {
            sb.append(", ").append(operand2Addr);
        } else {
            sb.append(", -1");
        }

        if (resultAddr != -1) {
            sb.append(", ").append(resultAddr);
        } else {
            sb.append(", -1");
        }

        sb.append(")");
        return sb.toString();
    }

    @Override
    public String toString() {
        if (address >= 0) {
            return String.format("%d: %s", address, toFormattedString());
        } else {
            return toFormattedString();
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Quadruple quadruple = (Quadruple) obj;
        return operator.equals(quadruple.operator) &&
               operand1Addr == quadruple.operand1Addr &&
               operand2Addr == quadruple.operand2Addr &&
               resultAddr == quadruple.resultAddr;
    }

    @Override
    public int hashCode() {
        int result = operator.hashCode();
        result = 31 * result + operand1Addr;
        result = 31 * result + operand2Addr;
        result = 31 * result + resultAddr;
        return result;
    }

    /**
     * Representación legible del cuádruplo con nombres de variables
     *
     * @return Cadena legible del cuádruplo
     */
    public String toReadableString() {
        if (operator.equals("=")) {
            return String.format("%s = %s",
                resultName != null ? resultName : "addr_" + resultAddr,
                operand1Name != null ? operand1Name : "addr_" + operand1Addr);
        } else if (operator.equals("print")) {
            return String.format("print(%s)",
                operand1Name != null ? operand1Name : "addr_" + operand1Addr);
        } else if (operator.equals("GOTO")) {
            return String.format("GOTO %s", resultAddr);
        } else if (operator.equals("GOTOF")) {
            return String.format("if (!%s) GOTO %s",
                operand1Name != null ? operand1Name : "addr_" + operand1Addr,
                resultAddr);
        } else if (operator.equals("GOTOV")) {
            return String.format("if (%s) GOTO %s",
                operand1Name != null ? operand1Name : "addr_" + operand1Addr,
                resultAddr);
        } else if (operator.equals("FUNC")) {
            return String.format("FUNC %s",
                operand1Name != null ? operand1Name : "function");
        } else if (operator.equals("ENDFUNC")) {
            return "ENDFUNC";
        } else if (operator.equals("CALL")) {
            return String.format("CALL %s",
                operand1Name != null ? operand1Name : "function");
        } else if (operator.equals("RETURN")) {
            if (operand1Addr != -1) {
                return String.format("return %s",
                    operand1Name != null ? operand1Name : "addr_" + operand1Addr);
            } else {
                return "return";
            }
        } else if (isArithmeticOperator()) {
            return String.format("%s = %s %s %s",
                resultName != null ? resultName : "t" + (resultAddr - 10000 + 1),
                operand1Name != null ? operand1Name : "addr_" + operand1Addr,
                operator,
                operand2Name != null ? operand2Name : "addr_" + operand2Addr);
        } else {
            return toString(); // Fallback a formato con direcciones
        }
    }

    private boolean isArithmeticOperator() {
        return operator.equals("+") || operator.equals("-") ||
               operator.equals("*") || operator.equals("/") ||
               operator.equals(">") || operator.equals("<") ||
               operator.equals(">=") || operator.equals("<=") ||
               operator.equals("==") || operator.equals("!=");
    }

    // Setters para nombres legibles
    public void setOperand1Name(String operand1Name) {
        this.operand1Name = operand1Name;
    }

    public void setOperand2Name(String operand2Name) {
        this.operand2Name = operand2Name;
    }

    public void setResultName(String resultName) {
        this.resultName = resultName;
    }

    // Getters para nombres legibles
    public String getOperand1Name() {
        return operand1Name;
    }

    public String getOperand2Name() {
        return operand2Name;
    }

    public String getResultName() {
        return resultName;
    }
}
