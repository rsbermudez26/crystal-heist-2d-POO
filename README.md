# CRYSTAL HEIST 2D

Videojuego multijugador 2D (*top-down*) con arquitectura **Cliente-Servidor en Java**, desarrollado para la unidad curricular **Programación Orientada a Objetos** (UCAB — Prof. Jannelly Bello, 3er Semestre, Período 202715).

- **Equipo:** 3 integrantes
- **Entrega objetivo:** 7 de enero de 2027 (defensa: 8 de enero de 2027)
- **Tecnologías:** Java puro (Swing / Java2D), Sockets TCP, concurrencia con hilos, sin dependencias externas.

---

## Descripción

Tres jugadores independientes se conectan en red a un laberinto dinámico compuesto por pasillos, muros indestructibles, bloques destructibles, un **Núcleo de Energía** central y tres **Zonas de Escape** individuales (`Z1`, `Z2`, `Z3`).

### Mecánicas principales
- **3 clases de héroe** con habilidad especial polimórfica y *cooldown*:
  - **Tirador:** disparo rápido perforante que atraviesa múltiples bloques destructibles.
  - **Tanque:** escudo temporal que absorbe daño y rompe bloques destructibles al contacto.
  - **Saboteador:** coloca trampas/muros artificiales en la grilla para bloquear rivales o desviar guardias.
- **Guardias de seguridad (IA en servidor):** patrullan con búsqueda de caminos (BFS / A\*), detectan jugadores por campo de visión o brillo y alternan entre `Patrullaje` y `Persecución`.
- **Cristales (física + visibilidad):**
  - El Núcleo genera fragmentos periódicamente.
  - Más cristales = mayor masa (**menor velocidad**) + mayor resplandor (**delata posición** y amplía radio de detección de la IA).
  - Al morir (HP = 0), el inventario se derrama y el jugador reaparece en **5 segundos**.
- **Consumibles / Bonus** (drop aleatorio al destruir bloques):
  - `Poción de Salud`, `Propulsor de Velocidad`, `Supercargador`, `Camuflaje`.
- **Modalidad obligatoria — Modo Extracción (Competitivo):** el primer jugador en depositar **10 cristales** en su Zona de Escape y sostenerlos durante la cuenta regresiva final gana.
- **Modalidad opcional — Modo Supervivencia (Cooperativo):** 3 jugadores cooperan para extraer **25 cristales** antes de que acabe el tiempo o caiga el Núcleo.

---

## Estructura del proyecto

```text
crystal-heist-2d-POO/
├── docs/
│   ├── ARQUITECTURA.md          # Diseño POO, SOLID, patrones, protocolo y resumen
│   └── uml/                     # Diagramas UML completos (DCU, DC, DS y Colaboración)
├── src/
│   └── com/crystalheist/
│       ├── comun/               # Contratos, modelos, excepciones propias, protocolo y config
│       │   ├── configuracion/
│       │   ├── excepciones/
│       │   ├── modelo/
│       │   └── protocolo/
│       ├── servidor/            # Servidor TCP, hilos por cliente, bucle, reglas y fábricas
│       │   ├── entidades/
│       │   ├── fabricas/
│       │   ├── modificadores/
│       │   ├── modos/
│       │   ├── nucleo/
│       │   └── red/
│       ├── ia/                  # Búsqueda de caminos (BFS/A*) y estados de los Guardias IA
│       └── cliente/             # Cliente Swing/Java2D, HUD, lobby, niebla de guerra y red
│           ├── entrada/
│           ├── interfaz/
│           └── red/
├── .gitignore
├── CONTRIBUTING.md              # Flujo de ramas GitHub, PRs y plan día por día
└── README.md
```

---

## Compilación y ejecución (próximamente)

Cuando esté implementada la primera versión jugable se documentarán aquí los comandos exactos para compilar con `javac` y ejecutar el servidor y los 3 clientes.

---

## Flujo de trabajo en equipo

Consulta [CONTRIBUTING.md](CONTRIBUTING.md) para ver la división de tareas, reglas de ramas (`main`, `dev`, `feat/*`), formato de commits y cronograma hasta el 7 de enero de 2027.
