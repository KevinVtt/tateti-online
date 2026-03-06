# 🎮 Tateti Online

Tateti multijugador en tiempo real construido con **Spring Boot 4** y **WebSocket (STOMP)**. Dos jugadores se conectan desde el navegador, crean o se unen a una sala, y juegan en tiempo real sin ningún refresh de página.

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-6DB33F?style=flat-square&logo=springboot)
![WebSocket](https://img.shields.io/badge/WebSocket-STOMP-blue?style=flat-square)
![Lombok](https://img.shields.io/badge/Lombok-1.18.36-red?style=flat-square)

---

## ✨ Funcionalidades

- Partidas en tiempo real entre dos jugadores vía WebSocket
- Sistema de salas con código único de 6 caracteres (ej: `A3FX92`)
- Asignación automática de símbolo: primero en entrar es **X**, segundo es **O**
- Validación de turno, celda ocupada, ganador y empate en el servidor
- Frontend incluido servido como estático desde el mismo servidor
- UI estilo arcade con efectos neón, scanlines y animaciones

---

## 🛠️ Stack tecnológico

| Capa | Tecnología |
|---|---|
| Backend | Spring Boot 4.0.3 |
| Comunicación | WebSocket + STOMP + SockJS |
| Lenguaje | Java 17 |
| Boilerplate | Lombok |
| Frontend | HTML + CSS + JS vanilla (STOMP.js) |
| Build | Maven |

---

## 📁 Estructura del proyecto

```
tateti-game/
├── pom.xml
└── src/main/
    ├── java/com/tateti/
    │   ├── TatetiApplication.java          # Entry point
    │   ├── config/
    │   │   └── WebSocketConfig.java        # Configuración STOMP
    │   ├── model/
    │   │   ├── Tablero.java                # Lógica del tablero 3x3
    │   │   └── Partida.java                # Estado de la partida
    │   ├── dto/
    │   │   ├── MovimientoDTO.java          # Mensaje: hacer un movimiento
    │   │   ├── SalaDTO.java                # Mensaje: crear / unirse
    │   │   └── EstadoJuegoDTO.java         # Respuesta del servidor
    │   ├── service/
    │   │   └── SalaService.java            # Gestión de salas en memoria
    │   └── controller/
    │       └── TatetiController.java       # Controlador WebSocket
    └── resources/
        ├── application.properties
        └── static/
            └── index.html                  # Frontend completo
```

---

## 🔌 Arquitectura WebSocket

### Configuración (`WebSocketConfig.java`)

```
Endpoint de conexión : /tateti        (con SockJS como fallback)
Prefijo cliente→servidor : /app
Broker servidor→cliente  : /topic
```

El cliente se conecta a `/tateti` usando SockJS+STOMP. Una vez conectado puede enviar mensajes a `/app/...` y suscribirse a `/topic/...` para recibir actualizaciones en tiempo real.

### Canales de mensajes

```
CLIENTE → SERVIDOR
/app/crear    →  Crear una sala nueva
/app/unirse   →  Unirse a una sala existente
/app/mover    →  Hacer un movimiento en el tablero

SERVIDOR → CLIENTE
/topic/init/{jugadorId}   →  Código de sala recién creada (solo al creador)
/topic/sala/{codigoSala}  →  Estado actualizado del juego (broadcast a ambos)
```

---

## 🧩 Explicación de cada clase

### `Tablero.java` — La grilla 3×3

Representa el estado físico del tablero. No tiene Scanner ni bucles de input; toda interacción es a través de métodos.

```java
tablero.marcar(fila, col, 'X')       // Intenta marcar. Retorna false si está ocupada
tablero.verificarGanador('X')        // Chequea filas, columnas y diagonales
tablero.estaLleno()                  // True cuando no quedan celdas vacías
tablero.getCeldas()                  // Retorna copia del char[][] para serializar
```

El estado interno usa `char[][]` donde `-` representa una celda vacía.

---

### `Partida.java` — El estado de una partida

Orquesta jugadores, turnos y resultado. Es la clase central del dominio.

```java
// Estado posible
"ESPERANDO"  →  Sala creada, falta el segundo jugador
"EN_CURSO"   →  Dos jugadores conectados, jugando
"TERMINADA"  →  Hay ganador o empate
```

El método `hacerMovimiento()` centraliza todas las validaciones:

```
1. ¿La partida ya terminó?       → error
2. ¿La partida está en curso?    → error si no
3. ¿Es el turno de este jugador? → error si no
4. ¿La celda está libre?         → error si no
5. Marca la celda
6. ¿Hay ganador? → TERMINADA
7. ¿Empate?      → TERMINADA
8. Cambia turno  → sigue jugando
```

Retorna un `ResultadoMovimiento` (Java record) con `exitoso`, `mensaje` y referencia a la `Partida`.

El primer jugador en entrar a la sala siempre es **X** (`jugadores.get(0)`), el segundo es **O** (`jugadores.get(1)`).

---

### `SalaService.java` — Gestión de salas

Almacena todas las partidas activas en memoria usando `ConcurrentHashMap` (thread-safe para múltiples conexiones simultáneas).

```java
private final Map<String, Partida> salas = new ConcurrentHashMap<>();
```

El código de sala se genera como los primeros 6 caracteres de un UUID en mayúsculas: `UUID.randomUUID().toString().replace("-","").substring(0, 6).toUpperCase()`.

> ⚠️ Las salas viven en memoria RAM. Si el servidor se reinicia, todas las partidas se pierden. Para persistencia habría que agregar una base de datos.

---

### `TatetiController.java` — Controlador WebSocket

Recibe mensajes STOMP del frontend y hace broadcast del estado actualizado.

```java
@MessageMapping("/crear")   → crearSala(SalaDTO)
@MessageMapping("/unirse")  → unirseASala(SalaDTO)
@MessageMapping("/mover")   → hacerMovimiento(MovimientoDTO)
```

Al crear una sala, el servidor no puede hacer broadcast a `/topic/sala/CODIGO` porque el cliente aún no conoce el código. La solución es un canal personal temporal:

```
/topic/init/{jugadorId}
```

El cliente se suscribe a este canal antes de enviar `/app/crear`. Al recibir la respuesta con el código, inmediatamente se suscribe al canal de sala definitivo.

---

### DTOs

Objetos de transferencia de datos entre cliente y servidor (serializados como JSON por Jackson automáticamente).

**`MovimientoDTO`** — lo que envía el cliente al hacer click en una celda:
```json
{ "codigoSala": "A3FX92", "fila": 1, "col": 2, "jugadorId": "ana" }
```

**`SalaDTO`** — para crear o unirse:
```json
{ "jugadorId": "ana" }
{ "codigoSala": "A3FX92", "jugadorId": "juan" }
```

**`EstadoJuegoDTO`** — lo que el servidor devuelve después de cada acción:
```json
{
  "codigoSala": "A3FX92",
  "tablero": [["-","X","-"],["-","-","-"],["-","-","O"]],
  "estado": "EN_CURSO",
  "turnoJugadorId": "juan",
  "turnoSimbolo": "O",
  "ganador": null,
  "mensaje": "Movimiento realizado",
  "exitoso": true,
  "jugadorX": "ana",
  "jugadorO": "juan"
}
```

---

### `index.html` — Frontend

Single-file frontend servido estáticamente desde `src/main/resources/static/`. Usa SockJS y STOMP.js desde CDN, sin build tools ni frameworks.

El flujo de conexión en JS:

```javascript
// 1. Conectar
const socket = new SockJS('http://localhost:8080/tateti');
stompClient = Stomp.over(socket);
stompClient.connect({}, onConnected);

// 2. Antes de crear sala, suscribirse al canal personal
stompClient.subscribe('/topic/init/' + jugadorId, handler);

// 3. Crear sala
stompClient.send('/app/crear', {}, JSON.stringify({ jugadorId }));

// 4. Al recibir el código, suscribirse al canal de sala
stompClient.subscribe('/topic/sala/' + codigoSala, handler);

// 5. Hacer movimiento
stompClient.send('/app/mover', {}, JSON.stringify({
  codigoSala, fila, col, jugadorId
}));
```

---

## 🚀 Cómo correrlo

### Requisitos

- Java 17+
- Maven 3.8+
- IntelliJ IDEA (recomendado) o cualquier IDE con soporte Maven

### Pasos

```bash
# Clonar el repositorio
git clone https://github.com/tu-usuario/tateti-game.git
cd tateti-game

# Compilar y correr
./mvnw spring-boot:run
```

El servidor arranca en `http://localhost:8080`.

### Jugar localmente

1. Abrís **dos pestañas** en `http://localhost:8080`
2. En la pestaña 1: ingresás tu nombre → **Conectar** → **Crear sala** → copiás el código de 6 letras
3. En la pestaña 2: ingresás otro nombre → **Conectar** → pegás el código → **Unirse**
4. ¡La partida comienza automáticamente!

---

## 🔧 Configuración de Lombok en IntelliJ

Si los `@Data`, `@Getter`, etc. muestran errores en el IDE:

1. `File → Settings → Plugins` → instalar **Lombok**
2. `File → Settings → Build, Execution, Deployment → Compiler → Annotation Processors` → tildar **Enable annotation processing**
3. Maven → **Reload Project**

El `pom.xml` ya incluye la versión explícita de Lombok (`1.18.36`) tanto en la dependencia como en el `annotationProcessorPaths`, que es lo que permite que IntelliJ la resuelva correctamente.

---

## 🗺️ Flujo completo de una partida

```
Jugador A (ana)                    Servidor                    Jugador B (juan)
      |                                |                               |
      |-- /app/crear ----------------->|                               |
      |                         crea sala A3FX92                       |
      |<-- /topic/init/ana ------------|                               |
      |   (recibe código A3FX92)       |                               |
      |-- suscribe /topic/sala/A3FX92  |                               |
      |                                |                               |
      |                                |<-- /app/unirse (A3FX92) ------|
      |                         agrega jugador B                       |
      |                         estado: EN_CURSO                       |
      |<-- /topic/sala/A3FX92 -------->|-----> /topic/sala/A3FX92 ----|
      |   (turno de X = ana)           |       (turno de X = ana)      |
      |                                |                               |
      |-- /app/mover (fila:1, col:1) ->|                               |
      |                         valida turno ✓                         |
      |                         marca celda                            |
      |                         chequea ganador                        |
      |                         cambia turno → O                       |
      |<-- /topic/sala/A3FX92 -------->|-----> /topic/sala/A3FX92 ----|
      |   (tablero actualizado)        |       (turno de O = juan)     |
      |                               ...                              |
```
