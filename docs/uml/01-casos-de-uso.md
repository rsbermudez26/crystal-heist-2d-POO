# 1. Diagrama de Casos de Uso (DCU) — CRYSTAL HEIST 2D

Modela las interacciones de los actores externos con el sistema **CRYSTAL HEIST 2D**, incluyendo las relaciones de inclusión (`«include»`) y extensión (`«extend»`) evaluadas en la Unidad Temática V.

---

## Diagrama

```mermaid
flowchart LR
    J["Actor: Jugador"]
    G["Actor: Guardia IA (Servidor)"]
    S["Actor: Temporizador / Núcleo (Sistema)"]

    subgraph SYS["Sistema: CRYSTAL HEIST 2D"]
        direction TB
        CU01(["CU-01: Conectarse al servidor"])
        CU02(["CU-02: Seleccionar clase de héroe"])
        CU03(["CU-03: Desplazarse en el laberinto"])
        CU04(["CU-04: Disparar proyectil primario"])
        CU05(["CU-05: Usar habilidad especial"])
        CU06(["CU-06: Destruir bloque"])
        CU07(["CU-07: Generar consumible aleatorio"])
        CU08(["CU-08: Recoger consumible / bonus"])
        CU09(["CU-09: Recolectar cristal"])
        CU10(["CU-10: Actualizar peso y brillo"])
        CU11(["CU-11: Depositar cristal en Zona de Escape"])
        CU12(["CU-12: Evaluar condición de victoria"])
        CU13(["CU-13: Gestionar cuenta regresiva final"])
        CU14(["CU-14: Recibir daño y perder HP"])
        CU15(["CU-15: Derramar cristales y reaparecer (5 s)"])
        CU16(["CU-16: Generar fragmento de cristal"])
        CU17(["CU-17: Patrullar laberinto (BFS/A*)"])
        CU18(["CU-18: Detectar y perseguir jugador"])
        CU19(["CU-19: Atacar por colisión"])
    end

    J --- CU01
    J --- CU02
    J --- CU03
    J --- CU04
    J --- CU05
    J --- CU08
    J --- CU09
    J --- CU11

    S --- CU16
    S --- CU12

    G --- CU17
    G --- CU18
    G --- CU19

    CU01 -. "«include»" .-> CU02
    CU09 -. "«include»" .-> CU10
    CU11 -. "«include»" .-> CU12
    CU19 -. "«include»" .-> CU14

    CU06 -. "«extend»" .-> CU04
    CU06 -. "«extend»" .-> CU05
    CU07 -. "«extend»" .-> CU06
    CU13 -. "«extend»" .-> CU12
    CU14 -. "«extend»" .-> CU04
    CU15 -. "«extend»" .-> CU14
    CU18 -. "«extend»" .-> CU17
    CU19 -. "«extend»" .-> CU18
```

> **Nota:** la modalidad cooperativa (**Modo Supervivencia**, opcional) se modela como una extensión futura de `CU-12: Evaluar condición de victoria`, cambiando únicamente la estrategia `ModoJuego`.

---

## Actores

| Actor | Tipo | Descripción |
|---|---|---|
| **Jugador** | Primario (Humano) | Cada uno de los 3 usuarios conectados desde terminales independientes. Controla a su héroe mediante teclado. |
| **Guardia IA (Servidor)** | Secundario (Autónomo) | Entidad no jugable controlada por la lógica de IA del servidor. Patrulla, detecta por visión/brillo, persigue y daña. |
| **Temporizador / Núcleo (Sistema)** | Secundario (Sistema) | Dispara periódicamente la generación de cristales, gestiona enfriamientos, reapariciones (5 s) y cuentas regresivas. |

---

## Resumen de casos de uso clave

| ID | Caso de uso | Precondición | Flujo principal resumido | Postcondición |
|---|---|---|---|---|
| **CU-01** | Conectarse al servidor | Servidor escuchando en puerto TCP y sala con `< 3` jugadores. | El cliente envía `UNIRSE`; el servidor valida cupo (`ExcepcionSalaLlena` si está llena) y responde `BIENVENIDO`. | Jugador registrado en la sala de espera. |
| **CU-02** | Seleccionar clase de héroe | Conexión aceptada (`CU-01`). | El usuario elige `Tirador`, `Tanque` o `Saboteador`; `FabricaHeroes` instancia su héroe. | Partida inicia al completarse 3 jugadores. |
| **CU-05** | Usar habilidad especial | Héroe vivo y sin enfriamiento (`ExcepcionAccionInvalida` si está en recarga). | Ejecuta polimórficamente: disparo perforante (`Tirador`), escudo/embestida (`Tanque`) o trampa/muro artificial (`Saboteador`). | Efecto aplicado en el mundo y cooldown reiniciado. |
| **CU-09** | Recolectar cristal | Héroe vivo sobre una celda con cristal. | Suma el cristal al inventario (`«include»` `CU-10`: reduce velocidad y aumenta radio de brillo). | Cristal removido del suelo y sumado al héroe. |
| **CU-11** | Depositar cristal en Zona de Escape | Héroe vivo con `>= 1` cristal sobre su propia zona (`Z1`/`Z2`/`Z3`). | Transfiere cristales llevados a depositados y llama a `ModoJuego.evaluarVictoria()`. | Si alcanza 10 cristales, inicia cuenta regresiva final (`CU-13`). |
| **CU-15** | Derramar cristales y reaparecer | `HP <= 0` tras recibir daño. | Suelta todo el inventario en el suelo, incapacita al avatar por 5 s y luego lo reubica en su punto de inicio con HP completo. | Héroe operativo de nuevo sin cristales. |
| **CU-18** | Detectar y perseguir jugador | Jugador no camuflado dentro del campo de visión o radio de brillo. | Guardia cambia de `EstadoPatrullaje` a `EstadoPersecucion`, aumenta velocidad y recalcula ruta BFS/A\*. | Guardia persigue al objetivo hasta perderlo o colisionar. |
