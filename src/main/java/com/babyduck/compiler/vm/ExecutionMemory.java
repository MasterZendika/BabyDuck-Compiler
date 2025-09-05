package com.babyduck.compiler.vm;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

/**
 * Mapa de Memoria de Ejecución para la Máquina Virtual de Baby_Duck
 * 
 * Esta clase gestiona la memoria durante la ejecución del programa,
 * organizando las variables por sus direcciones virtuales y manejando
 * el stack de activación para las llamadas a funciones.
 * 
 * @author MasterZendika
 * @version 1.0.0
 */
public class ExecutionMemory {
    
    // Memoria principal organizada por direcciones virtuales
    private final Map<Integer, Object> memory;
    
    // Stack de activación para llamadas a funciones
    private final Stack<ActivationRecord> activationStack;
    
    // Registro de activación actual
    private ActivationRecord currentRecord;
    
    /**
     * Constructor de la memoria de ejecución
     */
    public ExecutionMemory() {
        this.memory = new HashMap<>();
        this.activationStack = new Stack<>();
        this.currentRecord = new ActivationRecord("main", 0);
        this.activationStack.push(currentRecord);
    }
    
    /**
     * Almacena un valor en la dirección virtual especificada
     * 
     * @param address Dirección virtual
     * @param value Valor a almacenar
     */
    public void store(int address, Object value) {
        memory.put(address, value);
    }
    
    /**
     * Recupera un valor de la dirección virtual especificada
     * 
     * @param address Dirección virtual
     * @return Valor almacenado o null si no existe
     */
    public Object load(int address) {
        return memory.get(address);
    }
    
    /**
     * Verifica si existe un valor en la dirección especificada
     * 
     * @param address Dirección virtual
     * @return true si existe, false en caso contrario
     */
    public boolean exists(int address) {
        return memory.containsKey(address);
    }
    
    /**
     * Crea un nuevo registro de activación para una función
     * 
     * @param functionName Nombre de la función
     * @param returnAddress Dirección de retorno
     */
    public void pushActivationRecord(String functionName, int returnAddress) {
        ActivationRecord newRecord = new ActivationRecord(functionName, returnAddress);
        activationStack.push(newRecord);
        currentRecord = newRecord;
    }
    
    /**
     * Elimina el registro de activación actual (retorno de función)
     * 
     * @return Dirección de retorno
     */
    public int popActivationRecord() {
        if (activationStack.size() <= 1) {
            throw new RuntimeException("Error: Intento de eliminar el registro de activación principal");
        }
        
        ActivationRecord poppedRecord = activationStack.pop();
        currentRecord = activationStack.peek();
        
        // Limpiar memoria local de la función que termina
        clearLocalMemory(poppedRecord);
        
        return poppedRecord.getReturnAddress();
    }
    
    /**
     * Limpia la memoria local de un registro de activación
     * 
     * @param record Registro de activación
     */
    private void clearLocalMemory(ActivationRecord record) {
        // Limpiar variables locales (rango 4000-6999)
        memory.entrySet().removeIf(entry -> {
            int address = entry.getKey();
            return address >= 4000 && address <= 6999;
        });
    }
    
    /**
     * Obtiene el registro de activación actual
     * 
     * @return Registro de activación actual
     */
    public ActivationRecord getCurrentRecord() {
        return currentRecord;
    }
    
    /**
     * Obtiene el tamaño del stack de activación
     * 
     * @return Tamaño del stack
     */
    public int getStackSize() {
        return activationStack.size();
    }
    
    /**
     * Convierte un valor a entero
     * 
     * @param value Valor a convertir
     * @return Valor entero
     */
    public int toInt(Object value) {
        if (value instanceof Integer) {
            return (Integer) value;
        } else if (value instanceof Float) {
            return ((Float) value).intValue();
        } else if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                throw new RuntimeException("Error: No se puede convertir '" + value + "' a entero");
            }
        }
        throw new RuntimeException("Error: Tipo de dato no válido para conversión a entero: " + value.getClass());
    }
    
    /**
     * Convierte un valor a flotante
     * 
     * @param value Valor a convertir
     * @return Valor flotante
     */
    public float toFloat(Object value) {
        if (value instanceof Float) {
            return (Float) value;
        } else if (value instanceof Integer) {
            return ((Integer) value).floatValue();
        } else if (value instanceof String) {
            try {
                return Float.parseFloat((String) value);
            } catch (NumberFormatException e) {
                throw new RuntimeException("Error: No se puede convertir '" + value + "' a flotante");
            }
        }
        throw new RuntimeException("Error: Tipo de dato no válido para conversión a flotante: " + value.getClass());
    }
    
    /**
     * Convierte un valor a cadena
     * 
     * @param value Valor a convertir
     * @return Valor como cadena
     */
    public String toString(Object value) {
        if (value == null) {
            return "null";
        }
        return value.toString();
    }
    
    /**
     * Imprime el estado actual de la memoria (para debug)
     */
    public void printMemoryState() {
        System.out.println("=== ESTADO DE LA MEMORIA ===");
        System.out.println("Stack de activación: " + activationStack.size() + " registros");
        System.out.println("Función actual: " + currentRecord.getFunctionName());
        System.out.println("Memoria ocupada: " + memory.size() + " direcciones");
        
        // Mostrar algunas direcciones de memoria
        System.out.println("Contenido de memoria:");
        for (Map.Entry<Integer, Object> entry : memory.entrySet()) {
            System.out.println("  [" + entry.getKey() + "] = " + entry.getValue());
        }
    }
    
    /**
     * Limpia toda la memoria
     */
    public void clear() {
        memory.clear();
        activationStack.clear();
        currentRecord = new ActivationRecord("main", 0);
        activationStack.push(currentRecord);
    }
}
