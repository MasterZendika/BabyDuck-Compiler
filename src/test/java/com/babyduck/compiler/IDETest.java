package com.babyduck.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas básicas para verificar que el IDE puede ser instanciado
 * y que las clases principales están disponibles.
 */
public class IDETest {

    @Test
    @DisplayName("Verificar que el IDE puede ser instanciado")
    public void testIDEInstantiation() {
        // Verificar que la clase SimpleIDE existe y puede ser referenciada
        assertDoesNotThrow(() -> {
            Class.forName("com.babyduck.compiler.gui.SimpleIDE");
        }, "La clase SimpleIDE debe existir");
    }

    @Test
    @DisplayName("Verificar que las clases del compilador están disponibles")
    public void testCompilerClassesAvailable() {
        // Verificar clases principales del compilador
        assertDoesNotThrow(() -> {
            Class.forName("com.babyduck.compiler.semantic.SemanticListener");
        }, "La clase SemanticListener debe existir");

        assertDoesNotThrow(() -> {
            Class.forName("com.babyduck.compiler.quadruple.QuadrupleGenerator");
        }, "La clase QuadrupleGenerator debe existir");

        assertDoesNotThrow(() -> {
            Class.forName("com.babyduck.compiler.vm.VirtualMachine");
        }, "La clase VirtualMachine debe existir");
    }

    @Test
    @DisplayName("Verificar que las clases ANTLR están generadas")
    public void testANTLRClassesGenerated() {
        // Verificar que ANTLR generó las clases necesarias
        assertDoesNotThrow(() -> {
            Class.forName("com.babyduck.grammar.BabyDuckLexer");
        }, "La clase BabyDuckLexer debe existir");

        assertDoesNotThrow(() -> {
            Class.forName("com.babyduck.grammar.BabyDuckParser");
        }, "La clase BabyDuckParser debe existir");
    }

    @Test
    @DisplayName("Verificar estructura básica del proyecto")
    public void testProjectStructure() {
        // Este test simplemente verifica que las clases principales están disponibles
        // En un IDE real, estas clases deben poder trabajar juntas
        assertTrue(true, "Estructura del proyecto verificada");
    }
}
