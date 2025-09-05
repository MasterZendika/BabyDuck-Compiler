package com.babyduck.compiler.vm;

import java.util.HashMap;
import java.util.Map;

/**
 * Registro de Activación para la Máquina Virtual de Baby_Duck
 * 
 * Esta clase representa un registro de activación en el stack de llamadas,
 * conteniendo información sobre la función actual, dirección de retorno,
 * y variables locales.
 * 
 * @author MasterZendika
 * @version 1.0.0
 */
public class ActivationRecord {
    
    private final String functionName;
    private final int returnAddress;
    private final Map<String, Object> localVariables;
    private final long creationTime;
    
    /**
     * Constructor del registro de activación
     * 
     * @param functionName Nombre de la función
     * @param returnAddress Dirección de retorno
     */
    public ActivationRecord(String functionName, int returnAddress) {
        this.functionName = functionName;
        this.returnAddress = returnAddress;
        this.localVariables = new HashMap<>();
        this.creationTime = System.currentTimeMillis();
    }
    
    /**
     * Obtiene el nombre de la función
     * 
     * @return Nombre de la función
     */
    public String getFunctionName() {
        return functionName;
    }
    
    /**
     * Obtiene la dirección de retorno
     * 
     * @return Dirección de retorno
     */
    public int getReturnAddress() {
        return returnAddress;
    }
    
    /**
     * Almacena una variable local
     * 
     * @param name Nombre de la variable
     * @param value Valor de la variable
     */
    public void setLocalVariable(String name, Object value) {
        localVariables.put(name, value);
    }
    
    /**
     * Obtiene una variable local
     * 
     * @param name Nombre de la variable
     * @return Valor de la variable o null si no existe
     */
    public Object getLocalVariable(String name) {
        return localVariables.get(name);
    }
    
    /**
     * Verifica si existe una variable local
     * 
     * @param name Nombre de la variable
     * @return true si existe, false en caso contrario
     */
    public boolean hasLocalVariable(String name) {
        return localVariables.containsKey(name);
    }
    
    /**
     * Obtiene todas las variables locales
     * 
     * @return Mapa de variables locales
     */
    public Map<String, Object> getLocalVariables() {
        return new HashMap<>(localVariables);
    }
    
    /**
     * Obtiene el tiempo de creación del registro
     * 
     * @return Tiempo de creación en milisegundos
     */
    public long getCreationTime() {
        return creationTime;
    }
    
    /**
     * Limpia todas las variables locales
     */
    public void clearLocalVariables() {
        localVariables.clear();
    }
    
    /**
     * Obtiene el número de variables locales
     * 
     * @return Número de variables locales
     */
    public int getLocalVariableCount() {
        return localVariables.size();
    }
    
    @Override
    public String toString() {
        return String.format("ActivationRecord{function='%s', returnAddr=%d, localVars=%d}", 
                           functionName, returnAddress, localVariables.size());
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        ActivationRecord that = (ActivationRecord) obj;
        return returnAddress == that.returnAddress &&
               functionName.equals(that.functionName) &&
               creationTime == that.creationTime;
    }
    
    @Override
    public int hashCode() {
        int result = functionName.hashCode();
        result = 31 * result + returnAddress;
        result = 31 * result + (int) (creationTime ^ (creationTime >>> 32));
        return result;
    }
}
