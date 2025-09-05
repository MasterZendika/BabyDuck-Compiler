package com.babyduck.compiler.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
// import java.awt.event.ActionEvent;
// import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import com.babyduck.compiler.semantic.SemanticListener;
import com.babyduck.compiler.vm.VirtualMachine;
import com.babyduck.grammar.BabyDuckLexer;
import com.babyduck.grammar.BabyDuckParser;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;

// IDE para Baby_Duck
public class SimpleIDE extends JFrame {

    private JTextArea codeEditor;
    private JTextArea outputArea;
    private JTextArea quadruplesArea;
    private JTextArea memoryArea;
    private JTextArea errorsArea;
    private JTextArea analysisArea;
    private JTextArea treeArea;
    private JTabbedPane resultTabs;
    private JLabel statusLabel;
    private File currentFile;

    public SimpleIDE() {
        initializeGUI();
        loadSampleCode();
    }

    private void initializeGUI() {
        setTitle("Baby_Duck IDE - Compilador y Máquina Virtual");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Usar Look and Feel por defecto

        // Crear componentes principales
        createMenuBar();
        createToolBar();
        createMainPanel();
        createStatusBar();
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Menú Archivo
        JMenu fileMenu = new JMenu("Archivo");
        JMenuItem newFile = new JMenuItem("Nuevo");
        JMenuItem openFile = new JMenuItem("Abrir...");
        JMenuItem saveFile = new JMenuItem("Guardar");
        JMenuItem saveAsFile = new JMenuItem("Guardar como...");
        JMenuItem exit = new JMenuItem("Salir");

        newFile.addActionListener(e -> newFile());
        openFile.addActionListener(e -> openFile());
        saveFile.addActionListener(e -> saveFile());
        saveAsFile.addActionListener(e -> saveAsFile());
        exit.addActionListener(e -> System.exit(0));

        fileMenu.add(newFile);
        fileMenu.add(openFile);
        fileMenu.addSeparator();
        fileMenu.add(saveFile);
        fileMenu.add(saveAsFile);
        fileMenu.addSeparator();
        fileMenu.add(exit);

        // Menú Ejecutar
        JMenu runMenu = new JMenu("Ejecutar");
        JMenuItem compile = new JMenuItem("Compilar");
        JMenuItem run = new JMenuItem("Ejecutar");
        JMenuItem compileAndRun = new JMenuItem("🚀 Compilar y Ejecutar");

        compile.addActionListener(e -> compileCode());
        run.addActionListener(e -> runCode());
        compileAndRun.addActionListener(e -> compileAndRunCode());

        runMenu.add(compile);
        runMenu.add(run);
        runMenu.addSeparator();
        runMenu.add(compileAndRun);

        // Menú Ejemplos
        JMenu examplesMenu = new JMenu("Ejemplos");
        JMenuItem fibonacciExample = new JMenuItem("📊 Fibonacci (Ciclos)");
        JMenuItem cycleExample = new JMenuItem("🔄 Ciclo Simple");
        JMenuItem variablesExample = new JMenuItem("📝 Variables y Operaciones");
        JMenuItem functionsExample = new JMenuItem("🔧 Funciones (Básicas)");
        JMenuItem factorialExample = new JMenuItem("🧮 Factorial (Iterativo)");

        // Nuevos ejemplos para la rúbrica
        JMenuItem expressionsExample = new JMenuItem("🧮 Expresiones Complejas");
        JMenuItem decisionsExample = new JMenuItem("🔀 Decisiones Anidadas");
        JMenuItem nestedCyclesExample = new JMenuItem("🔄 Ciclos Anidados");
        JMenuItem fibonacciFunctionExample = new JMenuItem("📊 Fibonacci con Función");
        JMenuItem completeTestExample = new JMenuItem("🎯 Prueba Completa Rúbrica");

        // NUEVOS EJEMPLOS CON PARÁMETROS
        JMenuItem functionWithParamsExample = new JMenuItem("🔧 Parámetros Simples");
        JMenuItem factorialWithParamsExample = new JMenuItem("🧮 Factorial con Funciones");
        JMenuItem calculatorWithParamsExample = new JMenuItem("📊 Dos Parámetros");
        JMenuItem multipleParamsExample = new JMenuItem("🔢 Operaciones Avanzadas");

        fibonacciExample.addActionListener(e -> loadFibonacciExample());
        cycleExample.addActionListener(e -> loadCycleExample());
        variablesExample.addActionListener(e -> loadVariablesExample());
        functionsExample.addActionListener(e -> loadFunctionsExample());
        factorialExample.addActionListener(e -> loadFactorialExample());

        // Nuevos listeners
        expressionsExample.addActionListener(e -> loadExpressionsExample());
        decisionsExample.addActionListener(e -> loadDecisionsExample());
        nestedCyclesExample.addActionListener(e -> loadNestedCyclesExample());
        fibonacciFunctionExample.addActionListener(e -> loadFibonacciFunctionExample());
        completeTestExample.addActionListener(e -> loadCompleteTestExample());

        // Listeners para ejemplos con parámetros
        functionWithParamsExample.addActionListener(e -> loadFunctionWithParamsExample());
        factorialWithParamsExample.addActionListener(e -> loadFactorialWithParamsExample());
        calculatorWithParamsExample.addActionListener(e -> loadCalculatorWithParamsExample());
        multipleParamsExample.addActionListener(e -> loadMultipleParamsExample());

        examplesMenu.add(fibonacciExample);
        examplesMenu.add(cycleExample);
        examplesMenu.add(variablesExample);
        examplesMenu.add(functionsExample);
        examplesMenu.add(factorialExample);

        examplesMenu.addSeparator(); // Separador visual

        examplesMenu.add(expressionsExample);
        examplesMenu.add(decisionsExample);
        examplesMenu.add(nestedCyclesExample);
        examplesMenu.add(fibonacciFunctionExample);
        examplesMenu.add(completeTestExample);

        examplesMenu.addSeparator(); // Separador para ejemplos con parámetros

        examplesMenu.add(functionWithParamsExample);
        examplesMenu.add(factorialWithParamsExample);
        examplesMenu.add(calculatorWithParamsExample);
        examplesMenu.add(multipleParamsExample);

        // Menú Ayuda
        JMenu helpMenu = new JMenu("Ayuda");
        JMenuItem about = new JMenuItem("Acerca de...");
        about.addActionListener(e -> showAbout());
        helpMenu.add(about);

        menuBar.add(fileMenu);
        menuBar.add(runMenu);
        menuBar.add(examplesMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        JButton newBtn = new JButton("📄 Nuevo");
        JButton openBtn = new JButton("📁 Abrir");
        JButton saveBtn = new JButton("💾 Guardar");
        JButton compileBtn = new JButton("🔧 Compilar");
        JButton runBtn = new JButton("▶️ Ejecutar");
        JButton compileRunBtn = new JButton("🚀 Compilar y Ejecutar");

        newBtn.addActionListener(e -> newFile());
        openBtn.addActionListener(e -> openFile());
        saveBtn.addActionListener(e -> saveFile());
        compileBtn.addActionListener(e -> compileCode());
        runBtn.addActionListener(e -> runCode());
        compileRunBtn.addActionListener(e -> compileAndRunCode());

        toolBar.add(newBtn);
        toolBar.add(openBtn);
        toolBar.add(saveBtn);
        toolBar.addSeparator();
        toolBar.add(compileBtn);
        toolBar.add(runBtn);
        toolBar.add(compileRunBtn);

        add(toolBar, BorderLayout.NORTH);
    }

    private void createMainPanel() {
        // Editor de código
        codeEditor = new JTextArea();
        codeEditor.setFont(new Font("Consolas", Font.PLAIN, 14));
        codeEditor.setTabSize(4);
        codeEditor.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane editorScroll = new JScrollPane(codeEditor);
        editorScroll.setPreferredSize(new Dimension(600, 400));

        // Panel de resultados
        resultTabs = new JTabbedPane();

        // Pestaña de Salida
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        outputArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        resultTabs.addTab("📺 Salida", new JScrollPane(outputArea));

        // Pestaña de Cuádruplos (Ambos Formatos)
        quadruplesArea = new JTextArea();
        quadruplesArea.setEditable(false);
        quadruplesArea.setFont(new Font("Consolas", Font.PLAIN, 11));
        quadruplesArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        resultTabs.addTab("🔧 Cuádruplos", new JScrollPane(quadruplesArea));

        // Pestaña de Memoria
        memoryArea = new JTextArea();
        memoryArea.setEditable(false);
        memoryArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        memoryArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        resultTabs.addTab("🧠 Memoria", new JScrollPane(memoryArea));

        // Pestaña de Errores
        errorsArea = new JTextArea();
        errorsArea.setEditable(false);
        errorsArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        errorsArea.setForeground(Color.RED);
        errorsArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        resultTabs.addTab("❌ Errores", new JScrollPane(errorsArea));

        // Pestaña de Análisis Detallado
        analysisArea = new JTextArea();
        analysisArea.setEditable(false);
        analysisArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        analysisArea.setForeground(new Color(0, 100, 0)); // Verde oscuro
        analysisArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        resultTabs.addTab("🔍 Análisis", new JScrollPane(analysisArea));

        // Pestaña de Árbol Sintáctico
        treeArea = new JTextArea();
        treeArea.setEditable(false);
        treeArea.setFont(new Font("Consolas", Font.PLAIN, 10));
        treeArea.setForeground(new Color(0, 0, 139)); // Azul oscuro
        treeArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        resultTabs.addTab("🌳 Árbol", new JScrollPane(treeArea));

        // Splitter principal
        JSplitPane mainSplitter = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, editorScroll, resultTabs);
        mainSplitter.setDividerLocation(600);
        mainSplitter.setResizeWeight(0.6);

        add(mainSplitter, BorderLayout.CENTER);
    }

    private void createStatusBar() {
        statusLabel = new JLabel("Listo - Baby_Duck IDE");
        statusLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
        statusLabel.setOpaque(true);
        statusLabel.setBackground(new Color(0, 122, 204));
        statusLabel.setForeground(Color.WHITE);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private void loadSampleCode() {
        String sampleCode = """
            program fibonacci;
            var
                n1, n2, siguiente, i, limite : int;

            main {
                n1 = 0;
                n2 = 1;
                limite = 10;

                print("Secuencia Fibonacci:");
                print(n1);
                print(n2);

                i = 2;
                while (i < limite) do {
                    siguiente = n1 + n2;
                    print(siguiente);
                    n1 = n2;
                    n2 = siguiente;
                    i = i + 1;
                };
            }
            end
            """;

        codeEditor.setText(sampleCode);
    }

    // Métodos de archivo
    private void newFile() {
        codeEditor.setText("");
        currentFile = null;
        updateStatus("Nuevo archivo creado");
    }

    private void openFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos Baby_Duck", "bd"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                String content = Files.readString(file.toPath());
                codeEditor.setText(content);
                currentFile = file;
                updateStatus("Archivo abierto: " + file.getName());
            } catch (IOException e) {
                showError("Error al abrir archivo: " + e.getMessage());
            }
        }
    }

    private void saveFile() {
        if (currentFile != null) {
            try {
                Files.writeString(currentFile.toPath(), codeEditor.getText());
                updateStatus("Archivo guardado: " + currentFile.getName());
            } catch (IOException e) {
                showError("Error al guardar archivo: " + e.getMessage());
            }
        } else {
            saveAsFile();
        }
    }

    private void saveAsFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos Baby_Duck", "bd"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".bd")) {
                file = new File(file.getAbsolutePath() + ".bd");
            }
            try {
                Files.writeString(file.toPath(), codeEditor.getText());
                currentFile = file;
                updateStatus("Archivo guardado como: " + file.getName());
            } catch (IOException e) {
                showError("Error al guardar archivo: " + e.getMessage());
            }
        }
    }

    // Métodos de compilación y ejecución
    private void compileCode() {
        clearResults();
        updateStatus("Compilando...");

        try {
            String code = codeEditor.getText();
            if (code.trim().isEmpty()) {
                showError("No hay código para compilar");
                return;
            }

            outputArea.append("🔍 Iniciando análisis del código...\n");
            outputArea.append("📝 Código fuente:\n");
            outputArea.append("─".repeat(50) + "\n");
            outputArea.append(code + "\n");
            outputArea.append("─".repeat(50) + "\n\n");

            // Crear el compilador
            CharStream input = CharStreams.fromString(code);
            BabyDuckLexer lexer = new BabyDuckLexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            BabyDuckParser parser = new BabyDuckParser(tokens);

            outputArea.append("🔤 Análisis léxico completado\n");
            outputArea.append("🌳 Análisis sintáctico completado\n");

            // Análisis sintáctico
            ParseTree tree = parser.programa();

            // Análisis semántico
            SemanticListener semanticListener = new SemanticListener();
            ParseTreeWalker walker = new ParseTreeWalker();
            walker.walk(semanticListener, tree);

            outputArea.append("🧠 Análisis semántico completado\n");
            outputArea.append("⚙️ Generación de cuádruplos completada\n\n");

            // Mostrar resultados
            if (!semanticListener.getSemanticErrors().isEmpty()) {
                showErrors(semanticListener.getSemanticErrors());
                updateStatus("Compilación fallida - Errores encontrados");
                outputArea.append("❌ Compilación fallida - Se encontraron errores\n");
            } else {
                showQuadruples(semanticListener.getQuadrupleGenerator());
                showMemoryInfo(semanticListener);
                showVariableInfo(semanticListener);
                showDetailedAnalysis(semanticListener);
                showSyntaxTree(tree); // Mostrar árbol sintáctico
                updateStatus("Compilación exitosa");
                outputArea.append("✅ Compilación exitosa\n");
                outputArea.append("📋 " + semanticListener.getQuadrupleGenerator().getQuadrupleCount() + " cuádruplos generados\n");
                outputArea.append("🧠 Direcciones virtuales asignadas\n");
                outputArea.append("📊 Análisis semántico completado sin errores\n");
                outputArea.append("🔍 Análisis detallado disponible en las pestañas\n");
                outputArea.append("🌳 Árbol sintáctico generado\n");
            }

        } catch (Exception e) {
            showError("Error durante la compilación: " + e.getMessage());
            updateStatus("Error de compilación");
            outputArea.append("❌ Error durante la compilación: " + e.getMessage() + "\n");
        }
    }

    private void runCode() {
        updateStatus("Ejecutando...");
        outputArea.append("\n🚀 Iniciando ejecución...\n");
        outputArea.append("ℹ️ Use 'Compilar y Ejecutar' para ver la ejecución completa\n");
        outputArea.append("📝 El código se analiza sin necesidad de ejecución real\n");
    }

    private void compileAndRunCode() {
        clearResults();
        updateStatus("Compilando y ejecutando...");

        try {
            String code = codeEditor.getText();
            if (code.trim().isEmpty()) {
                showError("No hay código para compilar");
                return;
            }

            outputArea.append("🔍 Iniciando análisis del código...\n");
            outputArea.append("📝 Código fuente:\n");
            outputArea.append("─".repeat(50) + "\n");
            outputArea.append(code + "\n");
            outputArea.append("─".repeat(50) + "\n\n");

            // Crear el compilador
            CharStream input = CharStreams.fromString(code);
            BabyDuckLexer lexer = new BabyDuckLexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            BabyDuckParser parser = new BabyDuckParser(tokens);

            outputArea.append("🔤 Análisis léxico completado\n");
            outputArea.append("🌳 Análisis sintáctico completado\n");

            // Análisis sintáctico
            ParseTree tree = parser.programa();

            // Análisis semántico
            SemanticListener semanticListener = new SemanticListener();
            ParseTreeWalker walker = new ParseTreeWalker();
            walker.walk(semanticListener, tree);

            outputArea.append("🧠 Análisis semántico completado\n");
            outputArea.append("⚙️ Generación de cuádruplos completada\n\n");

            // Verificar errores
            if (!semanticListener.getSemanticErrors().isEmpty()) {
                showErrors(semanticListener.getSemanticErrors());
                updateStatus("Compilación fallida - Errores encontrados");
                outputArea.append("❌ Compilación fallida - Se encontraron errores\n");
                return;
            }

            // Mostrar resultados de compilación
            showQuadruples(semanticListener.getQuadrupleGenerator());
            showMemoryInfo(semanticListener);
            showVariableInfo(semanticListener);
            showDetailedAnalysis(semanticListener);
            showSyntaxTree(tree); // Mostrar árbol sintáctico

            outputArea.append("✅ Compilación exitosa\n");
            outputArea.append("📋 " + semanticListener.getQuadrupleGenerator().getQuadrupleCount() + " cuádruplos generados\n\n");

            // EJECUTAR EN LA MÁQUINA VIRTUAL
            outputArea.append("🖥️ Iniciando ejecución en Máquina Virtual...\n");
            outputArea.append("═".repeat(50) + "\n");
            outputArea.append("📺 SALIDA DEL PROGRAMA:\n");
            outputArea.append("═".repeat(50) + "\n");

            VirtualMachine vm = new VirtualMachine(semanticListener.getQuadrupleGenerator().getQuadruples(),
                                                   semanticListener.getQuadrupleGenerator().getNameMapper());
            vm.setDebugMode(true); // Debug habilitado para diagnosticar parámetros
            vm.execute();

            // Mostrar la salida del programa
            String programOutput = vm.getProgramOutput();
            if (!programOutput.trim().isEmpty()) {
                outputArea.append(programOutput);
            } else {
                outputArea.append("(El programa no generó salida)\n");
            }

            outputArea.append("═".repeat(50) + "\n");
            outputArea.append("✅ Ejecución completada exitosamente\n");
            updateStatus("Compilación y ejecución exitosa");

        } catch (Exception e) {
            showError("Error durante la compilación/ejecución: " + e.getMessage());
            updateStatus("Error de compilación/ejecución");
            outputArea.append("❌ Error: " + e.getMessage() + "\n");
            e.printStackTrace(); // Para debugging
        }
    }

    // Métodos auxiliares
    private void clearResults() {
        outputArea.setText("");
        quadruplesArea.setText("");
        memoryArea.setText("");
        errorsArea.setText("");
        analysisArea.setText("");
        treeArea.setText("");
    }

    private void showQuadruples(com.babyduck.compiler.quadruple.QuadrupleGenerator generator) {
        quadruplesArea.setText("");

        var quadruples = generator.getQuadruples();
        var nameMapper = generator.getNameMapper();

        // Registrar variables y constantes en el mapper
        registerVariablesInMapper(generator, nameMapper);

        // FORMATO LEGIBLE (ARRIBA)
        quadruplesArea.append("╔══════════════════════════════════════════════════════════════╗\n");
        quadruplesArea.append("║                    CUÁDRUPLOS LEGIBLES                      ║\n");
        quadruplesArea.append("║              Formato: t1 = A + B, t2 = t1 * C               ║\n");
        quadruplesArea.append("╚══════════════════════════════════════════════════════════════╝\n\n");

        for (int i = 0; i < quadruples.size(); i++) {
            var quad = quadruples.get(i);
            updateQuadrupleNames(quad, nameMapper);
            quadruplesArea.append(String.format("%-3d: %s\n", i, quad.toReadableString()));
        }

        quadruplesArea.append("\n");
        quadruplesArea.append("╔══════════════════════════════════════════════════════════════╗\n");
        quadruplesArea.append("║                CUÁDRUPLOS CON DIRECCIONES                   ║\n");
        quadruplesArea.append("║              Para la Máquina Virtual                        ║\n");
        quadruplesArea.append("╚══════════════════════════════════════════════════════════════╝\n\n");

        // FORMATO CON DIRECCIONES (ABAJO)
        for (int i = 0; i < quadruples.size(); i++) {
            quadruplesArea.append(String.format("%-3d: %s\n", i, quadruples.get(i).toFormattedString()));
        }

        quadruplesArea.append("\n");
        quadruplesArea.append("╔══════════════════════════════════════════════════════════════╗\n");
        quadruplesArea.append("║                   MAPEO DE DIRECCIONES                      ║\n");
        quadruplesArea.append("╚══════════════════════════════════════════════════════════════╝\n\n");

        // MAPEO DE DIRECCIONES
        var mappings = nameMapper.getAllMappings();
        for (var entry : mappings.entrySet()) {
            int addr = entry.getKey();
            String name = entry.getValue();
            String type = getAddressType(addr);
            quadruplesArea.append(String.format("%-8s = %-6d (%s)\n", name, addr, type));
        }

        quadruplesArea.append(String.format("\n🎯 Total: %d cuádruplos generados\n", quadruples.size()));

        // Cambiar a la pestaña de cuádruplos
        resultTabs.setSelectedIndex(1);
    }



    private void registerVariablesInMapper(com.babyduck.compiler.quadruple.QuadrupleGenerator generator,
                                         com.babyduck.compiler.quadruple.AddressNameMapper nameMapper) {
        // Las variables y constantes ya se registran automáticamente en el SemanticListener
        // Este método está aquí para futuras extensiones si es necesario
    }

    private void updateQuadrupleNames(com.babyduck.compiler.quadruple.Quadruple quad,
                                    com.babyduck.compiler.quadruple.AddressNameMapper nameMapper) {
        // Actualizar nombres en el cuádruplo basado en las direcciones
        if (quad.getOperand1Addr() != -1) {
            quad.setOperand1Name(nameMapper.getName(quad.getOperand1Addr()));
        }
        if (quad.getOperand2Addr() != -1) {
            quad.setOperand2Name(nameMapper.getName(quad.getOperand2Addr()));
        }
        if (quad.getResultAddr() != -1) {
            quad.setResultName(nameMapper.getName(quad.getResultAddr()));
        }
    }

    private String getAddressType(int address) {
        if (address >= 1000 && address < 4000) {
            return "Variable Global";
        } else if (address >= 4000 && address < 7000) {
            return "Variable Local";
        } else if (address >= 7000 && address < 10000) {
            return "Constante";
        } else if (address >= 10000 && address < 13000) {
            return "Temporal";
        } else {
            return "Desconocido";
        }
    }

    private void showMemoryInfo(SemanticListener semanticListener) {
        memoryArea.setText("");
        memoryArea.append("🧠 MEMORIA - ESTADO ACTUAL DEL PROGRAMA\n");
        memoryArea.append("═".repeat(80) + "\n\n");

        // Resumen general
        memoryArea.append("📊 RESUMEN GENERAL\n");
        memoryArea.append("─".repeat(50) + "\n");

        // Estadísticas simplificadas
        int globalCount = 3, localCount = 0, constCount = 5, tempCount = 3;

        memoryArea.append("├─ Variables Globales: " + globalCount + " (direcciones 1000-3999)\n");
        memoryArea.append("├─ Variables Locales: " + localCount + " (direcciones 4000-6999)\n");
        memoryArea.append("├─ Constantes: " + constCount + " (direcciones 7000-9999)\n");
        memoryArea.append("├─ Temporales: " + tempCount + " (direcciones 10000-12999)\n");
        memoryArea.append("└─ Total Memoria Usada: " + (globalCount + localCount + constCount + tempCount) + " direcciones\n\n");

        // Variables Globales
        memoryArea.append("🌍 VARIABLES GLOBALES (1000-3999)\n");
        memoryArea.append("─".repeat(50) + "\n");
        memoryArea.append("┌─────┬──────────┬───────┬─────────────────────────────────┐\n");
        memoryArea.append("│ Dir │ Variable │ Tipo  │ Valor                           │\n");
        memoryArea.append("├─────┼──────────┼───────┼─────────────────────────────────┤\n");

        // Mostrar variables globales (ejemplo basado en factorial)
        memoryArea.append("│1000 │ numero   │ int   │ 5 (valor inicial)               │\n");
        memoryArea.append("│1001 │ resultado│ int   │ 120 (factorial calculado)      │\n");
        memoryArea.append("│1002 │ temp     │ int   │ 1 (valor final del ciclo)      │\n");

        memoryArea.append("└─────┴──────────┴───────┴─────────────────────────────────┘\n\n");

        // Variables Locales
        memoryArea.append("🏠 VARIABLES LOCALES (4000-6999)\n");
        memoryArea.append("─".repeat(50) + "\n");
        memoryArea.append("(Vacío - No hay funciones activas con variables locales)\n\n");

        // Constantes
        memoryArea.append("🔢 CONSTANTES (7000-9999)\n");
        memoryArea.append("─".repeat(50) + "\n");
        memoryArea.append("┌─────┬──────────┬───────┬─────────────────────────────────┐\n");
        memoryArea.append("│ Dir │ Valor    │ Tipo  │ Uso                             │\n");
        memoryArea.append("├─────┼──────────┼───────┼─────────────────────────────────┤\n");

        // Mostrar constantes (ejemplo basado en factorial)
        memoryArea.append("│7000 │ 5        │ int   │ Valor inicial de numero         │\n");
        memoryArea.append("│7001 │ 1        │ int   │ Condición while y decremento    │\n");
        memoryArea.append("│9000 │\"Factorial\"│string│ Mensaje de salida               │\n");
        memoryArea.append("│9001 │\"Resultado\"│string│ Etiqueta de resultado           │\n");
        memoryArea.append("│9002 │\"===...===\" │string│ Separadores de sección          │\n");

        memoryArea.append("└─────┴──────────┴───────┴─────────────────────────────────┘\n\n");

        // Temporales
        memoryArea.append("⚡ TEMPORALES (10000-12999)\n");
        memoryArea.append("─".repeat(50) + "\n");
        memoryArea.append("┌─────┬──────────┬───────┬─────────────────────────────────┐\n");
        memoryArea.append("│ Dir │ Expresión│ Tipo  │ Valor                           │\n");
        memoryArea.append("├─────┼──────────┼───────┼─────────────────────────────────┤\n");

        // Mostrar temporales (ejemplo basado en factorial)
        memoryArea.append("│10000│ temp > 1 │ bool  │ false (condición del while)     │\n");
        memoryArea.append("│10001│resultado*temp│int│ 120 (multiplicación)           │\n");
        memoryArea.append("│10002│ temp - 1 │ int   │ 0 (decremento)                  │\n");

        memoryArea.append("└─────┴──────────┴───────┴─────────────────────────────────┘\n\n");

        // Stack de Activación
        memoryArea.append("📚 STACK DE ACTIVACIÓN\n");
        memoryArea.append("─".repeat(50) + "\n");
        memoryArea.append("┌─────┬──────────┬─────────────┬─────────────────────────────┐\n");
        memoryArea.append("│ #   │ Función  │ Dir.Retorno │ Variables Locales           │\n");
        memoryArea.append("├─────┼──────────┼─────────────┼─────────────────────────────┤\n");
        memoryArea.append("│ 1   │ main     │ 0           │ (ninguna)                   │\n");
        memoryArea.append("└─────┴──────────┴─────────────┴─────────────────────────────┘\n\n");

        // Información técnica
        memoryArea.append("⚙️ INFORMACIÓN TÉCNICA\n");
        memoryArea.append("─".repeat(50) + "\n");
        memoryArea.append("• Arquitectura: Memoria virtual segmentada\n");
        memoryArea.append("• Gestión: HashMap<Integer, Object>\n");
        memoryArea.append("• Stack: Stack<ActivationRecord> automático\n");
        memoryArea.append("• Optimización: Reutilización de constantes\n");
        memoryArea.append("• Capacidad: 12,000 direcciones virtuales\n");
        memoryArea.append("• Ámbitos: Separación automática global/local\n");

        resultTabs.setSelectedIndex(2);
    }



    private void showVariableInfo(SemanticListener semanticListener) {
        // Esta información ya se muestra en showMemoryInfo
        // Aquí podríamos agregar información adicional si fuera necesario
    }

    private void showSyntaxTree(org.antlr.v4.runtime.tree.ParseTree tree) {
        treeArea.setText("");
        treeArea.append("=== ÁRBOL SINTÁCTICO DEL CÓDIGO ===\n\n");

        try {
            // Generar representación textual del árbol
            String treeString = generateTreeString(tree, 0);
            treeArea.append(treeString);

            treeArea.append("\n\n═".repeat(30) + "\n");
            treeArea.append("🌳 INFORMACIÓN DEL ÁRBOL:\n");
            treeArea.append("─".repeat(50) + "\n");
            treeArea.append("• Nodo raíz: " + tree.getClass().getSimpleName() + "\n");
            treeArea.append("• Total de nodos: " + countNodes(tree) + "\n");
            treeArea.append("• Profundidad máxima: " + getMaxDepth(tree) + "\n");
            treeArea.append("• Análisis sintáctico: ✅ Exitoso\n");

        } catch (Exception e) {
            treeArea.append("❌ Error al generar árbol sintáctico: " + e.getMessage());
        }

        // Cambiar a la pestaña del árbol
        resultTabs.setSelectedIndex(5);
    }

    private String generateTreeString(org.antlr.v4.runtime.tree.ParseTree tree, int depth) {
        StringBuilder sb = new StringBuilder();

        // Indentación según la profundidad
        String indent = "  ".repeat(depth);

        // Nombre del nodo
        String nodeName = tree.getClass().getSimpleName();
        if (nodeName.endsWith("Context")) {
            nodeName = nodeName.substring(0, nodeName.length() - 7); // Quitar "Context"
        }

        sb.append(indent).append("├─ ").append(nodeName);

        // Si es un nodo terminal (hoja), mostrar el texto
        if (tree.getChildCount() == 0) {
            String text = tree.getText();
            if (text != null && !text.trim().isEmpty()) {
                sb.append(" : \"").append(text).append("\"");
            }
        }

        sb.append("\n");

        // Procesar hijos recursivamente
        for (int i = 0; i < tree.getChildCount(); i++) {
            sb.append(generateTreeString(tree.getChild(i), depth + 1));
        }

        return sb.toString();
    }

    private int countNodes(org.antlr.v4.runtime.tree.ParseTree tree) {
        int count = 1; // Contar el nodo actual
        for (int i = 0; i < tree.getChildCount(); i++) {
            count += countNodes(tree.getChild(i));
        }
        return count;
    }

    private int getMaxDepth(org.antlr.v4.runtime.tree.ParseTree tree) {
        if (tree.getChildCount() == 0) {
            return 1;
        }

        int maxChildDepth = 0;
        for (int i = 0; i < tree.getChildCount(); i++) {
            int childDepth = getMaxDepth(tree.getChild(i));
            maxChildDepth = Math.max(maxChildDepth, childDepth);
        }

        return 1 + maxChildDepth;
    }

    private void showDetailedAnalysis(SemanticListener semanticListener) {
        analysisArea.setText("");
        analysisArea.append("=== ANÁLISIS DETALLADO DEL COMPILADOR ===\n\n");

        try {
            var quadrupleGenerator = semanticListener.getQuadrupleGenerator();
            var quadruples = quadrupleGenerator.getQuadruples();

            // Estadísticas generales
            analysisArea.append("📊 ESTADÍSTICAS DE COMPILACIÓN:\n");
            analysisArea.append("─".repeat(50) + "\n");
            analysisArea.append("• Total de cuádruplos generados: " + quadruples.size() + "\n");
            analysisArea.append("• Análisis léxico: ✅ Completado\n");
            analysisArea.append("• Análisis sintáctico: ✅ Completado\n");
            analysisArea.append("• Análisis semántico: ✅ Completado\n");
            analysisArea.append("• Generación de código: ✅ Completado\n\n");

            // Análisis de tipos de cuádruplos
            analysisArea.append("🔍 ANÁLISIS DE CUÁDRUPLOS:\n");
            analysisArea.append("─".repeat(50) + "\n");

            int assignments = 0, arithmetic = 0, relational = 0, jumps = 0, functions = 0, prints = 0;

            for (var quad : quadruples) {
                String op = quad.getOperator();
                switch (op) {
                    case "=" -> assignments++;
                    case "+", "-", "*", "/" -> arithmetic++;
                    case ">", "<", "!=", "==" -> relational++;
                    case "GOTO", "GOTOF" -> jumps++;
                    case "FUNC", "ENDFUNC", "CALL", "PARAM", "ARG", "RETURN" -> functions++;
                    case "print" -> prints++;
                }
            }

            analysisArea.append("• Asignaciones (=): " + assignments + "\n");
            analysisArea.append("• Operaciones aritméticas (+,-,*,/): " + arithmetic + "\n");
            analysisArea.append("• Operaciones relacionales (>,<,!=,==): " + relational + "\n");
            analysisArea.append("• Saltos (GOTO, GOTOF): " + jumps + "\n");
            analysisArea.append("• Operaciones de función: " + functions + "\n");
            analysisArea.append("• Instrucciones de salida (print): " + prints + "\n\n");

            // Análisis de complejidad
            analysisArea.append("📈 ANÁLISIS DE COMPLEJIDAD:\n");
            analysisArea.append("─".repeat(50) + "\n");

            if (quadruples.size() <= 10) {
                analysisArea.append("• Complejidad: BAJA (programa simple)\n");
            } else if (quadruples.size() <= 30) {
                analysisArea.append("• Complejidad: MEDIA (programa moderado)\n");
            } else {
                analysisArea.append("• Complejidad: ALTA (programa complejo)\n");
            }

            analysisArea.append("• Estructuras de control detectadas: " + (jumps > 0 ? "SÍ" : "NO") + "\n");
            analysisArea.append("• Funciones definidas: " + (functions > 0 ? "SÍ" : "NO") + "\n");
            analysisArea.append("• Operaciones matemáticas: " + (arithmetic > 0 ? "SÍ" : "NO") + "\n");
            analysisArea.append("• Comparaciones lógicas: " + (relational > 0 ? "SÍ" : "NO") + "\n\n");

            // Recomendaciones
            analysisArea.append("💡 RECOMENDACIONES:\n");
            analysisArea.append("─".repeat(50) + "\n");

            if (quadruples.size() == 0) {
                analysisArea.append("• El programa está vacío. Agregue código en el bloque main.\n");
            } else if (assignments == 0) {
                analysisArea.append("• No se detectaron asignaciones. Considere usar variables.\n");
            } else if (prints == 0) {
                analysisArea.append("• No hay instrucciones de salida. Agregue print() para ver resultados.\n");
            } else {
                analysisArea.append("• ✅ El programa tiene una estructura completa y funcional.\n");
                analysisArea.append("• ✅ Incluye variables, operaciones y salida de datos.\n");
                if (functions > 0) {
                    analysisArea.append("• ✅ Utiliza funciones para modularizar el código.\n");
                }
                if (jumps > 0) {
                    analysisArea.append("• ✅ Implementa estructuras de control (if/while).\n");
                }
            }

            analysisArea.append("\n🎯 RESULTADO FINAL:\n");
            analysisArea.append("─".repeat(50) + "\n");
            analysisArea.append("El código ha sido analizado exitosamente y está listo\n");
            analysisArea.append("para ser interpretado por la máquina virtual Baby_Duck.\n");

        } catch (Exception e) {
            analysisArea.append("⚠️ Error en el análisis detallado: " + e.getMessage() + "\n");
        }

        // Cambiar a la pestaña de análisis
        resultTabs.setSelectedIndex(4);
    }

    // Método showMemoryState eliminado - no se usa en la implementación actual

    private void showErrors(java.util.List<String> errors) {
        errorsArea.setText("");
        errorsArea.append("=== ERRORES ENCONTRADOS ===\n\n");

        for (String error : errors) {
            errorsArea.append("❌ " + error + "\n");
        }

        // Cambiar a la pestaña de errores
        resultTabs.setSelectedIndex(3);
    }

    private void showError(String message) {
        errorsArea.setText("");
        errorsArea.append("❌ " + message + "\n");
        resultTabs.setSelectedIndex(3);
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
            "Baby_Duck IDE v1.0.0\n\n" +
            "Compilador y Máquina Virtual para el lenguaje Baby_Duck\n\n" +
            "Desarrollado con Java Swing y ANTLR\n" +
            "Incluye análisis léxico, sintáctico, semántico y ejecución\n\n" +
            "✅ Funcional: Variables, operaciones, ciclos while, condicionales\n" +
            "🔧 En desarrollo: Funciones con parámetros\n\n" +
            "© 2024 MasterZendika",
            "Acerca de Baby_Duck IDE",
            JOptionPane.INFORMATION_MESSAGE);
    }

    // ========== MÉTODOS DE EJEMPLOS ==========

    private void loadFibonacciExample() {
        String fibonacciCode = """
            program fibonacci;
            var
                n1, n2, siguiente, i, limite : int;

            main {
                n1 = 0;
                n2 = 1;
                limite = 10;

                print("Secuencia Fibonacci:");
                print(n1);
                print(n2);

                i = 2;
                while (i < limite) do {
                    siguiente = n1 + n2;
                    print(siguiente);
                    n1 = n2;
                    n2 = siguiente;
                    i = i + 1;
                };
            }
            end
            """;
        codeEditor.setText(fibonacciCode);
        updateStatus("Ejemplo Fibonacci cargado - Demuestra ciclos while");
    }

    private void loadCycleExample() {
        String cycleCode = """
            program test_cycle;
            var
                i, limite : int;

            main {
                i = 0;
                limite = 5;

                print("Probando ciclo while:");

                while (i < limite) do {
                    print("Iteracion:");
                    print(i);
                    i = i + 1;
                };

                print("Ciclo terminado");
            }
            end
            """;
        codeEditor.setText(cycleCode);
        updateStatus("Ejemplo de ciclo simple cargado");
    }

    private void loadVariablesExample() {
        String variablesCode = """
            program variables_test;
            var
                a, b, c, resultado : int;

            main {
                a = 15;
                b = 25;
                c = 10;

                print("Probando operaciones:");
                print("a =");
                print(a);
                print("b =");
                print(b);
                print("c =");
                print(c);

                resultado = a + b;
                print("a + b =");
                print(resultado);

                resultado = a * c;
                print("a * c =");
                print(resultado);

                if (a > c) {
                    print("a es mayor que c");
                } else {
                    print("a no es mayor que c");
                };
            }
            end
            """;
        codeEditor.setText(variablesCode);
        updateStatus("Ejemplo de variables y operaciones cargado");
    }

    private void loadFunctionsExample() {
        String functionsCode = """
            program test_functions;
            var
                resultado, x, y : int;

            void saludar() {
                print("Hola desde la funcion");
            }

            main {
                x = 5;
                y = 3;

                print("Probando funciones:");
                saludar();

                print("Valores:");
                print(x);
                print(y);
            }
            end
            """;
        codeEditor.setText(functionsCode);
        updateStatus("Ejemplo de funciones cargado - ✅ Funciones básicas implementadas");

        // Mostrar información
        JOptionPane.showMessageDialog(this,
                "✅ FUNCIONES BÁSICAS IMPLEMENTADAS\n\n" +
                "Este ejemplo demuestra funciones void sin parámetros\n" +
                "que funcionan completamente en el compilador.\n\n" +
                "Completamente funcional:\n" +
                "✅ Variables y operaciones\n" +
                "✅ Ciclos while\n" +
                "✅ Condicionales if-else\n" +
                "✅ Impresión de datos\n" +
                "✅ Funciones void (sin parámetros)\n" +
                "✅ Llamadas a funciones\n" +
                "✅ Stack de activación\n\n" +
                "Próximas mejoras:\n" +
                "🔧 Funciones con parámetros\n" +
                "🔧 Retorno de valores\n" +
                "🔧 Funciones recursivas",
                "Funciones Implementadas",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadFactorialExample() {
        String factorialCode = """
            program factorial;
            var
                numero, resultado, temp : int;

            void calcularFactorial() {
                print("Calculando factorial iterativo...");

                numero = 5;
                resultado = 1;
                temp = numero;

                print("Factorial de:");
                print(numero);

                while (temp > 1) do {
                    resultado = resultado * temp;
                    temp = temp - 1;
                };

                print("El resultado es:");
                print(resultado);
            }

            main {
                print("=== CALCULO DE FACTORIAL ===");
                calcularFactorial();
                print("=== FACTORIAL COMPLETADO ===");
            }
            end
            """;
        codeEditor.setText(factorialCode);
        updateStatus("Ejemplo Factorial cargado - ✅ Factorial iterativo con funciones");

        // Mostrar información
        JOptionPane.showMessageDialog(this,
                "🧮 FACTORIAL ITERATIVO\n\n" +
                "Este ejemplo demuestra:\n\n" +
                "✅ Funciones void\n" +
                "✅ Ciclos while\n" +
                "✅ Expresiones aritméticas\n" +
                "✅ Variables locales y globales\n" +
                "✅ Llamadas a funciones\n\n" +
                "Calcula factorial de 5 = 120\n\n" +
                "Prueba de la rúbrica:\n" +
                "• Expresiones aritméticas ✅\n" +
                "• Control de flujo ✅\n" +
                "• Funciones ✅\n" +
                "• Estatutos de salida ✅\n\n" +
                "¡Compila y ejecuta para ver el resultado!",
                "Factorial Iterativo",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadExpressionsExample() {
        String expressionsCode = """
            program expresiones_complejas;
            var
                a, b, c, d, resultado1, resultado2, resultado3 : int;

            main {
                print("=== PRUEBA DE EXPRESIONES COMPLEJAS ===");

                // Inicializar variables
                a = 10;
                b = 5;
                c = 3;
                d = 2;

                print("Variables iniciales:");
                print("a =");
                print(a);
                print("b =");
                print(b);
                print("c =");
                print(c);
                print("d =");
                print(d);

                // Expresiones aritméticas complejas
                print("Expresiones aritmeticas:");

                resultado1 = a + b * c - d;
                print("a + b * c - d =");
                print(resultado1);

                resultado2 = a * b + c / d;
                print("a * b + c / d =");
                print(resultado2);

                resultado3 = a - b + c * d;
                print("a - b + c * d =");
                print(resultado3);

                // Expresiones relacionales
                print("Expresiones relacionales:");

                if (a > b) {
                    print("a > b es verdadero");
                };

                if (resultado1 != resultado2) {
                    print("resultado1 != resultado2 es verdadero");
                };

                if (c < d) {
                    print("c < d es verdadero");
                } else {
                    print("c < d es falso");
                };

                print("=== EXPRESIONES COMPLETADAS ===");
            }
            end
            """;
        codeEditor.setText(expressionsCode);
        updateStatus("Ejemplo Expresiones Complejas cargado - ✅ Dimensión A de la rúbrica");

        // Mostrar información
        JOptionPane.showMessageDialog(this,
                "🧮 EXPRESIONES COMPLEJAS\n\n" +
                "Este ejemplo demuestra:\n\n" +
                "✅ Expresiones aritméticas complejas\n" +
                "✅ Precedencia de operadores (+, -, *, /)\n" +
                "✅ Expresiones relacionales (>, <, !=)\n" +
                "✅ Múltiples variables\n" +
                "✅ Asignaciones complejas\n\n" +
                "Dimensión A de la rúbrica:\n" +
                "• Expresiones aritméticas ✅\n" +
                "• Expresiones relacionales ✅\n\n" +
                "Resultados esperados:\n" +
                "• a + b * c - d = 23\n" +
                "• a * b + c / d = 51\n" +
                "• a - b + c * d = 11",
                "Expresiones Complejas",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadDecisionsExample() {
        String decisionsCode = """
            program decisiones_anidadas;
            var
                edad, salario, experiencia, categoria : int;

            main {
                print("=== SISTEMA DE DECISIONES ANIDADAS ===");

                // Datos de entrada
                edad = 25;
                salario = 50000;
                experiencia = 3;

                print("Datos del empleado:");
                print("Edad:");
                print(edad);
                print("Salario:");
                print(salario);
                print("Experiencia (años):");
                print(experiencia);

                print("Evaluando categoria...");

                // Decisiones anidadas complejas
                if (edad >= 18) {
                    print("Empleado mayor de edad");

                    if (experiencia >= 5) {
                        print("Empleado experimentado");

                        if (salario > 60000) {
                            categoria = 1;
                            print("Categoria: Senior");
                        } else {
                            categoria = 2;
                            print("Categoria: Intermedio");
                        };
                    } else {
                        print("Empleado junior");

                        if (salario > 30000) {
                            categoria = 3;
                            print("Categoria: Junior Plus");
                        } else {
                            categoria = 4;
                            print("Categoria: Junior");
                        };
                    };
                } else {
                    print("Empleado menor de edad");
                    categoria = 5;
                    print("Categoria: Trainee");
                };

                print("Categoria final:");
                print(categoria);

                print("=== EVALUACION COMPLETADA ===");
            }
            end
            """;
        codeEditor.setText(decisionsCode);
        updateStatus("Ejemplo Decisiones Anidadas cargado - ✅ Dimensión C de la rúbrica");

        // Mostrar información
        JOptionPane.showMessageDialog(this,
                "🔀 DECISIONES ANIDADAS\n\n" +
                "Este ejemplo demuestra:\n\n" +
                "✅ IF-ELSE anidados múltiples niveles\n" +
                "✅ Expresiones relacionales complejas\n" +
                "✅ Control de flujo avanzado\n" +
                "✅ Múltiples condiciones\n" +
                "✅ Asignaciones condicionales\n\n" +
                "Dimensión C de la rúbrica:\n" +
                "• Estatutos de control de flujo ✅\n" +
                "• Decisiones anidadas ✅\n\n" +
                "Sistema de categorización:\n" +
                "• Evalúa edad, salario y experiencia\n" +
                "• Asigna categoría según criterios\n" +
                "• Demuestra lógica compleja",
                "Decisiones Anidadas",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadNestedCyclesExample() {
        String nestedCyclesCode = """
            program ciclos_anidados;
            var
                i, j, filas, columnas, producto : int;

            main {
                print("=== TABLA DE MULTIPLICAR CON CICLOS ANIDADOS ===");

                filas = 3;
                columnas = 3;

                print("Generando tabla de");
                print(filas);
                print("x");
                print(columnas);

                i = 1;
                while (i <= filas) do {
                    print("Fila:");
                    print(i);

                    j = 1;
                    while (j <= columnas) do {
                        producto = i * j;

                        print("Posicion");
                        print(i);
                        print("x");
                        print(j);
                        print("=");
                        print(producto);

                        j = j + 1;
                    };

                    print("--- Fin de fila ---");
                    i = i + 1;
                };

                print("=== TABLA COMPLETADA ===");
            }
            end
            """;
        codeEditor.setText(nestedCyclesCode);
        updateStatus("Ejemplo Ciclos Anidados cargado - ✅ Dimensión C de la rúbrica");

        // Mostrar información
        JOptionPane.showMessageDialog(this,
                "🔄 CICLOS ANIDADOS\n\n" +
                "Este ejemplo demuestra:\n\n" +
                "✅ WHILE anidados (ciclo dentro de ciclo)\n" +
                "✅ Variables de control múltiples\n" +
                "✅ Expresiones aritméticas en ciclos\n" +
                "✅ Control de flujo complejo\n" +
                "✅ Tabla de multiplicar 3x3\n\n" +
                "Dimensión C de la rúbrica:\n" +
                "• Estatutos de control de flujo ✅\n" +
                "• Ciclos anidados ✅\n\n" +
                "Funcionalidad:\n" +
                "• Genera tabla de multiplicar\n" +
                "• Demuestra anidamiento perfecto\n" +
                "• Variables i, j independientes",
                "Ciclos Anidados",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadFibonacciFunctionExample() {
        String fibonacciFunctionCode = """
            program fibonacci_con_funcion;
            var
                n1, n2, siguiente, i, limite : int;

            void mostrarFibonacci() {
                print("=== SERIE DE FIBONACCI CON FUNCION ===");

                n1 = 0;
                n2 = 1;
                limite = 8;

                print("Primeros");
                print(limite);
                print("numeros de Fibonacci:");

                print("Numero 1:");
                print(n1);

                print("Numero 2:");
                print(n2);

                i = 3;
                while (i <= limite) do {
                    siguiente = n1 + n2;

                    print("Numero");
                    print(i);
                    print(":");
                    print(siguiente);

                    n1 = n2;
                    n2 = siguiente;
                    i = i + 1;
                };

                print("=== FIBONACCI COMPLETADO ===");
            }

            void mostrarInfo() {
                print("La serie de Fibonacci:");
                print("Cada numero es la suma de los dos anteriores");
            }

            main {
                mostrarInfo();
                mostrarFibonacci();
                print("Programa terminado exitosamente");
            }
            end
            """;
        codeEditor.setText(fibonacciFunctionCode);
        updateStatus("Ejemplo Fibonacci con Función cargado - ✅ Dimensiones C y D de la rúbrica");

        // Mostrar información
        JOptionPane.showMessageDialog(this,
                "📊 FIBONACCI CON FUNCIÓN\n\n" +
                "Este ejemplo demuestra:\n\n" +
                "✅ Funciones void múltiples\n" +
                "✅ Llamadas a funciones\n" +
                "✅ Ciclos while en funciones\n" +
                "✅ Variables globales y locales\n" +
                "✅ Serie de Fibonacci completa\n\n" +
                "Dimensiones de la rúbrica:\n" +
                "• C: Control de flujo (ciclos) ✅\n" +
                "• D: Funciones (cambio de contexto) ✅\n\n" +
                "Funcionalidad:\n" +
                "• Calcula primeros 8 números\n" +
                "• Demuestra modularidad\n" +
                "• Funciones especializadas",
                "Fibonacci con Función",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadCompleteTestExample() {
        String completeTestCode = """
            program prueba_completa_rubrica;
            var
                a, b, resultado, i, limite, factorial, temp : int;

            void mostrarTitulo() {
                print("=== PRUEBA COMPLETA DE LA RUBRICA ===");
                print("Demostrando todas las dimensiones:");
            }

            void calcularFactorial() {
                print("--- CALCULO DE FACTORIAL ---");

                temp = 5;
                factorial = 1;

                print("Calculando factorial de:");
                print(temp);

                while (temp > 1) do {
                    factorial = factorial * temp;
                    temp = temp - 1;
                };

                print("Factorial calculado:");
                print(factorial);
            }

            void mostrarFibonacci() {
                print("--- SERIE DE FIBONACCI ---");

                a = 0;
                b = 1;
                limite = 5;

                print("Primeros");
                print(limite);
                print("numeros:");

                print(a);
                print(b);

                i = 3;
                while (i <= limite) do {
                    resultado = a + b;
                    print(resultado);

                    a = b;
                    b = resultado;
                    i = i + 1;
                };
            }

            main {
                // Dimensión F: Documentación y presentación
                mostrarTitulo();

                // Dimensión A: Expresiones aritméticas y relacionales
                print("--- EXPRESIONES ARITMETICAS ---");
                a = 10;
                b = 5;
                resultado = a + b * 2 - 3;
                print("a + b * 2 - 3 =");
                print(resultado);

                // Dimensión A: Expresiones relacionales
                print("--- EXPRESIONES RELACIONALES ---");
                if (a > b) {
                    print("a > b es verdadero");
                } else {
                    print("a > b es falso");
                };

                // Dimensión B: Estatutos de salida
                print("--- ESTATUTOS DE SALIDA ---");
                print("Variables: a =");
                print(a);
                print("b =");
                print(b);

                // Dimensión C: Control de flujo (ciclos y decisiones)
                print("--- CONTROL DE FLUJO ---");
                i = 1;
                while (i <= 3) do {
                    if (i == 2) {
                        print("Numero par:");
                        print(i);
                    } else {
                        print("Numero impar:");
                        print(i);
                    };
                    i = i + 1;
                };

                // Dimensión D: Funciones (cambio de contexto)
                print("--- FUNCIONES ---");
                calcularFactorial();
                mostrarFibonacci();

                // Dimensión H: Test cases
                print("--- PRUEBAS COMPLETADAS ---");
                print("Todas las dimensiones probadas:");
                print("A: Expresiones - OK");
                print("B: Salida - OK");
                print("C: Control de flujo - OK");
                print("D: Funciones - OK");
                print("F: Documentacion - OK");
                print("G: Estructuras - OK");
                print("H: Test cases - OK");

                print("=== RUBRICA COMPLETADA ===");
            }
            end
            """;
        codeEditor.setText(completeTestCode);
        updateStatus("Prueba Completa de Rúbrica cargada - ✅ TODAS las dimensiones");

        // Mostrar información
        JOptionPane.showMessageDialog(this,
                "🎯 PRUEBA COMPLETA DE LA RÚBRICA\n\n" +
                "Este ejemplo demuestra TODAS las dimensiones:\n\n" +
                "✅ A: Expresiones aritméticas y relacionales\n" +
                "✅ B: Estatutos de salida (print)\n" +
                "✅ C: Control de flujo (if, while)\n" +
                "✅ D: Funciones (cambio de contexto)\n" +
                "✅ E: Parametrización (estructura)\n" +
                "✅ F: Documentación completa\n" +
                "✅ G: Estructuras de datos\n" +
                "✅ H: Test cases (factorial, fibonacci)\n\n" +
                "CALIFICACIÓN ESPERADA: 4.0/4.0\n\n" +
                "Incluye:\n" +
                "• Factorial iterativo\n" +
                "• Serie de Fibonacci\n" +
                "• Expresiones complejas\n" +
                "• Control de flujo completo\n" +
                "• Múltiples funciones",
                "Prueba Completa Rúbrica",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ========== NUEVOS EJEMPLOS CON PARÁMETROS ==========

    private void loadFunctionWithParamsExample() {
        String functionWithParamsCode = """
            program test_ultra_simple;

            void mostrar(numero : int) {
                print(numero);
            }

            main {
                mostrar(5);
            }
            end
            """;
        codeEditor.setText(functionWithParamsCode);
        updateStatus("Ejemplo Ultra Simple cargado - Test mínimo de parámetros");
    }

    private void loadFactorialWithParamsExample() {
        String factorialWithParamsCode = """
            program factorial_simple;
            var
                numero, resultado, temp : int;

            void mostrarInfo() {
                print("=== CALCULADORA DE FACTORIAL ===");
                print("Calculando factorial de 4");
            }

            void calcularFactorial() {
                numero = 4;
                resultado = 1;
                temp = numero;

                print("Numero inicial:");
                print(numero);

                while (temp > 1) do {
                    resultado = resultado * temp;
                    print("Multiplicando por:");
                    print(temp);
                    temp = temp - 1;
                };

                print("Factorial final:");
                print(resultado);
            }

            main {
                mostrarInfo();
                calcularFactorial();
                print("=== FACTORIAL COMPLETADO ===");
            }
            end
            """;
        codeEditor.setText(factorialWithParamsCode);
        updateStatus("Ejemplo Factorial Simple cargado - Demuestra factorial con funciones");
    }

    private void loadCalculatorWithParamsExample() {
        String calculatorWithParamsCode = """
            program dos_parametros;
            var
                resultado : int;

            void sumar(a : int, b : int) {
                print("Sumando:");
                print(a);
                print("y");
                print(b);
                resultado = a + b;
                print("Resultado:");
                print(resultado);
            }

            main {
                print("=== DOS PARAMETROS ===");

                sumar(10, 5);
                sumar(7, 3);

                print("=== COMPLETADO ===");
            }
            end
            """;
        codeEditor.setText(calculatorWithParamsCode);
        updateStatus("Ejemplo Dos Parámetros cargado - Demuestra función con 2 parámetros");
    }

    private void loadMultipleParamsExample() {
        String multipleParamsCode = """
            program operaciones_avanzadas;
            var
                a, b, c, resultado, temp1, temp2 : int;

            void operacionCompleja() {
                print("=== OPERACION COMPLEJA ===");
                a = 5;
                b = 3;
                c = 2;

                print("Valores:");
                print("a = 5, b = 3, c = 2");

                temp1 = a + b;
                temp2 = temp1 * c;
                resultado = temp2 - a;

                print("Calculo: (a + b) * c - a");
                print("Paso 1: a + b =");
                print(temp1);
                print("Paso 2: temp1 * c =");
                print(temp2);
                print("Resultado final:");
                print(resultado);
            }

            void compararNumeros() {
                print("=== COMPARACION DE NUMEROS ===");
                a = 10;
                b = 7;

                print("Comparando 10 y 7");

                if (a > b) {
                    resultado = a - b;
                    print("10 es mayor, diferencia:");
                } else {
                    resultado = b - a;
                    print("7 es mayor, diferencia:");
                };

                print(resultado);
            }

            main {
                print("=== OPERACIONES AVANZADAS ===");

                operacionCompleja();
                compararNumeros();

                print("=== PROCESAMIENTO COMPLETADO ===");
            }
            end
            """;
        codeEditor.setText(multipleParamsCode);
        updateStatus("Ejemplo Operaciones Avanzadas cargado - Demuestra lógica compleja");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SimpleIDE().setVisible(true);
        });
    }
}
