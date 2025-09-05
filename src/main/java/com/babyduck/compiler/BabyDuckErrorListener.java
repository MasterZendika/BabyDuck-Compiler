package com.babyduck.compiler;

import org.antlr.v4.runtime.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Manejador personalizado de errores para el compilador Baby_Duck
 *
 * Esta clase captura y formatea los errores léxicos y sintácticos
 * encontrados durante el proceso de compilación.
 *
 * @author MasterZendika
 * @version 1.0.0
 */
public class BabyDuckErrorListener extends BaseErrorListener {

    private final String phase;
    private final List<String> errors;

    /**
     * Constructor del manejador de errores
     *
     * @param phase Fase del compilador ("LEXER" o "PARSER")
     */
    public BabyDuckErrorListener(String phase) {
        this.phase = phase;
        this.errors = new ArrayList<>();
    }

    /**
     * Método llamado cuando se detecta un error de sintaxis
     *
     * @param recognizer El reconocedor que detectó el error
     * @param offendingSymbol El símbolo que causó el error
     * @param line Número de línea donde ocurrió el error
     * @param charPositionInLine Posición del carácter en la línea
     * @param msg Mensaje de error
     * @param e Excepción asociada (puede ser null)
     */
    @Override
    public void syntaxError(Recognizer<?, ?> recognizer,
                           Object offendingSymbol,
                           int line,
                           int charPositionInLine,
                           String msg,
                           RecognitionException e) {

        String errorMsg = formatError(line, charPositionInLine, msg, offendingSymbol);
        errors.add(errorMsg);
    }

    /**
     * Formatea un mensaje de error de manera legible
     *
     * @param line Número de línea
     * @param charPos Posición del carácter
     * @param msg Mensaje original
     * @param offendingSymbol Símbolo problemático
     * @return Mensaje de error formateado
     */
    private String formatError(int line, int charPos, String msg, Object offendingSymbol) {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("  [%s] Línea %d:%d - ", phase, line, charPos));

        // Personalizar mensajes según el tipo de error
        if (msg.contains("mismatched input")) {
            sb.append("Token inesperado");
            if (offendingSymbol instanceof Token) {
                Token token = (Token) offendingSymbol;
                sb.append(String.format(" '%s'", token.getText()));
            }
        } else if (msg.contains("missing")) {
            sb.append("Token faltante");
        } else if (msg.contains("extraneous input")) {
            sb.append("Token extra");
            if (offendingSymbol instanceof Token) {
                Token token = (Token) offendingSymbol;
                sb.append(String.format(" '%s'", token.getText()));
            }
        } else if (msg.contains("no viable alternative")) {
            sb.append("Estructura sintáctica inválida");
        } else {
            sb.append(msg);
        }

        // Agregar sugerencias específicas para errores comunes
        if (offendingSymbol instanceof Token) {
            Token token = (Token) offendingSymbol;
            String suggestion = getSuggestion(token.getText(), msg);
            if (suggestion != null) {
                sb.append(" - ").append(suggestion);
            }
        }

        return sb.toString();
    }

    /**
     * Proporciona sugerencias para errores comunes
     *
     * @param tokenText Texto del token problemático
     * @param errorMsg Mensaje de error original
     * @return Sugerencia o null si no hay sugerencia específica
     */
    private String getSuggestion(String tokenText, String errorMsg) {
        // Sugerencias para palabras reservadas mal escritas
        if (tokenText.toLowerCase().equals("programa")) {
            return "¿Quisiste escribir 'program'?";
        }
        if (tokenText.toLowerCase().equals("principal")) {
            return "¿Quisiste escribir 'main'?";
        }
        if (tokenText.toLowerCase().equals("fin")) {
            return "¿Quisiste escribir 'end'?";
        }
        if (tokenText.toLowerCase().equals("entero")) {
            return "¿Quisiste escribir 'int'?";
        }
        if (tokenText.toLowerCase().equals("flotante")) {
            return "¿Quisiste escribir 'float'?";
        }
        if (tokenText.toLowerCase().equals("imprimir")) {
            return "¿Quisiste escribir 'print'?";
        }
        if (tokenText.toLowerCase().equals("mientras")) {
            return "¿Quisiste escribir 'while'?";
        }
        if (tokenText.toLowerCase().equals("hacer")) {
            return "¿Quisiste escribir 'do'?";
        }
        if (tokenText.toLowerCase().equals("si")) {
            return "¿Quisiste escribir 'if'?";
        }
        if (tokenText.toLowerCase().equals("sino")) {
            return "¿Quisiste escribir 'else'?";
        }

        // Sugerencias para símbolos comunes
        if (errorMsg.contains("missing ';'")) {
            return "Falta punto y coma al final de la sentencia";
        }
        if (errorMsg.contains("missing '{'")) {
            return "Falta llave de apertura";
        }
        if (errorMsg.contains("missing '}'")) {
            return "Falta llave de cierre";
        }
        if (errorMsg.contains("missing '('")) {
            return "Falta paréntesis de apertura";
        }
        if (errorMsg.contains("missing ')'")) {
            return "Falta paréntesis de cierre";
        }

        return null;
    }

    /**
     * Verifica si se han detectado errores
     *
     * @return true si hay errores, false en caso contrario
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /**
     * Imprime todos los errores detectados
     */
    public void printErrors() {
        for (String error : errors) {
            System.out.println(error);
        }
    }

    /**
     * Obtiene la lista de errores
     *
     * @return Lista de mensajes de error
     */
    public List<String> getErrors() {
        return new ArrayList<>(errors);
    }

    /**
     * Limpia la lista de errores
     */
    public void clearErrors() {
        errors.clear();
    }
}
