# Guía de Colaboración y Plan en GitHub

Este repositorio refleja el trabajo progresivo y equilibrado de **ambos integrantes** hasta la entrega del **7 de enero de 2027**.

---

## 1. Ramas

- **`main`**: solo versiones estables que compilan y corren. No se hacen commits directos después del commit inicial.
- **`dev`**: rama principal de integración. Aquí se mezclan los avances mediante Pull Requests.
- **`feat/<nombre>`**: una rama por funcionalidad (ej. `feat/comun-base`, `feat/nucleo-mapa`, `feat/ia-guardias`, `feat/interfaz-swing`).
- **`fix/<nombre>`**: corrección puntual de errores.
- **`docs/<nombre>`**: diagramas UML, README o manual técnico.

### Ciclo diario de trabajo (GitHub Desktop)
1. Cambia a la rama **`dev`** y pulsa **Fetch origin / Pull**.
2. Crea una nueva rama (`Branch → New Branch...`) partiendo de `dev`, por ejemplo `feat/comun-base`.
3. Trabaja y haz **commits pequeños y frecuentes** con mensajes claros.
4. Pulsa **Publish branch / Push origin**.
5. En GitHub.com, abre un **Pull Request** de tu rama hacia **`dev`**.
6. El otro integrante revisa brevemente y hace **Merge pull request**.

---

## 2. Convención de commits

```text
feat: agrega configuracion Singleton, excepciones propias y modelos base
fix: corrige derrame de cristales cuando el jugador reaparece
refactor: extrae creacion de heroes a FabricaHeroes
docs: actualiza diagrama de clases UML con Decorator
test: agrega prueba de pathfinding BFS con muros artificiales
```

---

## 3. División equilibrada (ajustar nombres)

### Integrante A — Servidor, Lógica y Red *(por asignar)*
- `servidor/nucleo`: mapa/laberinto, colisiones, Núcleo de Energía, generación y derrame de cristales, física masa/velocidad.
- `servidor/entidades` + `servidor/fabricas`: jerarquía de `Heroe` (`Tirador`, `Tanque`, `Saboteador`), proyectiles, trampas, `FabricaHeroes`, `FabricaConsumibles`.
- `servidor/red` + `comun/protocolo`: `ServidorJuego`, hilos por cliente, bucle concurrente, `ComandoJugador` (`Mover`, `Disparar`, `HabilidadEspecial`), `AdaptadorMensajesSocket`.
- `servidor/modos`: `ModoJuego` y `ModoExtraccion` (10 cristales + cuenta regresiva).
- `comun/excepciones`: excepciones propias del dominio y protocolo.

### Integrante B — IA, Modificadores y Cliente 2D *(por asignar)*
- `ia/`: pathfinding BFS / A\* en grilla dinámica, detección por campo de visión y brillo, patrón `State` (`EstadoPatrullaje` ↔ `EstadoPersecucion`).
- `servidor/modificadores`: patrón `Decorator` para consumibles/modificadores (`DecoradorVelocidad`, `DecoradorCamuflaje`, `DecoradorSupercarga`, `DecoradorEscudo`).
- `comun/configuracion`: patrón `Singleton` (`ConfiguracionJuego`, `RegistroJuego`).
- `cliente/`: lobby de selección de héroe, cliente TCP, renderizado Swing/Java2D, barras HP, cooldowns, resplandor/niebla de guerra, `AdaptadorTeclado`.

### Compartido
- Diagramas UML (`Casos de Uso`, `Clases`, `Secuencia`, `Colaboración`).
- Pruebas reales con 3 clientes simultáneos.
- Manual técnico y guion de defensa.

---

## 4. Cronograma (25 dic 2026 → 7 ene 2027)

| Fecha | Hito | Integrante A | Integrante B |
|---|---|---|---|
| **25 dic** | Setup y contratos | Repo, ramas `main`/`dev`, esqueleto y capa `comun` | Revisión de contratos, UML base, Issues |
| **26 dic** | Modelos y config | `comun/modelo`, `comun/excepciones`, mapa base | `ConfiguracionJuego` / `RegistroJuego` (`Singleton`), diseño visual |
| **27 dic** | Núcleo y Pathfinding | Colisiones, Núcleo, cristales, masa/brillo | BFS / A\* + pruebas en mapa de consola |
| **28 dic** | Héroes e IA | `Heroe`, `Tirador`, `Tanque`, `Saboteador` + `Factory` | Guardias IA + patrón `State` (`Patrullaje`/`Persecución`) |
| **29 dic** | Reglas y Bonus | HP, daño, muerte/respawn 5 s, `ModoExtraccion` | Consumibles + patrón `Decorator` |
| **30 dic** | Red básica | `ServidorJuego`, hilos por cliente, bucle del servidor | `ConexionCliente`, `Adapter` de protocolo |
| **31 dic** | Comandos en red | `Command` (`Mover`/`Disparar`/`Especial`), broadcast | Ventana Swing base + lobby de selección |
| **1–2 ene** | Render 2D completo | Integración IA + modificadores en servidor | Laberinto top-down, avatares, proyectiles, cristales |
| **3 ene** | UX y visibilidad | Sincronización de cuenta regresiva y victoria | Niebla de guerra, brillo, barras HP, HUD, cooldowns |
| **4 ene** | Pruebas 3 clientes | Concurrencia, casos borde y correcciones | Ajustes visuales, controles y feedback en pantalla |
| **5 ene** | Pulido / Opcional | Correcciones finales *(o `ModoSupervivencia`)* | Correcciones finales *(o UI de `ModoSupervivencia`)* |
| **6 ene** | Docs y UML final | Manual técnico + diagrama de secuencia/colaboración | Diagrama de clases final 1:1 + casos de uso |
| **7 ene** | Congelamiento | Merge final `dev → main`, tag `v1.0`, ensayo defensa | README final, comandos de ejecución, ensayo defensa |
