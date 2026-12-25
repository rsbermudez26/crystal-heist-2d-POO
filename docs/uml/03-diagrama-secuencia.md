# 3. Diagramas de Secuencia (DS) — CRYSTAL HEIST 2D

Modelan el intercambio cronológico de mensajes entre objetos en los tres escenarios críticos del videojuego.

---

## 3.1 Conexión de los 3 jugadores e inicio de partida

```mermaid
sequenceDiagram
    actor J as Jugador (1..3)
    participant V as VentanaLobby
    participant C as ConexionCliente
    participant S as ServidorJuego
    participant M as ManejadorCliente
    participant E as MotorJuego
    participant F as FabricaHeroes

    J->>V: Ingresa nombre, elige clase y pulsa Conectar
    V->>C: conectar(nombre, clase)
    C->>S: TCP connect(host, 5050)
    S->>M: crear hilo ManejadorCliente
    C->>M: "UNIRSE|Ana|TIRADOR\n"
    M->>E: registrarJugador("P1", "Ana", TIRADOR)
    alt Sala llena (ya hay 3)
        E-->>M: lanza ExcepcionSalaLlena
        M-->>C: "ERROR|SALA_LLENA|Maximo 3 jugadores\n"
    else Cupo disponible
        E->>F: crearHeroe("P1", "Ana", TIRADOR, inicio1)
        F-->>E: instancia Tirador
        E-->>M: Heroe creado
        M-->>C: "BIENVENIDO|P1|21|15|<mapa>\n"
        S-->>C: "SALA|<conectados>/3|<resumen>\n"
        opt Se conectó el 3er jugador
            E->>E: cambiarFase(EN_CURSO)
            S-->>C: "EVENTO|PARTIDA_INICIADA|GO\n"
        end
    end
```

---

## 3.2 Ejecución de Habilidad Especial en red (`Adapter` + `Command`)

```mermaid
sequenceDiagram
    actor U as Usuario
    participant T as AdaptadorTeclado
    participant C as ConexionCliente
    participant M as ManejadorCliente
    participant A as AdaptadorMensajesSocket
    participant Q as ColaComandos
    participant E as MotorJuego
    participant H as Heroe (Polimórfico)
    participant P as PanelJuego

    U->>T: Presiona tecla Espacio
    T->>C: enviarComando("CMD|ESPECIAL|DERECHA")
    C->>M: "CMD|ESPECIAL|DERECHA\n"
    M->>A: interpretarComando("P1", linea)
    alt Mensaje malformado
        A-->>M: lanza ExcepcionMensajeProtocolo
        M-->>C: "ERROR|PROTOCOLO_INVALIDO|...\n"
    else Mensaje válido
        A-->>M: ComandoHabilidadEspecial("P1", DERECHA)
        M->>Q: offer(comando)
    end
    Note over E: Tick del BucleJuego (30 Hz)
    E->>Q: poll() comandos pendientes
    E->>H: usarHabilidadEspecial(motor, DERECHA)
    Note over H: Tirador: disparo perforante<br/>Tanque: DecoradorEscudo<br/>Saboteador: muro/trampa
    E->>A: serializarEstado(instantanea)
    A-->>E: "ESTADO|...|...\n"
    E-->>C: broadcast a los 3 clientes
    C->>P: actualizarEstado(instantanea)
    P->>P: repaint()
```

---

## 3.3 Eliminación, derrame de cristales y reaparición (5 s)

```mermaid
sequenceDiagram
    participant G as Guardia IA
    participant E as MotorJuego
    participant H as Heroe
    participant C as Cristal (suelo)
    participant S as ServidorJuego

    G->>E: colisión con Heroe (enfriamiento listo)
    E->>H: recibirDanio(25)
    H-->>E: danioAplicado = 25 (HP actual = 0)
    alt HP llegó a 0
        E->>H: derramarCristales()
        H-->>E: cantidadDerramada (ej. 4)
        E->>C: crear 4 cristales dispersos cerca de la celda
        E->>H: iniciarReaparicion(5.0)
        E->>S: emitir EVENTO|ELIMINADO|P1
        loop Cada tick durante 5.0 s
            E->>H: descontarTiempoReaparicion(dt)
        end
        E->>H: reaparecer() en puntoInicio con HP completo
        E->>S: emitir EVENTO|REAPARICION|P1
    end
```
