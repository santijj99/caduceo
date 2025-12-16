@echo off
echo ========================================
echo Creando ejecutable de Caduceo
echo ========================================
echo.

REM Paso 1: Compilar el proyecto
echo [1/3] Compilando el proyecto...
call mvn clean package
if %errorlevel% neq 0 (
    echo ERROR: La compilacion fallo
    pause
    exit /b 1
)

echo.
echo [2/3] JAR creado exitosamente en: target\Caduceo-1.0-SNAPSHOT.jar
echo.

REM Paso 2: Crear la imagen con jlink
echo [3/3] Creando imagen ejecutable con jlink...
jlink --module-path "C:\javafx-sdk-21.0.9\lib;%JAVA_HOME%\jmods" --add-modules com.mycompany.caduceo,javafx.controls,javafx.fxml,java.sql --output target\caduceo-runtime --launcher caduceo=com.mycompany.caduceo/com.mycompany.caduceo.App

if %errorlevel% neq 0 (
    echo ERROR: jlink fallo. Asegurate de tener Java 11 o superior instalado.
    pause
    exit /b 1
)

echo.
echo ========================================
echo ¡Ejecutable creado exitosamente!
echo ========================================
echo.
echo El ejecutable se encuentra en: target\caduceo-runtime\bin\caduceo.bat
echo.
echo Para ejecutarlo, usa:
echo   target\caduceo-runtime\bin\caduceo.bat
echo.
pause

