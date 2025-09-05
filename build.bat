@echo off
echo ========================================
echo    Baby Duck Compiler - Build Script
echo ========================================

echo.
echo 🔧 Limpiando proyecto...
call mvn clean

echo.
echo 📦 Generando código ANTLR...
call mvn antlr4:antlr4

echo.
echo 🔨 Compilando proyecto...
call mvn compile

echo.
echo 🧪 Ejecutando pruebas...
call mvn test

echo.
echo 📦 Empaquetando JAR...
call mvn package

echo.
echo ✅ Build completado!
echo.
echo 📁 El JAR ejecutable está en: target\baby-duck-compiler-1.0.0.jar
echo.
echo 🚀 Para ejecutar el compilador:
echo    java -jar target\baby-duck-compiler-1.0.0.jar archivo.bd
echo.
echo 🧪 Para ejecutar casos de prueba:
echo    java -jar target\baby-duck-compiler-1.0.0.jar test-cases\valid_basic.bd
echo    java -jar target\baby-duck-compiler-1.0.0.jar test-cases\valid_complete.bd
echo    java -jar target\baby-duck-compiler-1.0.0.jar test-cases\invalid_missing_semicolon.bd
echo.
pause
