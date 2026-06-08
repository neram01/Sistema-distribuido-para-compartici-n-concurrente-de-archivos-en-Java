# Sistema de Compartición de Ficheros con Concurrencia

Sistema cliente-servidor de compartición de ficheros desarrollado en Java. Permite a múltiples clientes conectarse simultáneamente a un servidor central, registrar sus ficheros disponibles y descargar ficheros de otros usuarios. El acceso concurrente a los recursos compartidos del servidor se gestiona mediante el patrón Lectores-Escritores, implementado de tres formas distintas e intercambiables.

---

## Arquitectura

El sistema sigue un modelo cliente-servidor multihilo. El servidor escucha conexiones en un puerto configurable y lanza un hilo `OyenteCliente` dedicado por cada cliente que se conecta. La comunicación se realiza mediante sockets TCP y un protocolo de mensajes tipados y serializados.

La transferencia de ficheros es directa entre clientes: cuando un cliente solicita un fichero, el servidor localiza al propietario y le ordena que lo envíe directamente al solicitante, sin pasar el contenido del fichero por el servidor.

---

## Concurrencia

### Patrón Lectores-Escritores

El `GestorServidor` mantiene tres tablas compartidas entre todos los hilos activos: la tabla de usuarios, la de ficheros y la de conexiones. Para proteger el acceso concurrente a estas estructuras se usa el patrón Lectores-Escritores, que permite que múltiples hilos lean simultáneamente pero garantiza acceso exclusivo cuando un hilo escribe.

Toda la lógica de sincronización está encapsulada en la interfaz `ControllerLectoresEscritores`

La clase `TablaConcurrente` envuelve un `HashMap` y delega el control de acceso en el controller que se le inyecte, lo que permite cambiar la implementación sin modificar el resto del código.

Se han desarrollado tres implementaciones distintas, cada una usada en una tabla diferente del servidor:

**ControllerLESynchronized** — implementación clásica con bloques `synchronized` y `wait()`/`notifyAll()`. Los lectores incrementan un contador compartido; el último en terminar de leer despierta a los escritores en espera.

**ControllerLESemaforo** — implementación con `java.util.concurrent.Semaphore`. Usa semáforos separados para bloquear lectores y escritores en espera, con paso de testigo al liberar: cuando un escritor termina, da preferencia a los lectores pendientes antes que a otros escritores, evitando así la inanición de lectores.

**ControllerLELock** — combina un `LockTicket` con `synchronized`. El `LockTicket` es un lock por turnos que asigna un número de ticket a cada hilo que intenta entrar y los atiende en orden FIFO estricto, evitando que hilos se adelanten entre sí de forma no determinista.

### Patrón Productor-Consumidor

Tanto el servidor como cada cliente usan un `BufferMensajes` para desacoplar la recepción de mensajes de su procesamiento. El hilo oyente actúa como productor (inserta mensajes en el buffer) y un hilo procesador dedicado actúa como consumidor (los extrae y ejecuta). El buffer está implementado con tres semáforos justos: uno para los huecos disponibles, uno para los elementos insertados y un mutex de exclusión mutua.

### Contadores concurrentes

La asignación de IDs únicos a usuarios y ficheros se gestiona mediante `EnteroConcurrente`, que protege las operaciones de lectura e incremento con su propio lock de lectura/escritura, eliminando condiciones de carrera en la generación de identificadores.

---

## Protocolo de mensajes

La comunicación entre cliente y servidor usa objetos Java serializados enviados por el socket. El cliente escribe comandos de texto que `MensajeFactory` convierte en el objeto de mensaje correspondiente.

---

## Ejecución

**Requisitos:** Java 11 o superior.

Compilar el proyecto con el IDE o con `javac` incluyendo todos los paquetes en el classpath.

Iniciar el servidor:
```
java servidor.Servidor
```

Iniciar uno o varios clientes (en terminales separadas):
```
java cliente.Cliente
```

Al arrancar, el cliente solicita por consola la IP del servidor (por defecto `localhost`), el nombre de usuario, la carpeta local de ficheros a compartir y el puerto (por defecto `99`).

**Comandos disponibles en el cliente:**

| Comando | Descripción |
|---|---|
| `help` / `h` | Muestra los comandos disponibles |
| `pedirListaFicheros` / `plf` | Lista todos los ficheros disponibles en el sistema |
| `pedirFichero <id>` / `pf <id>` | Descarga el fichero con el ID indicado |
| `exit` / `e` | Desconecta el cliente del servidor |