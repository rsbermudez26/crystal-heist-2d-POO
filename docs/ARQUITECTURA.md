# Arquitectura y Diseño POO — CRYSTAL HEIST 2D

Este documento alinea cada requisito del enunciado con los temas evaluados en el Plan de Clases de **Programación Orientada a Objetos (UCAB)**.

---

## 1. Mapeo con el Plan de Clases

| Tema del programa | Dónde se aplica en el proyecto |
|---|---|
| Abstracción y Encapsulamiento | Entidades con estado privado y métodos que protegen invariantes (`recibirDanio`, `agregarCristal`, `mover`). |
| Herencia y Polimorfismo | `Entidad` → `EntidadMovil` → `Heroe` (`Tirador`, `Tanque`, `Saboteador`) / `Guardia`. |
| Clases Abstractas vs. Interfaces | Clases abstractas para estado compartido (`Entidad`, `EntidadMovil`, `Heroe`); interfaces para contratos (`ComandoJugador`, `EstadoGuardia`, `ModoJuego`, `EstadisticasHeroe`, `OyenteEventosJuego`). |
| Genéricos | Utilidades tipadas de grilla/mensajería o cola de eventos. |
| Ley de Demeter / Clean Code | Separación estricta modelo / red / IA / interfaz; snapshots inmutables para no exponer el modelo interno del servidor al cliente. |
| Excepciones propias (Semana 6) | `ExcepcionCrystalHeist` → `ExcepcionMensajeProtocolo`, `ExcepcionAccionInvalida`, `ExcepcionSalaLlena`, `ExcepcionMapaInvalido`. |
| Concurrencia e Hilos (Semana 10) | Hilo principal `BucleJuego` (~30 Hz), un hilo `ManejadorCliente` por jugador, `BlockingQueue<ComandoJugador>` thread-safe y snapshots inmutables. |
| S.O.L.I.D. (Semanas 10–11) | Detallado en la sección 2. |
| Patrón **Factory** (Semana 12) | `FabricaHeroes` y `FabricaConsumibles` encapsulan la creación de subclases. |
| Patrón **Singleton** (Semana 13) | `ConfiguracionJuego` (constantes de balance/red) y `RegistroJuego` (log central). |
| Patrón **Adapter** (Semana 13) | `AdaptadorMensajesSocket` (traduce texto TCP ↔ `ComandoJugador` / estado) y `AdaptadorTeclado` (traduce `KeyEvent` de Swing ↔ comandos). |
| Patrón **Decorator** (Semana 14) | `DecoradorEstadisticasHeroe` (`DecoradorVelocidad`, `DecoradorCamuflaje`, `DecoradorSupercarga`, `DecoradorEscudo`) para modificadores temporales. |
| Patrón **Command** (Semana 14) | `ComandoJugador` (`ComandoMover`, `ComandoDisparar`, `ComandoHabilidadEspecial`). |
| Patrón **State** (complemento IA) | `EstadoGuardia` (`EstadoPatrullaje`, `EstadoPersecucion`). |

---

## 2. Principios S.O.L.I.D.

- **S (Responsabilidad Única):** `ServidorJuego` acepta sockets; `ManejadorCliente` lee/escribe un cliente; `MotorJuego` ejecuta ticks y reglas; `BuscadorRutas` calcula caminos; `PanelJuego` dibuja snapshots.
- **O (Abierto/Cerrado):** agregar un nuevo héroe, un consumible o un `ModoJuego` (`ModoSupervivencia`) solo exige crear una nueva clase y registrarla en su fábrica, sin alterar el bucle principal.
- **L (Sustitución de Liskov):** cualquier subclase de `Heroe` (`Tirador`, `Tanque`, `Saboteador`) o cualquier `DecoradorEstadisticasHeroe` sustituye al tipo base sin romper velocidad, brillo o daño.
- **I (Segregación de Interfaces):** contratos pequeños y enfocados (`ComandoJugador`, `EstadoGuardia`, `ModoJuego`, `EstadisticasHeroe`) en lugar de una interfaz gigante.
- **D (Inversión de Dependencias):** `MotorJuego` depende de abstracciones (`ModoJuego`, `BuscadorRutas`, `OyenteEventosJuego`), no de clases concretas ni de Swing.

---

## 3. Protocolo Cliente-Servidor (TCP, sin librerías externas)

Mensajes delimitados por salto de línea (`\n`) con campos separados por `|`.

### Cliente → Servidor
```text
UNIRSE|<nombreJugador>|<TIRADOR|TANQUE|SABOTEADOR>
CMD|MOVER|<ARRIBA|ABAJO|IZQUIERDA|DERECHA|NINGUNA>
CMD|DISPARAR|<ARRIBA|ABAJO|IZQUIERDA|DERECHA>
CMD|ESPECIAL|<ARRIBA|ABAJO|IZQUIERDA|DERECHA>
PING|<marcaTiempo>
```

### Servidor → Cliente
```text
BIENVENIDO|<idJugador>|<columnas>|<filas>|<celdasSerializadas>
SALA|<conectados>/3|<resumenJugadores>
ESTADO|<tick>|<modo>|<fase>|<cuentaRegresivaMs>|<jugadores>|<guardias>|<cristales>|<proyectiles>|<trampas>|<consumibles>|<cambiosMapa>
EVENTO|<tipo>|<detalle>
ERROR|<codigo>|<mensaje>
FIN|<idGanador>|<motivo>
```

---

## 4. Diagrama de Clases Base (UML — evolución inicial)

```mermaid
classDiagram
    class Entidad {
        <<abstract>>
        -String id
        -double x
        -double y
        -double radio
        +getId() String
        +getX() double
        +getY() double
    }

    class EntidadMovil {
        <<abstract>>
        -double velocidadBase
        -Direccion orientacion
        +mover(double dt) void
    }

    class Heroe {
        <<abstract>>
        -int hp
        -int hpMaximo
        -int cristalesLlevados
        -int cristalesDepositados
        -double enfriamientoRestante
        +usarHabilidadEspecial(MotorJuego motor)* void
        +recibirDanio(int cantidad) void
        +getVelocidadEfectiva() double
        +getRadioBrillo() double
    }

    class Tirador {
        +usarHabilidadEspecial(MotorJuego motor) void
    }
    class Tanque {
        +usarHabilidadEspecial(MotorJuego motor) void
    }
    class Saboteador {
        +usarHabilidadEspecial(MotorJuego motor) void
    }

    class Guardia {
        -EstadoGuardia estado
        +actualizarIA(MotorJuego motor, double dt) void
        +setEstado(EstadoGuardia estado) void
    }

    class EstadoGuardia {
        <<interface>>
        +actualizar(Guardia guardia, MotorJuego motor, double dt) void
    }
    class EstadoPatrullaje
    class EstadoPersecucion

    class ComandoJugador {
        <<interface>>
        +ejecutar(MotorJuego motor, String idJugador) void
    }

    class EstadisticasHeroe {
        <<interface>>
        +getMultiplicadorVelocidad() double
        +getMultiplicadorBrillo() double
        +getMultiplicadorEnfriamiento() double
        +tieneEscudoActivo() boolean
    }
    class DecoradorEstadisticasHeroe {
        <<abstract>>
        #EstadisticasHeroe envuelto
    }

    class ModoJuego {
        <<interface>>
        +evaluarVictoria(MotorJuego motor) ResultadoPartida
    }

    Entidad <|-- EntidadMovil
    EntidadMovil <|-- Heroe
    EntidadMovil <|-- Guardia
    Heroe <|-- Tirador
    Heroe <|-- Tanque
    Heroe <|-- Saboteador
    Guardia o-- EstadoGuardia
    EstadoGuardia <|.. EstadoPatrullaje
    EstadoGuardia <|.. EstadoPersecucion
    EstadisticasHeroe <|.. DecoradorEstadisticasHeroe
    DecoradorEstadisticasHeroe <|-- DecoradorVelocidad
    DecoradorEstadisticasHeroe <|-- DecoradorCamuflaje
    DecoradorEstadisticasHeroe <|-- DecoradorSupercarga
    DecoradorEstadisticasHeroe <|-- DecoradorEscudo
    ModoJuego <|.. ModoExtraccion
```

---

## 5. Flujo de una Acción en Red (Diagrama de Secuencia)

```mermaid
sequenceDiagram
    participant U as Usuario
    participant T as AdaptadorTeclado
    participant C as ConexionCliente
    participant S as ManejadorCliente (Servidor)
    participant A as AdaptadorMensajesSocket
    participant Q as ColaComandos
    participant M as MotorJuego (BucleJuego)

    U->>T: Presiona tecla (ej. Espacio)
    T->>C: ComandoHabilidadEspecial
    C->>S: "CMD|ESPECIAL|DERECHA\n"
    S->>A: interpretar("CMD|ESPECIAL|DERECHA")
    A-->>S: ComandoHabilidadEspecial
    S->>Q: offer(comando)
    M->>Q: poll() en cada tick
    M->>M: comando.ejecutar(motor, idJugador)
    M-->>S: InstantaneaMundo actualizada
    S-->>C: "ESTADO|...\n"
    C-->>U: Repinta PanelJuego (Swing)
```
