package com.babyduck.compiler.semantic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Representa una función en el compilador Baby_Duck
 * 
 * Esta clase almacena la información de una función incluyendo
 * su nombre, tipo de retorno, parámetros y tabla de variables locales.
 * 
 * @author MasterZendika
 * @version 1.0.0
 */
public class Function {
    
    private final String name;
    private final String returnType;
    private final List<Variable> parameters;
    private final Map<String, Variable> localVariables;
    private final int startAddress;
    
    /**
     * Constructor de Function
     * 
     * @param name Nombre de la función
     * @param returnType Tipo de retorno (void para Baby_Duck)
     * @param startAddress Dirección de inicio en el código intermedio
     */
    public Function(String name, String returnType, int startAddress) {
        this.name = name;
        this.returnType = returnType;
        this.startAddress = startAddress;
        this.parameters = new ArrayList<>();
        this.localVariables = new HashMap<>();
    }
    
    /**
     * Constructor simplificado
     * 
     * @param name Nombre de la función
     * @param returnType Tipo de retorno
     */
    public Function(String name, String returnType) {
        this(name, returnType, -1);
    }
    
    /**
     * Agrega un parámetro a la función
     * 
     * @param parameter Parámetro a agregar
     * @throws RuntimeException si el parámetro ya existe
     */
    public void addParameter(Variable parameter) {
        // Verificar que no exista un parámetro con el mismo nombre
        for (Variable param : parameters) {
            if (param.getName().equals(parameter.getName())) {
                throw new RuntimeException("Error semántico: Parámetro duplicado '" + 
                                         parameter.getName() + "' en función '" + name + "'");
            }
        }
        parameters.add(parameter);
        // Los parámetros también se agregan a la tabla de variables locales
        localVariables.put(parameter.getName(), parameter);
    }
    
    /**
     * Agrega una variable local a la función
     * 
     * @param variable Variable a agregar
     * @throws RuntimeException si la variable ya existe
     */
    public void addLocalVariable(Variable variable) {
        if (localVariables.containsKey(variable.getName())) {
            throw new RuntimeException("Error semántico: Variable duplicada '" + 
                                     variable.getName() + "' en función '" + name + "'");
        }
        localVariables.put(variable.getName(), variable);
    }
    
    /**
     * Busca una variable en el ámbito local de la función
     * 
     * @param variableName Nombre de la variable
     * @return Variable encontrada o null si no existe
     */
    public Variable getLocalVariable(String variableName) {
        return localVariables.get(variableName);
    }
    
    /**
     * Verifica si una variable existe en el ámbito local
     * 
     * @param variableName Nombre de la variable
     * @return true si existe, false en caso contrario
     */
    public boolean hasLocalVariable(String variableName) {
        return localVariables.containsKey(variableName);
    }
    
    /**
     * Obtiene el nombre de la función
     * 
     * @return Nombre de la función
     */
    public String getName() {
        return name;
    }
    
    /**
     * Obtiene el tipo de retorno de la función
     * 
     * @return Tipo de retorno
     */
    public String getReturnType() {
        return returnType;
    }
    
    /**
     * Obtiene la lista de parámetros
     * 
     * @return Lista de parámetros
     */
    public List<Variable> getParameters() {
        return new ArrayList<>(parameters);
    }
    
    /**
     * Obtiene el número de parámetros
     * 
     * @return Número de parámetros
     */
    public int getParameterCount() {
        return parameters.size();
    }
    
    /**
     * Obtiene la tabla de variables locales
     * 
     * @return Mapa de variables locales
     */
    public Map<String, Variable> getLocalVariables() {
        return new HashMap<>(localVariables);
    }
    
    /**
     * Obtiene la dirección de inicio
     * 
     * @return Dirección de inicio
     */
    public int getStartAddress() {
        return startAddress;
    }
    
    /**
     * Verifica la compatibilidad de tipos en una llamada a función
     * 
     * @param argumentTypes Lista de tipos de argumentos
     * @return true si los tipos son compatibles, false en caso contrario
     */
    public boolean isCompatibleCall(List<String> argumentTypes) {
        if (argumentTypes.size() != parameters.size()) {
            return false;
        }
        
        for (int i = 0; i < parameters.size(); i++) {
            String paramType = parameters.get(i).getType();
            String argType = argumentTypes.get(i);
            
            // Verificar compatibilidad exacta o promoción de int a float
            if (!paramType.equals(argType)) {
                if (!(paramType.equals("float") && argType.equals("int"))) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Function{name='%s', returnType='%s', startAddress=%d", 
                               name, returnType, startAddress));
        
        if (!parameters.isEmpty()) {
            sb.append(", parameters=[");
            for (int i = 0; i < parameters.size(); i++) {
                if (i > 0) sb.append(", ");
                Variable param = parameters.get(i);
                sb.append(param.getName()).append(":").append(param.getType());
            }
            sb.append("]");
        }
        
        if (!localVariables.isEmpty()) {
            sb.append(", localVars=").append(localVariables.size());
        }
        
        sb.append("}");
        return sb.toString();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Function function = (Function) obj;
        return name.equals(function.name);
    }
    
    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
