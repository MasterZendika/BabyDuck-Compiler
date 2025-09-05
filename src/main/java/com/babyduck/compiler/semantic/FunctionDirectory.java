package com.babyduck.compiler.semantic;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Directorio de Funciones para el compilador Baby_Duck
 * 
 * Esta clase mantiene un registro centralizado de todas las funciones
 * declaradas en el programa para realizar validaciones semánticas.
 * 
 * @author MasterZendika
 * @version 1.0.0
 */
public class FunctionDirectory {
    
    private final Map<String, Function> functions;
    private Function currentFunction;
    private final Map<String, Variable> globalVariables;
    
    /**
     * Constructor del Directorio de Funciones
     */
    public FunctionDirectory() {
        this.functions = new HashMap<>();
        this.globalVariables = new HashMap<>();
        this.currentFunction = null;
        
        // Agregar la función main por defecto
        addMainFunction();
    }
    
    /**
     * Agrega la función main al directorio
     */
    private void addMainFunction() {
        Function mainFunction = new Function("main", "void", 0);
        functions.put("main", mainFunction);
    }
    
    /**
     * Agrega una función al directorio
     * 
     * @param function Función a agregar
     * @throws RuntimeException si la función ya existe
     */
    public void addFunction(Function function) {
        if (functions.containsKey(function.getName())) {
            throw new RuntimeException("Error semántico: Función duplicada '" + 
                                     function.getName() + "'");
        }
        functions.put(function.getName(), function);
    }
    
    /**
     * Busca una función en el directorio
     * 
     * @param functionName Nombre de la función
     * @return Función encontrada o null si no existe
     */
    public Function getFunction(String functionName) {
        return functions.get(functionName);
    }
    
    /**
     * Verifica si una función existe en el directorio
     * 
     * @param functionName Nombre de la función
     * @return true si existe, false en caso contrario
     */
    public boolean hasFunction(String functionName) {
        return functions.containsKey(functionName);
    }
    
    /**
     * Establece la función actual (contexto de compilación)
     * 
     * @param functionName Nombre de la función actual
     */
    public void setCurrentFunction(String functionName) {
        this.currentFunction = functions.get(functionName);
        if (this.currentFunction == null) {
            throw new RuntimeException("Error interno: Función '" + functionName + "' no encontrada");
        }
    }
    
    /**
     * Obtiene la función actual
     * 
     * @return Función actual o null si no hay contexto
     */
    public Function getCurrentFunction() {
        return currentFunction;
    }
    
    /**
     * Agrega una variable global
     * 
     * @param variable Variable global a agregar
     * @throws RuntimeException si la variable ya existe
     */
    public void addGlobalVariable(Variable variable) {
        if (globalVariables.containsKey(variable.getName())) {
            throw new RuntimeException("Error semántico: Variable global duplicada '" + 
                                     variable.getName() + "'");
        }
        globalVariables.put(variable.getName(), variable);
    }
    
    /**
     * Busca una variable en el ámbito actual (local primero, luego global)
     * 
     * @param variableName Nombre de la variable
     * @return Variable encontrada o null si no existe
     */
    public Variable findVariable(String variableName) {
        // Buscar primero en el ámbito local de la función actual
        if (currentFunction != null) {
            Variable localVar = currentFunction.getLocalVariable(variableName);
            if (localVar != null) {
                return localVar;
            }
        }
        
        // Si no se encuentra localmente, buscar en variables globales
        return globalVariables.get(variableName);
    }
    
    /**
     * Verifica si una variable está declarada en el ámbito actual
     * 
     * @param variableName Nombre de la variable
     * @return true si está declarada, false en caso contrario
     */
    public boolean isVariableDeclared(String variableName) {
        return findVariable(variableName) != null;
    }
    
    /**
     * Agrega una variable local a la función actual
     * 
     * @param variable Variable local a agregar
     * @throws RuntimeException si no hay función actual o la variable ya existe
     */
    public void addLocalVariable(Variable variable) {
        if (currentFunction == null) {
            throw new RuntimeException("Error interno: No hay función actual para agregar variable local");
        }
        currentFunction.addLocalVariable(variable);
    }
    
    /**
     * Agrega un parámetro a la función actual
     * 
     * @param parameter Parámetro a agregar
     * @throws RuntimeException si no hay función actual o el parámetro ya existe
     */
    public void addParameter(Variable parameter) {
        if (currentFunction == null) {
            throw new RuntimeException("Error interno: No hay función actual para agregar parámetro");
        }
        currentFunction.addParameter(parameter);
    }
    
    /**
     * Valida una llamada a función
     * 
     * @param functionName Nombre de la función
     * @param argumentTypes Lista de tipos de argumentos
     * @return true si la llamada es válida, false en caso contrario
     */
    public boolean validateFunctionCall(String functionName, java.util.List<String> argumentTypes) {
        Function function = getFunction(functionName);
        if (function == null) {
            return false;
        }
        
        return function.isCompatibleCall(argumentTypes);
    }
    
    /**
     * Obtiene todas las funciones del directorio
     * 
     * @return Conjunto de nombres de funciones
     */
    public Set<String> getFunctionNames() {
        return functions.keySet();
    }
    
    /**
     * Obtiene todas las variables globales
     * 
     * @return Mapa de variables globales
     */
    public Map<String, Variable> getGlobalVariables() {
        return new HashMap<>(globalVariables);
    }
    
    /**
     * Limpia el contexto actual (para testing)
     */
    public void clearCurrentFunction() {
        this.currentFunction = null;
    }
    
    /**
     * Imprime el directorio completo (para debugging)
     */
    public void printDirectory() {
        System.out.println("=== DIRECTORIO DE FUNCIONES ===");
        
        System.out.println("Variables Globales:");
        for (Variable var : globalVariables.values()) {
            System.out.println("  " + var);
        }
        
        System.out.println("\nFunciones:");
        for (Function func : functions.values()) {
            System.out.println("  " + func);
            
            if (!func.getLocalVariables().isEmpty()) {
                System.out.println("    Variables locales:");
                for (Variable var : func.getLocalVariables().values()) {
                    System.out.println("      " + var);
                }
            }
        }
        
        if (currentFunction != null) {
            System.out.println("\nFunción actual: " + currentFunction.getName());
        }
    }
    
    @Override
    public String toString() {
        return String.format("FunctionDirectory{functions=%d, globalVars=%d, current='%s'}", 
                           functions.size(), globalVariables.size(), 
                           currentFunction != null ? currentFunction.getName() : "none");
    }
}
