# 2. Diagrama de Clases (DC) — CRYSTAL HEIST 2D

Para mantener legibilidad completa sin sacrificar rigor técnico, el Diagrama de Clases se presenta en **cuatro vistas complementarias**:
1. **Jerarquía de Entidades, Héroes y Fábricas (`Factory`)**
2. **IA de Guardias (`State`), Modificadores (`Decorator`) y Modos de Juego**
3. **Red, Comandos (`Command`), Adaptadores (`Adapter`) y `Singleton`**
4. **Jerarquía de Excepciones Propias y Capa Común**

Leyenda de relaciones UML:
- `<|--` Herencia / Generalización
- `<|..` Realización / Implementación de interfaz
- `*--` Composición (ciclo de vida dependiente)
- `o--` Agregación (referencia compartida)
- `-->` Asociación navegable
- `..>` Dependencia

---

## 2.1 Entidades, Héroes Polimórficos, Mapa y `Factory`

```mermaid
classDiagram
    class Entidad {
        <<abstract>>
        -String id
        -double x
        -double y
        -double radio
        -boolean activa
        +getId() String
        +getX() double
        +getY() double
        +getRadio() double
        +colisionaCon(Entidad otra) boolean
    }

    class EntidadMovil {
        <<abstract>>
        -double velocidadBase
        -Direccion orientacion
        +mover(Direccion dir, double dt, MapaLaberinto mapa) void
        +getVelocidadBase() double
        +getOrientacion() Direccion
    }

    class Heroe {
        <<abstract>>
        -String nombreJugador
        -ClaseHeroe claseHeroe
        -int hp
        -int hpMaximo
        -int cristalesLlevados
        -int cristalesDepositados
        -double enfriamientoEspecial
        -double tiempoReaparicion
        -PosicionGrilla puntoInicio
        -EstadisticasHeroe estadisticas
        +usarHabilidadEspecial(MotorJuego motor, Direccion dir)* void
        +dispararPrimario(MotorJuego motor, Direccion dir) void
        +recibirDanio(int cantidad) int
        +curar(int cantidad) void
        +aplicarDecorador(DecoradorEstadisticasHeroe dec) void
        +getVelocidadEfectiva() double
        +getRadioBrillo() double
        +estaVivo() boolean
        +depositarCristales() int
        +derramarCristales() int
        +reaparecer() void
    }

    class Tirador {
        +usarHabilidadEspecial(MotorJuego motor, Direccion dir) void
    }

    class Tanque {
        +usarHabilidadEspecial(MotorJuego motor, Direccion dir) void
    }

    class Saboteador {
        +usarHabilidadEspecial(MotorJuego motor, Direccion dir) void
    }

    class Proyectil {
        -String idPropietario
        -Direccion direccion
        -double velocidad
        -int danio
        -boolean perforante
        -int bloquesRestantes
        +actualizar(double dt) void
        +esPerforante() boolean
    }

    class Trampa {
        -String idPropietario
        -int danio
        -double tiempoVidaRestante
        +actualizar(double dt) void
        +haExpirado() boolean
    }

    class Cristal {
        -PosicionGrilla celda
        -boolean desdeNucleo
    }

    class Consumible {
        -TipoConsumible tipo
        -PosicionGrilla celda
        +aplicarA(Heroe heroe) void
    }

    class MapaLaberinto {
        -int filas
        -int columnas
        -TipoCelda[][] celdas
        -PosicionGrilla posicionNucleo
        -PosicionGrilla[] zonasEscape
        -PosicionGrilla[] puntosInicio
        +getCelda(int fila, int col) TipoCelda
        +setCelda(int fila, int col, TipoCelda tipo) void
        +esTransitable(int fila, int col) boolean
        +destruirBloque(int fila, int col) boolean
        +validar() void
    }

    class FabricaHeroes {
        <<abstract>>
        +crearHeroe(String id, String nombre, int indice, PosicionGrilla inicio)* Heroe
        +obtenerFabrica(ClaseHeroe clase)$ FabricaHeroes
    }

    class FabricaTirador {
        +crearHeroe(String id, String nombre, int indice, PosicionGrilla inicio) Heroe
    }

    class FabricaTanque {
        +crearHeroe(String id, String nombre, int indice, PosicionGrilla inicio) Heroe
    }

    class FabricaSaboteador {
        +crearHeroe(String id, String nombre, int indice, PosicionGrilla inicio) Heroe
    }

    class FabricaConsumibles {
        <<Factory>>
        +crearAleatorio(String id, PosicionGrilla celda) Consumible
        +crear(String id, TipoConsumible tipo, PosicionGrilla celda) Consumible
    }

    Entidad <|-- EntidadMovil
    Entidad <|-- Proyectil
    Entidad <|-- Trampa
    Entidad <|-- Cristal
    Entidad <|-- Consumible
    EntidadMovil <|-- Heroe
    Heroe <|-- Tirador
    Heroe <|-- Tanque
    Heroe <|-- Saboteador
    FabricaHeroes ..> Heroe : crea
    FabricaHeroes <|-- FabricaTirador
    FabricaHeroes <|-- FabricaTanque
    FabricaHeroes <|-- FabricaSaboteador
    FabricaTirador ..> Tirador
    FabricaTanque ..> Tanque
    FabricaSaboteador ..> Saboteador
    FabricaConsumibles ..> Consumible : crea
    MapaLaberinto "1" *-- "1..*" TipoCelda : contiene
```

---

## 2.2 Guardia IA (`State`), Modificadores (`Decorator`) y Modos de Juego

```mermaid
classDiagram
    class Guardia {
        -EstadoGuardia estadoActual
        -List~PosicionGrilla~ rutaActual
        -List~PosicionGrilla~ puntosPatrulla
        -double enfriamientoAtaque
        -String idObjetivo
        +actualizarIA(MotorJuego motor, double dt) void
        +cambiarEstado(EstadoGuardia nuevoEstado) void
        +getModoActual() ModoGuardia
        +puedeAtacar() boolean
    }

    class EstadoGuardia {
        <<interface>>
        +actualizar(Guardia guardia, MotorJuego motor, double dt) void
        +getModo() ModoGuardia
    }

    class EstadoPatrullaje {
        +actualizar(Guardia guardia, MotorJuego motor, double dt) void
        +getModo() ModoGuardia
    }

    class EstadoPersecucion {
        +actualizar(Guardia guardia, MotorJuego motor, double dt) void
        +getModo() ModoGuardia
    }

    class BuscadorRutas {
        <<interface>>
        +calcularRuta(MapaLaberinto mapa, PosicionGrilla origen, PosicionGrilla destino) List~PosicionGrilla~
    }

    class BuscadorRutasBFS {
        +calcularRuta(MapaLaberinto mapa, PosicionGrilla origen, PosicionGrilla destino) List~PosicionGrilla~
    }

    class EstadisticasHeroe {
        <<interface>>
        +getMultiplicadorVelocidad() double
        +getMultiplicadorBrillo() double
        +getMultiplicadorEnfriamiento() double
        +tieneEscudoActivo() boolean
        +actualizar(double dt) void
        +desenvolverExpirados() EstadisticasHeroe
    }

    class EstadisticasBase {
        +getMultiplicadorVelocidad() double
        +getMultiplicadorBrillo() double
        +getMultiplicadorEnfriamiento() double
        +tieneEscudoActivo() boolean
    }

    class DecoradorEstadisticasHeroe {
        <<abstract>>
        -EstadisticasHeroe envuelto
        -double tiempoRestante
        +haExpirado() boolean
        +desenvolverExpirados() EstadisticasHeroe
    }

    class DecoradorVelocidad {
        -double multiplicador
        +getMultiplicadorVelocidad() double
    }

    class DecoradorCamuflaje {
        +getMultiplicadorBrillo() double
    }

    class DecoradorSupercarga {
        +getMultiplicadorEnfriamiento() double
    }

    class DecoradorEscudo {
        +tieneEscudoActivo() boolean
    }

    class ModoJuego {
        <<interface>>
        +getTipo() TipoModoJuego
        +evaluar(MotorJuego motor, double dt) ResultadoPartida
    }

    class ModoExtraccion {
        -int metaCristales
        -String idLiderCuentaRegresiva
        -double tiempoRestanteCuenta
        +evaluar(MotorJuego motor, double dt) ResultadoPartida
    }

    class ModoSupervivencia {
        <<opcional>>
        -int metaCombinada
        -double tiempoGlobalRestante
        +evaluar(MotorJuego motor, double dt) ResultadoPartida
    }

    Guardia "1" o-- "1" EstadoGuardia : delega comportamiento
    EstadoGuardia <|.. EstadoPatrullaje
    EstadoGuardia <|.. EstadoPersecucion
    EstadoPatrullaje ..> BuscadorRutas : usa
    EstadoPersecucion ..> BuscadorRutas : usa
    BuscadorRutas <|.. BuscadorRutasBFS

    EstadisticasHeroe <|.. EstadisticasBase
    EstadisticasHeroe <|.. DecoradorEstadisticasHeroe
    DecoradorEstadisticasHeroe "1" o-- "1" EstadisticasHeroe : envuelve
    DecoradorEstadisticasHeroe <|-- DecoradorVelocidad
    DecoradorEstadisticasHeroe <|-- DecoradorCamuflaje
    DecoradorEstadisticasHeroe <|-- DecoradorSupercarga
    DecoradorEstadisticasHeroe <|-- DecoradorEscudo

    ModoJuego <|.. ModoExtraccion
    ModoJuego <|.. ModoSupervivencia
```

---

## 2.3 Red, Motor, `Command`, `Adapter` y `Singleton`

```mermaid
classDiagram
    class ServidorJuego {
        -ServerSocket socketServidor
        -MotorJuego motor
        -List~ManejadorCliente~ clientes
        -ExecutorService poolHilos
        +iniciar() void
        +difundir(String mensaje) void
        +detener() void
    }

    class ManejadorCliente {
        <<Runnable>>
        -Socket socket
        -String idJugador
        -BufferedReader entrada
        -PrintWriter salida
        -ServidorJuego servidor
        +run() void
        +enviar(String mensaje) void
        +cerrar() void
    }

    class MotorJuego {
        -MapaLaberinto mapa
        -Map~String, Heroe~ heroes
        -List~Guardia~ guardias
        -List~Proyectil~ proyectiles
        -List~Trampa~ trampas
        -List~Cristal~ cristales
        -List~Consumible~ consumibles
        -BlockingQueue~ComandoJugador~ colaComandos
        -ModoJuego modoJuego
        -BuscadorRutas buscadorRutas
        -FaseJuego fase
        +encolarComando(ComandoJugador cmd) void
        +avanzarTick(double dt) InstantaneaMundo
        +registrarJugador(String id, String nombre, ClaseHeroe clase) Heroe
    }

    class ComandoJugador {
        <<interface>>
        +getIdJugador() String
        +ejecutar(MotorJuego motor) void
    }

    class ComandoMover {
        -String idJugador
        -Direccion direccion
        +ejecutar(MotorJuego motor) void
    }

    class ComandoDisparar {
        -String idJugador
        -Direccion direccion
        +ejecutar(MotorJuego motor) void
    }

    class ComandoHabilidadEspecial {
        -String idJugador
        -Direccion direccion
        +ejecutar(MotorJuego motor) void
    }

    class AdaptadorMensajesSocket {
        <<Adapter>>
        +interpretarComando(String idJugador, String linea) ComandoJugador
        +serializarEstado(InstantaneaMundo snap) String
        +serializarBienvenido(String idJugador, MapaLaberinto mapa) String
    }

    class AdaptadorTeclado {
        <<Adapter>>
        -ConexionCliente conexion
        +keyPressed(KeyEvent e) void
        +keyReleased(KeyEvent e) void
    }

    class ConexionCliente {
        -Socket socket
        -String host
        -int puerto
        -OyenteEstadoCliente oyente
        +conectar(String nombre, ClaseHeroe clase) void
        +enviarComando(String linea) void
        +desconectar() void
    }

    class PanelJuego {
        -InstantaneaMundo ultimaInstantanea
        -String idJugadorLocal
        +actualizarEstado(InstantaneaMundo snap) void
        +paintComponent(Graphics g) void
    }

    class ConfiguracionJuego {
        <<Singleton>>
        -ConfiguracionJuego instancia$
        -int puertoServidor
        -int jugadoresRequeridos
        -int frecuenciaTicksHz
        +obtenerInstancia()$ ConfiguracionJuego
    }

    class RegistroJuego {
        <<Singleton>>
        -RegistroJuego instancia$
        -Nivel nivelMinimo
        +obtenerInstancia()$ RegistroJuego
        +info(String origen, String mensaje) void
        +error(String origen, String mensaje) void
    }

    ServidorJuego "1" *-- "1" MotorJuego : coordina
    ServidorJuego "1" *-- "0..3" ManejadorCliente : gestiona
    ManejadorCliente ..> AdaptadorMensajesSocket : usa
    ManejadorCliente --> MotorJuego : encola comandos
    MotorJuego "1" o-- "0..*" ComandoJugador : procesa
    ComandoJugador <|.. ComandoMover
    ComandoJugador <|.. ComandoDisparar
    ComandoJugador <|.. ComandoHabilidadEspecial
    MotorJuego "1" *-- "1" MapaLaberinto
    MotorJuego "1" *-- "0..3" Heroe
    MotorJuego "1" *-- "1..*" Guardia
    MotorJuego "1" o-- "1" ModoJuego
    MotorJuego "1" o-- "1" BuscadorRutas
    MotorJuego ..> ConfiguracionJuego : consulta
    MotorJuego ..> RegistroJuego : registra
    AdaptadorTeclado --> ConexionCliente : envia
    ConexionCliente ..> PanelJuego : notifica estado
```

---

## 2.4 Jerarquía de Excepciones Propias y Modelos Comunes

```mermaid
classDiagram
    class Exception

    class ExcepcionCrystalHeist {
        -String codigoError
        +getCodigoError() String
    }

    class ExcepcionMensajeProtocolo {
        +ExcepcionMensajeProtocolo(String mensaje)
    }

    class ExcepcionAccionInvalida {
        +ExcepcionAccionInvalida(String mensaje)
    }

    class ExcepcionSalaLlena {
        +ExcepcionSalaLlena(String mensaje)
    }

    class ExcepcionMapaInvalido {
        +ExcepcionMapaInvalido(String mensaje)
    }

    class PosicionGrilla {
        -int fila
        -int columna
        +desplazar(Direccion dir) PosicionGrilla
        +distanciaManhattan(PosicionGrilla otra) int
    }

    class Direccion {
        <<enumeration>>
        ARRIBA
        ABAJO
        IZQUIERDA
        DERECHA
        NINGUNA
    }

    class ClaseHeroe {
        <<enumeration>>
        TIRADOR
        TANQUE
        SABOTEADOR
    }

    class TipoCelda {
        <<enumeration>>
        PASILLO
        MURO_INDESTRUCTIBLE
        BLOQUE_DESTRUCTIBLE
        NUCLEO_ENERGIA
        ZONA_ESCAPE_1
        ZONA_ESCAPE_2
        ZONA_ESCAPE_3
        MURO_ARTIFICIAL
    }

    class TipoConsumible {
        <<enumeration>>
        POCION_SALUD
        PROPULSOR_VELOCIDAD
        SUPERCARGADOR
        CAMUFLAJE
    }

    Exception <|-- ExcepcionCrystalHeist
    ExcepcionCrystalHeist <|-- ExcepcionMensajeProtocolo
    ExcepcionCrystalHeist <|-- ExcepcionAccionInvalida
    ExcepcionCrystalHeist <|-- ExcepcionSalaLlena
    ExcepcionCrystalHeist <|-- ExcepcionMapaInvalido
    PosicionGrilla ..> Direccion : usa
```
