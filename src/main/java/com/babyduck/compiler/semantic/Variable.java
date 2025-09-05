package com.babyduck.compiler.semantic;

/**
 * Representa una variable en el compilador Baby_Duck
 * 
 * Esta clase almacena la información de una variable incluyendo
 * su nombre, tipo y ámbito.
 * 
 * @author MasterZendika
 * @version 1.0.0
 */
public class Variable {
    
    private final String name;
    private final String type;
    private final String scope;
    private final int address;
    
    /**
     * Constructor de Variable
     * 
     * @param name Nombre de la variable
     * @param type Tipo de la variable (int, float, string)
     * @param scope Ámbito de la variable (global, main, nombre_funcion)
     * @param address Dirección de memoria virtual
     */
    public Variable(String name, String type, String scope, int address) {
        this.name = name;
        this.type = type;
        this.scope = scope;
        this.address = address;
    }
    
    /**
     * Constructor simplificado sin dirección
     * 
     * @param name Nombre de la variable
     * @param type Tipo de la variable
     * @param scope Ámbito de la variable
     */
    public Variable(String name, String type, String scope) {
        this(name, type, scope, -1);
    }
    
    /**
     * Obtiene el nombre de la variable
     * 
     * @return Nombre de la variable
     */
    public String getName() {
        return name;
    }
    
    /**
     * Obtiene el tipo de la variable
     * 
     * @return Tipo de la variable
     */
    public String getType() {
        return type;
    }
    
    /**
     * Obtiene el ámbito de la variable
     * 
     * @return Ámbito de la variable
     */
    public String getScope() {
        return scope;
    }
    
    /**
     * Obtiene la dirección de memoria virtual
     * 
     * @return Dirección de memoria
     */
    public int getAddress() {
        return address;
    }
    
    /**
     * Verifica si la variable es global
     * 
     * @return true si es global, false en caso contrario
     */
    public boolean isGlobal() {
        return "global".equals(scope);
    }
    
    /**
     * Verifica si la variable es local al main
     * 
     * @return true si es del main, false en caso contrario
     */
    public boolean isMain() {
        return "main".equals(scope);
    }
    
    /**
     * Verifica si la variable es local a una función
     * 
     * @return true si es local a función, false en caso contrario
     */
    public boolean isLocal() {
        return !isGlobal() && !isMain();
    }
    
    @Override
    public String toString() {
        return String.format("Variable{name='%s', type='%s', scope='%s', address=%d}", 
                           name, type, scope, address);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Variable variable = (Variable) obj;
        return name.equals(variable.name) && scope.equals(variable.scope);
    }
    
    @Override
    public int hashCode() {
        return name.hashCode() * 31 + scope.hashCode();
    }
}
