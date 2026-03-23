# Implementación del Patrón Comando

## ¿Qué es el Patrón Comando?
El Patrón de Diseño Comando (Command Pattern) es un patrón de comportamiento que se utiliza para encapsular una petición como un objeto. Esto permite parametrizar a los clientes con distintas peticiones, encolar o registrar peticiones, y soportar operaciones que pueden deshacerse.

En el contexto de un chat de red, cada mensaje que enviamos por un socket (Texto, Zumbido, Archivo...) es un comando o instrucción que queremos ejecutar en el servidor remoto o en el despachador.

## ¿Dónde se aplicó?

El patrón Comando en este proyecto se implementó directamente en la estructura abstracta de mensajes y en el despachador (`Mediador`).

### 1. En la clase Abstracta (El Comando)

Se modificó la clase abstracta `Message.java` (la clase padre de todas las tramas como `007`, `010`, `021`) para añadir el método `execute(SocketClient client)`. Esto convierte a cada objeto `Message` y a todos sus hijos en un **Comando**.

```java
// Archivo: src/.../model/message/Message.java
public abstract class Message {
    
    // ... codigo anterior ...

    public abstract String generarTrama();

    // AQUÍ SE IMPLEMENTA EL COMANDO
    public void execute(SocketClient client) throws java.io.IOException {
        client.send(generarTrama());
    }
}
```

Al hacer esto, cada nueva trama que el chat maneje hereda esta capacidad de ejecutarse a sí misma a través de una conexión de socket, de forma completamente agnóstica a lo que representa el mensaje. Todos los comandos saben cómo autotransmitirse.

### 2. En el Invocador (Mediador)

Para aprovechar este nuevo comando, refactorizamos el despachador (`Mediador.java`). Se añadió un nuevo método `sendMessage` que recibe directamente el objeto `Message` (nuestro comando) en lugar de una trama cruda (un String suelto).

```java
// Archivo: src/.../controlador/Mediador.java
public void sendMessage(String userId, Message message) {
    SocketClient client = this.clientes.get(userId);
    if (client == null) {
        throw new RuntimeException("Esa persona no esta conectada");
    }
    
    // AQUÍ SE INVOCA EL COMANDO:
    try {
        message.execute(client);
    } catch (Exception e) {
        throw new RuntimeException("Error o Desconexión");
    }
}
```

Ahora el `Mediador` no necesita preguntarse "cómo enviar la trama" o "cuál es el texto serializado" de ese mensaje. Simplemente invoca `execute` delegándole la responsabilidad al propio objeto mensaje de interactuar con el cliente.

### 3. En la asignación (MainController)

Finalmente, los controladores principales delegan la llamada delegándole la responsabilidad del objeto entero.

```java
// Archivo: src/.../controlador/MainController.java

// ANTES: 
// Teniamos que compilar el objeto forzosamente antes de enviarlo
Mediador.getInstance().sendMessage(contactoActualId, mensajeChat.generarTrama());

// DESPUÉS (Usando el Comando):
// Ahora simplemente se envía el objeto Mensaje completo, él sabe qué hacer
Mediador.getInstance().sendMessage(contactoActualId, mensajeChat);
```

### Ventajas Observadas
* **Cumplimos SOLID (Open/Closed):** Añadir nuevas peticiones (como la trama `010` de Zumbido y `021` de Imagen) fue tan simple como crear la clase, las tramas viejas no se vieron afectadas y el enviarlas fue completamente transparente.
* **Desacople:** El controlador y el SocketClient se desacoplan porque es el `Message` quien conoce su trama a inyectar en la ejecución.
