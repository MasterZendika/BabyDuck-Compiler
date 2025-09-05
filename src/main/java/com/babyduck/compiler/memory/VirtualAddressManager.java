package com.babyduck.compiler.memory;

import java.util.HashMap;
import java.util.Map;

/**
 * Gestor de Direcciones Virtuales para el compilador Baby_Duck
 * 
 * Esta clase maneja la asignación de direcciones virtuales según el esquema:
 * - Variables globales: int(1000-1999), float(2000-2999), string(3000-3999)
 * - Variables locales: int(4000-4999), float(5000-5999), string(6000-6999)
 * - Constantes: int(7000-7999), float(8000-8999), string(9000-9999)
 * - Temporales: int(10000-10999), float(11000-11999), string(12000-12999)
 * 
 * @author MasterZendika
 * @version 1.0.0
 */
public class VirtualAddressManager {
    
    // Rangos de direcciones virtuales
    private static final int GLOBAL_INT_START = 1000;
    private static final int GLOBAL_FLOAT_START = 2000;
    private static final int GLOBAL_STRING_START = 3000;
    
    private static final int LOCAL_INT_START = 4000;
    private static final int LOCAL_FLOAT_START = 5000;
    private static final int LOCAL_STRING_START = 6000;
    
    private static final int CONST_INT_START = 7000;
    private static final int CONST_FLOAT_START = 8000;
    private static final int CONST_STRING_START = 9000;
    
    private static final int TEMP_INT_START = 10000;
    private static final int TEMP_FLOAT_START = 11000;
    private static final int TEMP_STRING_START = 12000;
    
    // Contadores para cada tipo y ámbito
    private int nextGlobalIntAddr = GLOBAL_INT_START;
    private int nextGlobalFloatAddr = GLOBAL_FLOAT_START;
    private int nextGlobalStringAddr = GLOBAL_STRING_START;
    
    private int nextLocalIntAddr = LOCAL_INT_START;
    private int nextLocalFloatAddr = LOCAL_FLOAT_START;
    private int nextLocalStringAddr = LOCAL_STRING_START;
    
    private int nextConstIntAddr = CONST_INT_START;
    private int nextConstFloatAddr = CONST_FLOAT_START;
    private int nextConstStringAddr = CONST_STRING_START;
    
    private int nextTempIntAddr = TEMP_INT_START;
    private int nextTempFloatAddr = TEMP_FLOAT_START;
    private int nextTempStringAddr = TEMP_STRING_START;
    
    // Tabla de constantes para evitar duplicados
    private final Map<String, Integer> constantTable = new HashMap<>();
    
    /**
     * Asigna una dirección virtual para una variable global
     * 
     * @param type Tipo de la variable (int, float, string)
     * @return Dirección virtual asignada
     */
    public int assignGlobalVariableAddress(String type) {
        switch (type.toLowerCase()) {
            case "int":
                return nextGlobalIntAddr++;
            case "float":
                return nextGlobalFloatAddr++;
            case "string":
                return nextGlobalStringAddr++;
            default:
                throw new IllegalArgumentException("Tipo de variable no válido: " + type);
        }
    }
    
    /**
     * Asigna una dirección virtual para una variable local
     * 
     * @param type Tipo de la variable (int, float, string)
     * @return Dirección virtual asignada
     */
    public int assignLocalVariableAddress(String type) {
        switch (type.toLowerCase()) {
            case "int":
                return nextLocalIntAddr++;
            case "float":
                return nextLocalFloatAddr++;
            case "string":
                return nextLocalStringAddr++;
            default:
                throw new IllegalArgumentException("Tipo de variable no válido: " + type);
        }
    }
    
    /**
     * Asigna una dirección virtual para una constante
     * 
     * @param value Valor de la constante
     * @param type Tipo de la constante (int, float, string)
     * @return Dirección virtual asignada
     */
    public int assignConstantAddress(String value, String type) {
        // Verificar si la constante ya existe
        String key = type + ":" + value;
        if (constantTable.containsKey(key)) {
            return constantTable.get(key);
        }
        
        int address;
        switch (type.toLowerCase()) {
            case "int":
                address = nextConstIntAddr++;
                break;
            case "float":
                address = nextConstFloatAddr++;
                break;
            case "string":
                address = nextConstStringAddr++;
                break;
            default:
                throw new IllegalArgumentException("Tipo de constante no válido: " + type);
        }
        
        constantTable.put(key, address);
        return address;
    }
    
    /**
     * Asigna una dirección virtual para una variable temporal
     * 
     * @param type Tipo de la temporal (int, float, string)
     * @return Dirección virtual asignada
     */
    public int assignTemporalAddress(String type) {
        switch (type.toLowerCase()) {
            case "int":
                return nextTempIntAddr++;
            case "float":
                return nextTempFloatAddr++;
            case "string":
                return nextTempStringAddr++;
            default:
                throw new IllegalArgumentException("Tipo de temporal no válido: " + type);
        }
    }
    
    /**
     * Obtiene la dirección de una constante existente
     * 
     * @param value Valor de la constante
     * @param type Tipo de la constante
     * @return Dirección virtual o -1 si no existe
     */
    public int getConstantAddress(String value, String type) {
        String key = type + ":" + value;
        return constantTable.getOrDefault(key, -1);
    }
    
    /**
     * Reinicia los contadores de direcciones locales (para nueva función)
     */
    public void resetLocalAddresses() {
        nextLocalIntAddr = LOCAL_INT_START;
        nextLocalFloatAddr = LOCAL_FLOAT_START;
        nextLocalStringAddr = LOCAL_STRING_START;
    }
    
    /**
     * Obtiene información de debug del estado actual
     * 
     * @return String con el estado de los contadores
     */
    public String getDebugInfo() {
        return String.format(
            "VirtualAddressManager State:\n" +
            "  Global: int=%d, float=%d, string=%d\n" +
            "  Local: int=%d, float=%d, string=%d\n" +
            "  Constants: int=%d, float=%d, string=%d\n" +
            "  Temporals: int=%d, float=%d, string=%d\n" +
            "  Constants in table: %d",
            nextGlobalIntAddr, nextGlobalFloatAddr, nextGlobalStringAddr,
            nextLocalIntAddr, nextLocalFloatAddr, nextLocalStringAddr,
            nextConstIntAddr, nextConstFloatAddr, nextConstStringAddr,
            nextTempIntAddr, nextTempFloatAddr, nextTempStringAddr,
            constantTable.size()
        );
    }
    
    /**
     * Imprime la tabla de constantes
     */
    public void printConstantTable() {
        System.out.println("=== TABLA DE CONSTANTES ===");
        for (Map.Entry<String, Integer> entry : constantTable.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}
