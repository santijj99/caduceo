@echo off
echo ========================================
echo Creando instalador .EXE de Caduceo
echo ========================================
echo.

REM Verificar que Java esté instalado
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java no encontrado. Por favor instala Java 14 o superior.
    pause
    exit /b 1
)

REM Verificar versión de Java
echo Verificando version de Java...
for /f "tokens=3" %%g in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set JAVA_VERSION=%%g
    echo Java encontrado: %%g
)
echo.

REM Paso 1: Compilar el proyecto
echo [1/4] Compilando el proyecto...
call mvn clean package
if %errorlevel% neq 0 (
    echo ERROR: La compilacion fallo
    pause
    exit /b 1
)

echo.
echo [2/4] JAR creado exitosamente
echo.

REM Paso 2: Crear la imagen con jlink primero (necesario para jpackage)
echo [3/4] Creando imagen de runtime...
if exist target\caduceo-runtime (
    echo Limpiando imagen anterior...
    rmdir /s /q target\caduceo-runtime
)

jlink --module-path "C:\javafx-sdk-21.0.9\lib;%JAVA_HOME%\jmods" --add-modules com.mycompany.caduceo,javafx.controls,javafx.fxml,java.sql --output target\caduceo-runtime --launcher caduceo=com.mycompany.caduceo/com.mycompany.caduceo.App

if %errorlevel% neq 0 (
    echo ERROR: jlink fallo. Verifica que JAVA_HOME este configurado correctamente.
    pause
    exit /b 1
)

echo.
echo [4/4] Creando instalador .EXE con jpackage...
echo.

REM Crear directorio para el instalador si no existe
if not exist target\installer mkdir target\installer

REM Crear el instalador .exe
jpackage ^
    --name Caduceo ^
    --app-version 1.0 ^
    --description "Sistema de Gestion de Clientes - Caduceo" ^
    --type exe ^
    --runtime-image target\caduceo-runtime ^
    --dest target\installer ^
    --win-menu ^
    --win-shortcut ^
    --win-dir-chooser

if %errorlevel% neq 0 (
    echo.
    echo ERROR: jpackage fallo. 
    echo.
    echo Posibles causas:
    echo 1. Java version menor a 14 (jpackage requiere Java 14+)
    echo 2. JAVA_HOME no configurado correctamente
    echo 3. Falta WiX Toolset (opcional, pero recomendado para MSI)
    echo.
    echo Intentando metodo alternativo sin runtime-image...
    echo.
    
    REM Método alternativo sin runtime-image
    jpackage ^
        --name Caduceo ^
        --app-version 1.0 ^
        --description "Sistema de Gestion de Clientes - Caduceo" ^
        --type exe ^
        --module-path "C:\javafx-sdk-21.0.9\lib" ^
        --add-modules javafx.controls,javafx.fxml ^
        --input target ^
        --main-jar Caduceo-1.0-SNAPSHOT.jar ^
        --main-class com.mycompany.caduceo.App ^
        --dest target\installer ^
        --win-menu ^
        --win-shortcut
    
    if %errorlevel% neq 0 (
        echo ERROR: Ambos metodos fallaron.
        pause
        exit /b 1
    )
)

echo.
echo ========================================
echo ¡Instalador .EXE creado exitosamente!
echo ========================================
echo.
echo El instalador se encuentra en: target\installer\Caduceo-1.0.exe
echo.
echo Este archivo .exe puede ser instalado en cualquier computadora Windows
echo sin necesidad de tener Java instalado.
echo.
pause

