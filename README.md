# Chess Template


Esta es la plantilla para tu proyecto de ajedrez. Vas a usarla para crear tu propio juego de ajedrez.

El proyecto contiene dos juegos independientes: ajedrez en `engine/.../chess`, damas internacionales
en `engine/.../checkers`, y primitivas de juego reutilizables en `engine/.../common`. Cada juego es
dueño de su propio paquete de UI. Las variantes de ajedrez viven en `engine/.../chess/variants`.

Esta plantilla viene con configuraciones para:

- Análisis estático de código
- Cobertura

Soporta tanto código Java como Kotlin.

## ¿Dónde deberías incluir tu código?

Tu código debe ir en el directorio `engine/src/main/java` o `engine/src/main/kotlin`.

## ¿Cómo compilar el proyecto?

Podés compilar el proyecto con el siguiente comando:

```bash
./gradlew build
```

## Ejecutar los juegos

La aplicación por defecto ejecuta ajedrez:

```bash
./gradlew run
```

Las damas internacionales tienen su propio entrypoint:

```bash
./gradlew runCheckers
```

Las variantes de ajedrez tienen entrypoints independientes:

```bash
./gradlew runProgressive
./gradlew runFischer
./gradlew runCapablanca
```

## Multiplayer en LAN

El servidor es autoritativo y el host juega con las blancas. El primer cliente remoto juega con las
negras; los clientes adicionales son espectadores de solo lectura.

El transporte de LAN usa el componente oficial
`edu.austral.dissis.chess:simple-client-server:1.2.0`, respaldado por Netty.

Iniciá la computadora host con el puerto por defecto (`5000`):

```bash
./gradlew runOnlineServer
```

Si ese puerto está ocupado, configurá otro mediante el entorno. El servidor y todos los clientes
deben usar el mismo puerto:

```bash
CHESS_SERVER_PORT=5001 ./gradlew runOnlineServer
```

En cada computadora remota, configurá la dirección y el puerto del servidor, y luego ejecutá:

```bash
CHESS_SERVER_HOST=<IP_DEL_SERVIDOR> CHESS_SERVER_PORT=5001 \
./gradlew runOnlineClient
```

### Seleccionar el juego y la variante

La partida se elige con dos variables de entorno: `CHESS_GAME` (`gameId`) y `CHESS_VARIANT`
(`variantId`). El default es ajedrez estándar (`chess` / `standard`) en el puerto `5000`. El servidor
y todos los clientes deben usar el **mismo** juego, variante y puerto.

Combinaciones disponibles:

| `CHESS_GAME` | `CHESS_VARIANT` |
| ------------ | --------------- |
| `chess`      | `standard`      |
| `chess`      | `progressive`   |
| `chess`      | `fischer`       |
| `chess`      | `capablanca`    |
| `checkers`   | `international`  |

Ejemplos:

```bash
# Hostear una partida de ajedrez Capablanca
CHESS_GAME=chess CHESS_VARIANT=capablanca ./gradlew runOnlineServer

# Hostear una partida de damas internacionales
CHESS_GAME=checkers CHESS_VARIANT=international ./gradlew runOnlineServer

# Unirse desde una computadora remota (mismo juego/variante/puerto que el host)
CHESS_SERVER_HOST=<IP_DEL_SERVIDOR> CHESS_GAME=checkers CHESS_VARIANT=international \
./gradlew runOnlineClient
```

Si no hay ningún juego registrado para el `CHESS_GAME`/`CHESS_VARIANT` solicitado, la aplicación
falla de entrada al arrancar con una `IllegalStateException`.

## Arquitectura: juegos desacoplados

El paquete `multiplayer` solo depende de `common`; **no** referencia a `chess` ni a `checkers`. Cada
juego aporta sus piezas a través de dos abstracciones definidas en `multiplayer`:

- `OnlineGameProvider` — las fábricas de partida (lado servidor, sin JavaFX).
- `OnlineUiProvider` — cómo montar la UI online de ese juego (lado cliente).

Ajedrez provee `ChessOnlineGameProvider` / `ChessOnlineUiProvider`; damas provee
`CheckersOnlineGameProvider` / `CheckersOnlineUiProvider`. Se conectan entre sí en un único
composition root, `edu.austral.dissis.chess.engine.app.GameRegistrations`, que es el único lugar que
conoce a los juegos concretos. Los entrypoints online (`OnlineServerApp`, `OnlineClientApp`) viven en
ese mismo paquete `app`.

### Agregar un juego

Implementá los dos providers del juego nuevo y registralos en `GameRegistrations`. Nada en
`multiplayer` ni en `common` cambia.

### Quitar un juego

Borrar el paquete solo **no** alcanza — algunos otros archivos todavía referencian al juego. Los
cambios se dividen entre lo que rompe la compilación y lo que solo importa en runtime. Usando ajedrez
como ejemplo:

**🔴 Rompe la compilación (obligatorio arreglar):**

- Borrar el paquete en sí — tanto `engine/src/main/java/.../engine/chess/` como sus tests
  `engine/src/test/java/.../engine/chess/`.
- `engine/.../app/GameRegistrations.java` — quitar las dos llamadas `register(...)` de ajedrez (y sus
  imports). Este es el composition root, el único lugar donde el acoplamiento se concentra a
  propósito.
- Tests que referencian ajedrez: `test/.../engine/app/OnlineMultiplayerIntegrationTest.java` (usa
  `"chess"`/`"standard"`/`"capablanca"`) y el runner del examen
  (`test/.../exam/ChessTestGameRunner.java`, usado por `exam/Exam.java`). Ajustalos a un juego que
  sobreviva o quitá las partes específicas de ajedrez.

**🟡 Solo importa en runtime / limpieza (no rompe `build`):**

- `multiplayer/NetworkConfig.java` — apuntá `DEFAULT_GAME_ID` / `DEFAULT_VARIANT_ID` (o las variables
  de entorno `CHESS_GAME` / `CHESS_VARIANT`) a un juego que siga registrado; de lo contrario la
  aplicación online falla de entrada al arrancar con `IllegalStateException`.
- `engine/build.gradle` — las tasks `run` (default), `runProgressive`, `runFischer` y `runCapablanca`
  apuntan a main classes de ajedrez. No rompen `./gradlew build`; solo fallan si invocás esa task
  puntual. Repuntá el `run` default (por ejemplo a `CheckersApp`) o borrá las tasks que no uses.

Nota: como el registro es **explícito** (ver `GameRegistrations`), quitar un juego requiere esa única
edición de código. Un esquema basado en `ServiceLoader` (SPI) lo volvería "borrar el paquete, sin
tocar código", a costa de un poco más de maquinaria. En cualquier caso, `multiplayer` y `common`
nunca necesitan cambiar, y los tests del examen siempre requieren atención porque son específicos de
ajedrez por diseño.
