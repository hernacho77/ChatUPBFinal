# ¿Cómo crear el instalador de ChatUPB?

Este documento explica paso a paso cómo se construyó la carpeta `instalador` para que el proyecto pueda distribuirse y ejecutarse en cualquier computadora (Windows, Mac o Linux), incluso si no tienen Java instalado. 

Sigue estos pasos si haces cambios en el código y necesitas **actualizar el instalador**:

## Paso 1: Configurar el `pom.xml` para generar un "Fat JAR"
Para que la aplicación funcione en otras computadoras, el ejecutable `.jar` debe contener **todas las dependencias** (Bases de datos SQLite/MariaDB, MigLayout, etc.). Para hacer esto, ya se ha agregado el plugin `maven-assembly-plugin` al archivo `pom.xml` dentro de la etiqueta `<build><plugins>`:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-assembly-plugin</artifactId>
    <version>3.6.0</version>
    <configuration>
        <archive>
            <manifest>
                <mainClass>edu.upb.chatupb_v2.ChatUPB_V2</mainClass>
            </manifest>
        </archive>
        <descriptorRefs>
            <descriptorRef>jar-with-dependencies</descriptorRef>
        </descriptorRefs>
    </configuration>
    <executions>
        <execution>
            <id>make-assembly</id>
            <phase>package</phase>
            <goals>
                <goal>single</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

## Paso 2: Compilar el proyecto
Si has hecho cambios en el código (por ejemplo, en las vistas o los controladores), necesitas recompilar el proyecto creando un nuevo archivo `.jar`. Puedes hacerlo ejecutando el siguiente comando en la raíz del proyecto, desde tu terminal:

```bash
mvn clean package
```

Esto generará una carpeta `target` y dentro encontrarás un archivo con el nombre `ChatUPB_V2-1.0-SNAPSHOT-jar-with-dependencies.jar`. 

## Paso 3: Actualizar el archivo `chatupb.jar`
1. Ve a la carpeta `target/`.
2. Copia el archivo llamado `ChatUPB_V2-1.0-SNAPSHOT-jar-with-dependencies.jar`.
3. Pégalo dentro de la carpeta `instalador/`.
4. **Renómbralo** a `chatupb.jar` reemplazando al anterior. (Los scripts están configurados para buscar exactamente ese nombre).

## Paso 4: Scripts de auto-instalación de Java
La carpeta `instalador` contiene archivos que facilitan la ejecución al usuario final y, si este no tiene Java, lo descargan automáticamente en una carpeta temporal local sin dañar su equipo. Estos archivos **ya están configurados** y solo debes vigilar no borrarlos:

* **`start_windows.bat`**: Script de procesamiento por lotes para usuarios en Windows. Detecta Java, y si no está, descarga OpenJDK 21 portable, se auto-configura y abre el `.jar`.
* **`start_mac.command`**: Script equivalente en bash para Mac y Linux. Identifica si el procesador es Intel o Apple Silicon y hace la misma descarga portátil de Java.
* **`INSTRUCCIONES.txt`**: Archivo de texto que se entrega al usuario y que le pide hacer doble clic a los archivos `.bat` o `.command`.

## Paso 5: Distribuir tu Aplicación
¡Eso es todo! Para entregarle tu aplicación a un nuevo usuario (o a un profesor para calificación), simplemente toma o comprime como un archivo `.zip` **toda la carpeta `instalador`** y compártesela. No es necesario que le pases todo tu código fuente ni tu configuración del IDE.
