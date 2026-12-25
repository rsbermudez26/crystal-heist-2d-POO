# Guía de Colaboración y Plan en GitHub

Este repositorio refleja el trabajo progresivo y equilibrado de **ambos integrantes** hasta la entrega del **7 de enero de 2027**.

---

## 1. Ramas

- **`main`**: solo versiones estables que compilan y corren. No se hacen commits directos después del commit inicial.
- **`dev`**: rama principal de integración. Aquí se mezclan las features mediante Pull Requests.
- **`feat/<nombre>`**: una rama por funcionalidad (ej. `feat/core-map`, `feat/ia-guardias`, `feat/ui-swing`).
- **`fix/<nombre>`**: corrección puntual de errores.
- **`docs/<nombre>`**: diagramas UML, README o manual técnico.

### Ciclo diario de trabajo (GitHub Desktop)
1. Cambia a la rama **`dev`** y pulsa **Fetch origin / Pull**.
2. Crea una nueva rama (`Branch → New Branch...`) partiendo de `dev`, por ejemplo `feat/core-map`.
3. Trabaja y haz **commits pequeños y frecuentes** con mensajes claros.
4. Pulsa **Publish branch / Push origin**.
5. En GitHub.com, abre un **Pull Request** de tu rama hacia **`dev`**.
6. El otro integrante revisa brevemente y hace **Merge pull request**.

---

## 2. Convención de commits (Conventional Commits)

```text
feat: agrega generacion periodica de cristales en el Nucleo
fix: corrige derrame de cristales cuando el jugador reaparece
refactor: extrae creacion de heroes a HeroFactory
docs: actualiza diagrama de clases UML con Decorator
test: agrega prueba de pathfinding BFS con muros artificiales
```

---

## 3. División equilibrada (ajustar nombres)

### Integrante A — Servidor, Core y Red *(por asignar)*
- `server/core`: mapa/laberinto, colisiones, Núcleo de Energía, generación y derrame de cristales, física masa/velocidad.
- `server/entities` + `server/factory`: jerarquía de `Hero` (`Tirador`, `Tanque`, `Saboteador`), proyectiles, trampas, `HeroFactory`, `PowerUpFactory`.
- `server/net` + `common/protocol`: `GameServer`, hilos por cliente, *game loop* concurrente, `Command` (`Move`, `Shoot`, `UseSpecial`), `SocketMessageAdapter`.
- `server/modes`: `GameMode` y `ExtractionMode` (10 cristales + cuenta regresiva).
- `common/exceptions`: excepciones propias del dominio y protocolo.

### Integrante B — IA, Modificadores y Cliente 2D *(por asignar)*
- `ai/`: pathfinding BFS / A\* en grilla dinámica, detección por campo de visión y brillo, patrón `State` (`PatrolState` ↔ `ChaseState`).
- `server/modifiers`: patrón `Decorator` para consumibles/modificadores (`SpeedBoost`, `Camouflage`, `Supercharge`, `Shield`).
- `common/config`: patrón `Singleton` (`GameConfig`, `GameLogger`).
- `client/`: lobby de selección de héroe, cliente TCP, renderizado Swing/Java2D, barras HP, cooldowns, resplandor/niebla de guerra, `KeyInputAdapter`.

### Compartido
- Diagramas UML (`Casos de Uso`, `Clases`, `Secuencia`, `Colaboración`).
- Pruebas reales con 3 clientes simultáneos.
- Manual técnico y guion de defensa.

---

## 4. Cronograma (25 dic 2026 → 7 ene 2027)

| Fecha | Hito | Integrante A | Integrante B |
|---|---|---|---|
| **25 dic** | Setup y contratos | Repo, ramas `main`/`dev`, esqueleto, contrato de mensajes | Revisión de contratos, UML base, Issues |
| **26 dic** | Modelos y config | `common/model`, `common/exceptions`, mapa base | `GameConfig` / `GameLogger` (`Singleton`), diseño visual |
| **27 dic** | Core y Pathfinding | Colisiones, Núcleo, cristales, masa/brillo | BFS / A\* + pruebas en mapa de consola |
| **28 dic** | Héroes e IA | `Hero`, `Tirador`, `Tanque`, `Saboteador` + `Factory` | Guardias IA + patrón `State` (`Patrullaje`/`Persecución`) |
| **29 dic** | Reglas y Bonus | HP, daño, muerte/respawn 5 s, `ExtractionMode` | Consumibles + patrón `Decorator` |
| **30 dic** | Red básica | `GameServer`, hilos por cliente, *game loop* | `ClientConnection`, `Adapter` de protocolo |
| **31 dic** | Comandos en red | `Command` (`Move`/`Shoot`/`Special`), broadcast estado | Ventana Swing base + lobby de selección |
| **1–2 ene** | Render 2D completo | Integración IA + modificadores en servidor | Laberinto top-down, avatares, proyectiles, cristales |
| **3 ene** | UX y visibilidad | Sincronización de cuenta regresiva y victoria | Niebla de guerra, brillo, barras HP, HUD, cooldowns |
| **4 ene** | Pruebas 3 clientes | Stress/concurrencia, edge cases y fixes | Fixes visuales, controles y feedback en pantalla |
| **5 ene** | Pulido / Opcional | Bugfix final *(o `SurvivalMode` si todo está estable)* | Bugfix final *(o UI de `SurvivalMode`)* |
| **6 ene** | Docs y UML final | Manual técnico + diagrama de secuencia/colaboración | Diagrama de clases final 1:1 + casos de uso |
| **7 ene** | Congelamiento | Merge final `dev → main`, tag `v1.0`, ensayo de defensa | README final, comandos de ejecución, ensayo de defensa |
