package com.babyduck.compiler.semantic;

import com.babyduck.compiler.quadruple.QuadrupleGenerator;
import com.babyduck.compiler.memory.VirtualAddressManager;
import com.babyduck.grammar.BabyDuckBaseListener;
import com.babyduck.grammar.BabyDuckParser;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;

// Análisis semántico para Baby_Duck
public class SemanticListener extends BabyDuckBaseListener {

    private final FunctionDirectory functionDirectory;
    private final QuadrupleGenerator quadrupleGenerator;
    private final VirtualAddressManager addressManager;
    private final List<String> semanticErrors;

    public SemanticListener() {
        this.addressManager = new VirtualAddressManager();
        this.functionDirectory = new FunctionDirectory();
        this.quadrupleGenerator = new QuadrupleGenerator(addressManager);
        this.semanticErrors = new ArrayList<>();
    }

    @Override
    public void enterPrograma(BabyDuckParser.ProgramaContext ctx) {
        functionDirectory.setCurrentFunction("main");
    }

    @Override
    public void exitDeclVar(BabyDuckParser.DeclVarContext ctx) {
        String type = ctx.type().getText();

        for (TerminalNode idNode : ctx.ID()) {
            String varName = idNode.getText();

            if (functionDirectory.getCurrentFunction().getName().equals("main")) {
                int address = addressManager.assignGlobalVariableAddress(type);
                Variable var = new Variable(varName, type, "global", address);
                functionDirectory.addGlobalVariable(var);

                // Registrar el nombre real de la variable en el mapper
                quadrupleGenerator.getNameMapper().registerVariable(address, varName);
            } else {
                int address = addressManager.assignLocalVariableAddress(type);
                Variable var = new Variable(varName, type, functionDirectory.getCurrentFunction().getName(), address);
                functionDirectory.addLocalVariable(var);

                // Registrar el nombre real de la variable en el mapper
                quadrupleGenerator.getNameMapper().registerVariable(address, varName);
            }
        }
    }

    @Override
    public void enterFuncion(BabyDuckParser.FuncionContext ctx) {
        String functionName = ctx.ID().getText();
        functionDirectory.addFunction(new Function(functionName, "void"));
        functionDirectory.setCurrentFunction(functionName);
        quadrupleGenerator.generateFunctionStart(functionName);
    }

    @Override
    public void exitFuncion(BabyDuckParser.FuncionContext ctx) {
        quadrupleGenerator.generateFunctionEnd();
        addressManager.resetLocalAddresses();
        functionDirectory.setCurrentFunction("main");
    }

    @Override
    public void exitParametros(BabyDuckParser.ParametrosContext ctx) {
        try {
            List<TerminalNode> ids = ctx.ID();
            List<BabyDuckParser.TypeContext> types = ctx.type();

            for (int i = 0; i < ids.size(); i++) {
                String paramName = ids.get(i).getText();
                String paramType = types.get(i).getText();

                // Los parámetros se tratan como variables locales
                int address = addressManager.assignLocalVariableAddress(paramType);
                Variable parameter = new Variable(paramName, paramType, functionDirectory.getCurrentFunction().getName(), address);
                functionDirectory.addParameter(parameter);

                // Generar cuádruplo PARAM para la máquina virtual
                quadrupleGenerator.generateParameter(paramName, paramType, address);

                System.out.println("🔧 DEBUG: Parámetro " + paramName + " (" + paramType + ") en dirección " + address);
            }
        } catch (RuntimeException e) {
            semanticErrors.add(e.getMessage());
        }
    }

    // ========== MAIN BLOCK ==========

    @Override
    public void enterMainBlock(BabyDuckParser.MainBlockContext ctx) {
        System.out.println("🔍 DEBUG: Entrando al bloque main");
        functionDirectory.setCurrentFunction("main");
    }

    // ========== EXPRESIONES ==========

    @Override
    public void exitVarCte(BabyDuckParser.VarCteContext ctx) {
        if (ctx.ID() != null) {
            // Es un identificador
            String varName = ctx.ID().getText();
            Variable variable = functionDirectory.findVariable(varName);

            if (variable == null) {
                // Verificar si es una constante automática (A, B, C, D, etc.)
                if (isAutomaticConstant(varName)) {
                    // Tratar como constante automática
                    int constAddress = addressManager.assignConstantAddress(varName, "int");
                    quadrupleGenerator.getNameMapper().registerConstant(constAddress, varName);
                    quadrupleGenerator.pushOperandWithAddress(varName, "int", constAddress);
                } else {
                    semanticErrors.add("Error semántico: Variable '" + varName + "' no declarada");
                    quadrupleGenerator.pushOperand(varName, SemanticCube.ERROR);
                }
            } else {
                // Usar la dirección virtual de la variable
                quadrupleGenerator.pushOperandWithAddress(varName, variable.getType(), variable.getAddress());
            }
        } else if (ctx.cte() != null) {
            // Es una constante
            String constValue = ctx.cte().getText();
            String constType = SemanticCube.getConstantType(constValue);

            // Asignar dirección virtual a la constante
            int constAddress = addressManager.assignConstantAddress(constValue, constType);

            // Registrar la constante con su valor real en el mapper
            quadrupleGenerator.getNameMapper().registerConstant(constAddress, constValue);

            quadrupleGenerator.pushOperandWithAddress(constValue, constType, constAddress);
        }
    }

    @Override
    public void exitSignoOpcional(BabyDuckParser.SignoOpcionalContext ctx) {
        if (ctx.PLUS() != null) {
            quadrupleGenerator.pushOperator("+");
        } else if (ctx.MINUS() != null) {
            quadrupleGenerator.pushOperator("-");
        }
    }

    @Override
    public void enterFactor(BabyDuckParser.FactorContext ctx) {
        if (ctx.LPAREN() != null) {
            quadrupleGenerator.processLeftParenthesis();
        }
    }

    @Override
    public void exitFactor(BabyDuckParser.FactorContext ctx) {
        if (ctx.RPAREN() != null) {
            quadrupleGenerator.processRightParenthesis();
        }
    }

    @Override
    public void exitOpMultiplicativo(BabyDuckParser.OpMultiplicativoContext ctx) {
        String operator = ctx.getText();
        quadrupleGenerator.processOperator(operator);
    }

    @Override
    public void exitOpAditivo(BabyDuckParser.OpAditivoContext ctx) {
        String operator = ctx.getText();
        quadrupleGenerator.processOperator(operator);
    }

    @Override
    public void exitOpRelacional(BabyDuckParser.OpRelacionalContext ctx) {
        String operator = ctx.getText();
        quadrupleGenerator.processOperator(operator);
    }

    @Override
    public void exitExpresion(BabyDuckParser.ExpresionContext ctx) {
        quadrupleGenerator.finishExpression();

        // Verificar si hay errores de tipos en la expresión
        String resultType = quadrupleGenerator.getExpressionResultType();
        if (SemanticCube.ERROR.equals(resultType)) {
            semanticErrors.add("Error semántico: Tipos incompatibles en expresión");
        }

        // Si estamos en una condición (if o while), generar salto condicional
        if (ctx.getParent() instanceof BabyDuckParser.ConditionContext ||
            ctx.getParent() instanceof BabyDuckParser.CycleContext) {
            quadrupleGenerator.generateConditionalJump();
        }
    }

    // ========== SENTENCIAS ==========

    @Override
    public void exitAssign(BabyDuckParser.AssignContext ctx) {
        try {
            String varName = ctx.ID().getText();
            System.out.println("🔍 DEBUG: Procesando asignación a: " + varName);
            Variable variable = functionDirectory.findVariable(varName);

            if (variable == null) {
                semanticErrors.add("Error semántico: Variable '" + varName + "' no declarada");
            } else {
                // Verificar compatibilidad de tipos antes de generar cuádruplo
                String sourceType = quadrupleGenerator.getExpressionResultType();
                if (sourceType != null && !SemanticCube.ERROR.equals(sourceType)) {
                    String resultType = SemanticCube.getResultType("=", variable.getType(), sourceType);
                    if (SemanticCube.ERROR.equals(resultType)) {
                        semanticErrors.add("Error semántico: Tipos incompatibles en asignación " +
                                         variable.getType() + " = " + sourceType);
                    }
                }
                // Generar asignación con dirección virtual
                quadrupleGenerator.generateAssignmentWithAddress(variable.getAddress(), variable.getType());
            }
        } catch (RuntimeException e) {
            semanticErrors.add(e.getMessage());
        }
    }

    @Override
    public void exitPrintArg(BabyDuckParser.PrintArgContext ctx) {
        if (ctx.CTE_STRING() != null) {
            // Es una cadena literal
            String stringValue = ctx.CTE_STRING().getText();
            quadrupleGenerator.generatePrint(stringValue);
        } else {
            // Es una expresión
            quadrupleGenerator.generatePrintFromStack();
        }
    }

    @Override
    public void exitFCallStmt(BabyDuckParser.FCallStmtContext ctx) {
        try {
            String functionName = ctx.ID().getText();

            if (!functionDirectory.hasFunction(functionName)) {
                semanticErrors.add("Error semántico: Función '" + functionName + "' no declarada");
            } else {
                // Si hay argumentos, generar cuádruplos ARG
                if (ctx.argumentos() != null) {
                    int argCount = ctx.argumentos().expresion().size();
                    System.out.println("🔧 DEBUG: Función " + functionName + " tiene " + argCount + " argumentos");

                    // Recolectar argumentos en orden correcto
                    java.util.List<Integer> argAddresses = new java.util.ArrayList<>();
                    for (int i = 0; i < argCount; i++) {
                        if (!quadrupleGenerator.isOperandStackEmpty()) {
                            String operand = quadrupleGenerator.popOperand();
                            quadrupleGenerator.popType();
                            int argAddress = Integer.parseInt(operand);
                            argAddresses.add(0, argAddress); // Insertar al inicio para mantener orden
                        }
                    }

                    // Generar ARG en el orden correcto
                    for (int argAddress : argAddresses) {
                        quadrupleGenerator.generateArgument(argAddress);
                    }
                }

                // Generar cuádruplo de llamada a función
                quadrupleGenerator.generateFunctionCall(functionName);
            }

            // Validar argumentos de la función
            // Por ahora validamos que la función exista y se puede llamar
            // En futuras versiones se puede agregar validación de tipos de parámetros
        } catch (RuntimeException e) {
            semanticErrors.add(e.getMessage());
        }
    }

    // ========== ESTRUCTURAS DE CONTROL ==========

    @Override
    public void enterCondition(BabyDuckParser.ConditionContext ctx) {
        // Marcar el inicio de una condición
        quadrupleGenerator.startConditional();
    }

    @Override
    public void exitCondition(BabyDuckParser.ConditionContext ctx) {
        // Finalizar la estructura condicional
        quadrupleGenerator.endConditional();
    }

    @Override
    public void enterBlock(BabyDuckParser.BlockContext ctx) {
        // Si este bloque es parte de un else, generar salto
        if (ctx.getParent() instanceof BabyDuckParser.ConditionContext) {
            BabyDuckParser.ConditionContext conditionCtx = (BabyDuckParser.ConditionContext) ctx.getParent();
            // Si hay más de un bloque en la condición, el segundo es el else
            if (conditionCtx.block().size() > 1 && conditionCtx.block().get(1) == ctx) {
                quadrupleGenerator.generateElseJump();
            }
        }
    }

    @Override
    public void enterCycle(BabyDuckParser.CycleContext ctx) {
        // Marcar el inicio de un ciclo
        System.out.println("🔄 DEBUG: Entrando al ciclo while");
        quadrupleGenerator.startLoop();
    }

    @Override
    public void exitCycle(BabyDuckParser.CycleContext ctx) {
        // Finalizar el ciclo
        System.out.println("🔄 DEBUG: Saliendo del ciclo while");
        quadrupleGenerator.endLoop();
    }

    @Override
    public void enterReturnStmt(BabyDuckParser.ReturnStmtContext ctx) {
        // Marcar el inicio de una sentencia return
        System.out.println("🔄 DEBUG: Entrando a sentencia return");
    }

    @Override
    public void exitReturnStmt(BabyDuckParser.ReturnStmtContext ctx) {
        // Generar cuádruplo de retorno
        System.out.println("🔄 DEBUG: Saliendo de sentencia return");
        quadrupleGenerator.generateReturn();
    }

    @Override
    public void exitFCall(BabyDuckParser.FCallContext ctx) {
        try {
            String functionName = ctx.ID().getText();
            System.out.println("🔧 DEBUG: Llamada a función en expresión: " + functionName);

            if (!functionDirectory.hasFunction(functionName)) {
                semanticErrors.add("Error semántico: Función '" + functionName + "' no declarada");
            } else {
                // Si hay argumentos, generar cuádruplos ARG
                if (ctx.argumentos() != null) {
                    int argCount = ctx.argumentos().expresion().size();
                    System.out.println("🔧 DEBUG: Función " + functionName + " tiene " + argCount + " argumentos");

                    // Recolectar argumentos en orden correcto
                    java.util.List<Integer> argAddresses = new java.util.ArrayList<>();
                    for (int i = 0; i < argCount; i++) {
                        if (!quadrupleGenerator.isOperandStackEmpty()) {
                            String operand = quadrupleGenerator.popOperand();
                            quadrupleGenerator.popType();
                            int argAddress = Integer.parseInt(operand);
                            argAddresses.add(0, argAddress); // Insertar al inicio para mantener orden
                        }
                    }

                    // Generar ARG en el orden correcto
                    for (int argAddress : argAddresses) {
                        quadrupleGenerator.generateArgument(argAddress);
                    }
                }

                // Generar cuádruplo de llamada a función
                quadrupleGenerator.generateFunctionCall(functionName);

                // Generar temporal para el resultado de la función
                int tempAddress = quadrupleGenerator.getAddressManager().assignTemporalAddress("int");
                quadrupleGenerator.generateAssignReturn(tempAddress);

                // Poner el resultado en el stack para la expresión
                quadrupleGenerator.pushOperand(String.valueOf(tempAddress), "int");
            }
        } catch (RuntimeException e) {
            semanticErrors.add(e.getMessage());
        }
    }

    // ========== MÉTODOS PÚBLICOS ==========

    /**
     * Obtiene el directorio de funciones
     *
     * @return Directorio de funciones
     */
    public FunctionDirectory getFunctionDirectory() {
        return functionDirectory;
    }

    /**
     * Obtiene el generador de cuádruplos
     *
     * @return Generador de cuádruplos
     */
    public QuadrupleGenerator getQuadrupleGenerator() {
        return quadrupleGenerator;
    }

    /**
     * Verifica si hay errores semánticos
     *
     * @return true si hay errores, false en caso contrario
     */
    public boolean hasSemanticErrors() {
        return !semanticErrors.isEmpty();
    }

    /**
     * Obtiene la lista de errores semánticos
     *
     * @return Lista de errores
     */
    public List<String> getSemanticErrors() {
        return new ArrayList<>(semanticErrors);
    }

    /**
     * Imprime los errores semánticos
     */
    public void printSemanticErrors() {
        if (!semanticErrors.isEmpty()) {
            System.out.println("❌ Errores semánticos encontrados:");
            for (String error : semanticErrors) {
                System.out.println("  " + error);
            }
        }
    }

    /**
     * Imprime información de debug
     */
    public void printDebugInfo() {
        System.out.println("\n=== INFORMACIÓN DE DEBUG ===");
        functionDirectory.printDirectory();
        quadrupleGenerator.printQuadruples();
    }

    /**
     * Verifica si un identificador es una constante automática (A, B, C, D, etc.)
     *
     * @param varName Nombre del identificador
     * @return true si es una constante automática, false en caso contrario
     */
    private boolean isAutomaticConstant(String varName) {
        // Constante automática: una sola letra mayúscula (A-Z)
        return varName != null &&
               varName.length() == 1 &&
               varName.charAt(0) >= 'A' &&
               varName.charAt(0) <= 'Z';
    }
}
