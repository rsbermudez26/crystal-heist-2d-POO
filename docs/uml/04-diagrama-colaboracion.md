# 4. Diagramas de Colaboración (Comunicación) — CRYSTAL HEIST 2D

Muestran la **organización estructural** de los objetos que colaboran y el **orden numérico** de los mensajes intercambiados (complemento directo de los Diagramas de Secuencia — Unidad Temática V, Tema 4).

---

## 4.1 Procesamiento de comando de jugador en red

```mermaid
flowchart LR
    U[":Usuario"]
    T[":AdaptadorTeclado"]
    C[":ConexionCliente"]
    M[":ManejadorCliente"]
    A[":AdaptadorMensajesSocket"]
    Q[":ColaComandos"]
    E[":MotorJuego"]
    H[":Heroe"]
    P[":PanelJuego"]

    U -- "1: presionarTecla()" --> T
    T -- "1.1: enviarComando(linea)" --> C
    C -- "1.2: TCP CMD|..." --> M
    M -- "2: interpretarComando(id, linea)" --> A
    A -- "2.1: crear ComandoJugador" --> M
    M -- "3: offer(comando)" --> Q
    E -- "4: poll()" --> Q
    E -- "5: ejecutar(motor)" --> H
    E -- "6: serializarEstado(snapshot)" --> A
    E -- "7: difundir(ESTADO|...)" --> C
    C -- "7.1: actualizarEstado(snapshot)" --> P
```

**Orden de ejecución:**
1. El usuario interactúa con `:AdaptadorTeclado`, que traduce la tecla a un mensaje del protocolo y lo delega a `:ConexionCliente`.
2. `:ManejadorCliente` usa `:AdaptadorMensajesSocket` para convertir la línea TCP en un objeto `ComandoJugador` concreto (`ComandoMover`, `ComandoDisparar` o `ComandoHabilidadEspecial`).
3. El comando se encola de forma thread-safe en `:ColaComandos`.
4. En el siguiente tick, `:MotorJuego` extrae y ejecuta el comando sobre `:Heroe`.
5. Se serializa el nuevo estado y se difunde a los clientes para actualizar `:PanelJuego`.

---

## 4.2 Detección de brillo y cambio de estado de Guardia IA (`State`)

```mermaid
flowchart TB
    E[":MotorJuego"]
    G[":Guardia"]
    EP[":EstadoPatrullaje"]
    EC[":EstadoPersecucion"]
    H[":Heroe"]
    B[":BuscadorRutasBFS"]
    MAP[":MapaLaberinto"]

    E -- "1: actualizarIA(motor, dt)" --> G
    G -- "1.1: actualizar(guardia, motor, dt)" --> EP
    EP -- "1.2: getRadioBrillo() / estaVivo()" --> H
    EP -- "1.3: cambiarEstado(EstadoPersecucion)" --> G
    G -- "2: actualizar(guardia, motor, dt)" --> EC
    EC -- "2.1: calcularRuta(mapa, origen, destino)" --> B
    B -- "2.2: esTransitable(fila, col)" --> MAP
    EC -- "2.3: mover(direccion, dt, mapa)" --> G
    E -- "3: verificarColision(guardia, heroe)" --> H
```

**Orden de ejecución:**
1. `:MotorJuego` invoca `actualizarIA` sobre cada `:Guardia`, que delega en su estado actual (`:EstadoPatrullaje`).
2. `:EstadoPatrullaje` consulta el brillo efectivo de cada `:Heroe` (afectado por cristales y por `DecoradorCamuflaje`).
3. Si un héroe visible cae dentro del rango de visión o su destello supera el umbral, `:Guardia` cambia a `:EstadoPersecucion`.
4. `:EstadoPersecucion` solicita a `:BuscadorRutasBFS` la ruta más corta consultando `:MapaLaberinto` y mueve al guardia con velocidad aumentada.
5. Si ocurre colisión, `:MotorJuego` aplica daño sobre `:Heroe`.
