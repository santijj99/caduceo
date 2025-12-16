@echo off
echo ========================================
echo Creando .EXE simple de Caduceo
echo ========================================
echo.

REM Compilar el proyecto
echo Compilando el proyecto...
call mvn clean package
if %errorlevel% neq 0 (
    echo ERROR: La compilacion fallo
    pause
    exit /b 1
)

echo.
echo Creando instalador .EXE...
echo.

REM Crear directorio para el instalador
if not exist target\installer mkdir target\installer

REM Método simple: crear .exe con jpackage usando el JAR directamente
jpackage ^
    --name Caduceo ^
    --app-version 1.0 ^
    --description "Sistema de Gestion de Clientes" ^
    --type exe ^
    --module-path "C:\javafx-sdk-21.0.9\lib" ^
    --add-modules javafx.controls,javafx.fxml,java.sql ^
    --input target ^
    --main-jar Caduceo-1.0-SNAPSHOT.jar ^
    --main-class com.mycompany.caduceo.App ^
    --dest target\installer ^
    --win-menu ^
    --win-shortcut ^
    --win-dir-chooser

if %errorlevel% neq 0 (
    echo.
    echo ERROR: jpackage fallo.
    echo.
    echo Verifica:
    echo - Java 14 o superior instalado
    echo - JAVA_HOME configurado correctamente
    echo - Ruta de JavaFX correcta: C:\javafx-sdk-21.0.9\lib
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo ¡Instalador creado exitosamente!
echo ========================================
echo.
echo Ubicacion: target\installer\Caduceo-1.0.exe
echo.
echo Este .exe puede instalarse en cualquier PC Windows.
echo.
pause

