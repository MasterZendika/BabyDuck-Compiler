package com.babyduck.compiler.quadruple;

import java.util.HashMap;
import java.util.Map;

/**
 * Mapea direcciones virtuales a nombres legibles para mostrar en el IDE
 */
public class AddressNameMapper {

    private Map<Integer, String> addressToName;
    private int temporalCounter;

    public AddressNameMapper() {
        this.addressToName = new HashMap<>();
        this.temporalCounter = 1;
        initializeConstantNames();
    }

    /**
     * Inicializa nombres para constantes comunes
     */
    private void initializeConstantNames() {
        // No inicializamos nada aquí, se asignarán dinámicamente
        // según el orden en que aparezcan las constantes
    }

    /**
     * Registra una variable con su nombre
     */
    public void registerVariable(int address, String name) {
        addressToName.put(address, name);
    }

    /**
     * Registra una constante con su valor como nombre
     */
    public void registerConstant(int address, String value) {
        // Para strings, usar el valor completo
        if (value.startsWith("\"") && value.endsWith("\"")) {
            addressToName.put(address, value);
        } else if (isNumeric(value)) {
            // Para números, decidir si usar valor real o letra simbólica
            if (shouldUseSymbolicName(value)) {
                // Usar letra simbólica (A, B, C, etc.)
                String symbolicName = getSymbolicName(address);
                addressToName.put(address, symbolicName);
            } else {
                // Usar valor real (15, 25, 2.0, etc.)
                addressToName.put(address, value);
            }
        } else {
            addressToName.put(address, value);
        }
    }

    /**
     * Determina si una constante numérica debe usar nombre simbólico
     */
    private boolean shouldUseSymbolicName(String value) {
        // CAMBIO: Usar siempre valores reales para mejor claridad en el IDE
        // Los usuarios prefieren ver los valores reales (5, 3, 10) en lugar de letras (A, B, C)
        return false; // Siempre usar valores reales
    }

    /**
     * Obtiene el nombre simbólico para una dirección (A, B, C, etc.)
     */
    private String getSymbolicName(int address) {
        int index = address - 7000;
        if (index >= 0 && index < 26) {
            return String.valueOf((char)('A' + index));
        } else {
            return "const" + index;
        }
    }

    /**
     * Obtiene el siguiente nombre de temporal (t1, t2, t3, etc.)
     */
    public String getNextTemporalName() {
        return "t" + temporalCounter++;
    }

    /**
     * Registra una temporal con su nombre
     */
    public void registerTemporal(int address) {
        String temporalName = getNextTemporalName();
        addressToName.put(address, temporalName);
    }

    /**
     * Obtiene el nombre legible de una dirección
     */
    public String getName(int address) {
        if (address == -1) {
            return "-";
        }

        String name = addressToName.get(address);
        if (name != null) {
            return name;
        }

        // Generar nombres automáticos según el rango
        if (address >= 1000 && address < 4000) {
            // Variables globales - usar nombres de variables reales si están disponibles
            String varName = "var" + (address - 1000);
            addressToName.put(address, varName);
            return varName;
        } else if (address >= 4000 && address < 7000) {
            // Variables locales
            String localName = "local" + (address - 4000);
            addressToName.put(address, localName);
            return localName;
        } else if (address >= 7000 && address < 10000) {
            // Constantes - usar el valor real si no está registrado
            String constName = "const" + (address - 7000);
            addressToName.put(address, constName);
            return constName;
        } else if (address >= 10000 && address < 13000) {
            // Temporales
            String tempName = "t" + (address - 10000 + 1);
            addressToName.put(address, tempName);
            return tempName;
        } else {
            return "addr_" + address;
        }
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
     * Resetea el contador de temporales
     */
    public void resetTemporalCounter() {
        this.temporalCounter = 1;
    }

    /**
     * Obtiene todos los mapeos registrados
     */
    public Map<Integer, String> getAllMappings() {
        return new HashMap<>(addressToName);
    }
}
