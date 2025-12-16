# Cómo crear el ejecutable de Caduceo

## 🚀 Método Rápido (Recomendado)

**Ejecuta el archivo batch:**
```bash
COMANDOS_EJECUTABLE.bat
```

Este script automatiza todo el proceso.

---

## Opción 1: JAR Ejecutable (Recomendado para desarrollo)

Este método crea un JAR "fat" que incluye todas las dependencias.

### Pasos:

1. **Compilar y crear el JAR ejecutable:**
   ```bash
   mvn clean package
   ```

2. **El JAR se generará en:**
   ```
   target/Caduceo-1.0-SNAPSHOT.jar
   ```

3. **Ejecutar el JAR:**
   ```bash
   java --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml -jar target/Caduceo-1.0-SNAPSHOT.jar
   ```

---

## Opción 2: Usar jlink (Recomendado para distribución) ⭐

Este método crea una imagen personalizada de Java con solo los módulos necesarios. **Este es el mejor método para crear un ejecutable independiente.**

### Requisitos:
- Java 11 o superior con jlink incluido
- JavaFX SDK 21.0.9 (ya lo tienes en `C:\javafx-sdk-21.0.9\lib`)

### Pasos:

1. **Compilar el proyecto:**
   ```bash
   mvn clean package
   ```

2. **Crear la imagen con jlink:**
   ```bash
   jlink --module-path "C:\javafx-sdk-21.0.9\lib;%JAVA_HOME%\jmods" --add-modules com.mycompany.caduceo,javafx.controls,javafx.fxml,java.sql --output target/caduceo-runtime --launcher caduceo=com.mycompany.caduceo/com.mycompany.caduceo.App
   ```

3. **Ejecutar:**
   ```bash
   target\caduceo-runtime\bin\caduceo.bat
   ```
   
   O en PowerShell:
   ```powershell
   .\target\caduceo-runtime\bin\caduceo.bat
   ```

## Opción 3: Crear instalador .EXE (Para usar en otras computadoras) ⭐⭐⭐

Este método crea un instalador .exe que puede instalarse en cualquier computadora Windows **sin necesidad de tener Java instalado**.

### 🚀 Método Rápido:

**Ejecuta el script automatizado:**
```bash
CREAR_EXE_SIMPLE.bat
```

O para una versión más completa:
```bash
CREAR_EXE.bat
```

### Requisitos:
- Java 14 o superior (jpackage está disponible desde Java 14)
- JavaFX SDK 21.0.9 (ya lo tienes en `C:\javafx-sdk-21.0.9\lib`)
- JAVA_HOME configurado correctamente

### Pasos Manuales:

1. **Compilar el proyecto:**
   ```bash
   mvn clean package
   ```

2. **Crear el instalador .EXE:**
   ```bash
   jpackage --name Caduceo --app-version 1.0 --description "Sistema de Gestion de Clientes" --type exe --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml,java.sql --input target --main-jar Caduceo-1.0-SNAPSHOT.jar --main-class com.mycompany.caduceo.App --dest target/installer --win-menu --win-shortcut --win-dir-chooser
   ```

3. **El instalador se generará en:**
   ```
   target/installer/Caduceo-1.0.exe
   ```

### Ventajas del .EXE:
- ✅ No requiere Java instalado en la computadora destino
- ✅ Incluye todo lo necesario (Java runtime + aplicación)
- ✅ Crea acceso directo en el menú de inicio
- ✅ Instalador profesional con selector de directorio
- ✅ Puede distribuirse fácilmente

### Nota sobre WiX Toolset:
- WiX Toolset es opcional pero recomendado para crear instaladores MSI más profesionales
- Sin WiX, jpackage crea un instalador .exe básico que funciona perfectamente

## 📝 Notas importantes:

- **JavaFX SDK:** Ya tienes JavaFX 21.0.9 en `C:\javafx-sdk-21.0.9\lib`
- **Módulos:** Este proyecto usa el sistema de módulos de Java, por lo que necesitas especificar los módulos al ejecutar
- **Base de datos:** Asegúrate de que MySQL esté corriendo y las credenciales en `DatabaseConnection.java` sean correctas
- **Java:** Necesitas Java 11 o superior instalado

## 🎯 Comandos Resumidos:

### Para crear solo el JAR:
```bash
mvn clean package
```

### Para crear ejecutable con jlink:
```bash
mvn clean package
jlink --module-path "C:\javafx-sdk-21.0.9\lib;%JAVA_HOME%\jmods" --add-modules com.mycompany.caduceo,javafx.controls,javafx.fxml,java.sql --output target/caduceo-runtime --launcher caduceo=com.mycompany.caduceo/com.mycompany.caduceo.App
```

### Para ejecutar el JAR directamente:
```bash
java --module-path "C:\javafx-sdk-21.0.9\lib" --add-modules javafx.controls,javafx.fxml -jar target/Caduceo-1.0-SNAPSHOT.jar
```

