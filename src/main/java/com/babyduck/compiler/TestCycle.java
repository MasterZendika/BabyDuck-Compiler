package com.babyduck.compiler;

import com.babyduck.compiler.semantic.SemanticListener;
import com.babyduck.compiler.vm.VirtualMachine;
import com.babyduck.grammar.BabyDuckLexer;
import com.babyduck.grammar.BabyDuckParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

/**
 * Test simple para verificar que los ciclos while funcionan correctamente
 */
public class TestCycle {

    public static void main(String[] args) {
        String code = """
            program multiples_funciones;
            var
                a, b : int;

            void funcion1() {
                print("Ejecutando funcion 1");
            }

            void funcion2() {
                print("Ejecutando funcion 2");
            }

            void funcion3() {
                print("Ejecutando funcion 3");
            }

            main {
                print("=== PRUEBA DE MULTIPLES FUNCIONES ===");

                a = 10;
                b = 20;

                print("Variables iniciales:");
                print("a =");
                print(a);
                print("b =");
                print(b);

                print("Llamando funciones:");
                funcion1();
                funcion2();
                funcion3();

                print("=== FUNCIONES COMPLETADAS ===");
            }
            end
            """;

        System.out.println("🧪 PRUEBA 4: MÚLTIPLES FUNCIONES - BABY_DUCK");
        System.out.println("═".repeat(50));
        System.out.println("📝 Código a probar:");
        System.out.println(code);
        System.out.println("═".repeat(50));

        try {
            // Compilar
            var input = CharStreams.fromString(code);
            var lexer = new BabyDuckLexer(input);
            var tokens = new CommonTokenStream(lexer);
            var parser = new BabyDuckParser(tokens);

            ParseTree tree = parser.programa();

            SemanticListener semanticListener = new SemanticListener();
            ParseTreeWalker walker = new ParseTreeWalker();
            walker.walk(semanticListener, tree);

            System.out.println("✅ Compilación exitosa");

            // Mostrar cuádruplos
            var quadruples = semanticListener.getQuadrupleGenerator().getQuadruples();
            System.out.println("\n📋 CUÁDRUPLOS GENERADOS:");
            System.out.println("─".repeat(30));
            for (int i = 0; i < quadruples.size(); i++) {
                System.out.println(i + ": " + quadruples.get(i).toFormattedString());
            }

            // Ejecutar
            System.out.println("\n🖥️ EJECUTANDO EN MÁQUINA VIRTUAL:");
            System.out.println("─".repeat(30));

            VirtualMachine vm = new VirtualMachine(quadruples, semanticListener.getQuadrupleGenerator().getNameMapper());
            vm.setDebugMode(true); // Activar debug para ver qué pasa
            vm.execute();

            System.out.println("\n📺 SALIDA DEL PROGRAMA:");
            System.out.println("─".repeat(30));
            System.out.println(vm.getProgramOutput());

        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
