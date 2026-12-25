# Arquitectura y Diseño POO — CRYSTAL HEIST 2D

Este documento alinea cada requisito del enunciado con los temas evaluados en el Plan de Clases de **Programación Orientada a Objetos (UCAB)**.

---

## 1. Mapeo con el Plan de Clases

| Tema del programa | Dónde se aplica en el proyecto |
|---|---|
| Abstracción y Encapsulamiento | Entidades con estado privado y métodos con invariantes (`takeDamage`, `addCrystal`, `move`). |
| Herencia y Polimorfismo | `Entity` → `MovableEntity` → `Hero` (`MarksmanHero`, `TankHero`, `SaboteurHero`) / `Guard`. |
| Clases Abstractas vs. Interfaces | Clases abstractas para estado/comportamiento compartido (`Entity`, `Hero`, `Tile`); interfaces para contratos (`Command`, `GuardState`, `GameMode`, `StatProvider`, `GameEventListener`). |
| Genéricos | `ObjectPool<T>` / `GridMap<T>` / `GameEventBus` o utilidades tipadas de mensajería y mapa. |
| Ley de Demeter / Clean Code | Separación estricta modelo / red / IA / vista; DTOs (`WorldSnapshot`) para no exponer el modelo interno del servidor al cliente. |
| Excepciones propias (Semana 6) | `InvalidProtocolMessageException`, `InvalidGameActionException`, `RoomFullException`, `InvalidMapFormatException`. |
| Concurrencia e Hilos (Semana 10) | Hilo principal de `GameLoop` (tick fijo ~30 Hz), un hilo `ClientHandler` por jugador, `BlockingQueue<PlayerCommand>` thread-safe y snapshots inmutables. |
| S.O.L.I.D. (Semanas 10–11) | Detallado en la sección 2. |
| Patrón **Factory** (Semana 12) | `HeroFactory` y `PowerUpFactory` encapsulan la creación de subclases. |
| Patrón **Singleton** (Semana 13) | `GameConfig` (constantes de balance/red) y `GameLogger` (registro central). |
| Patrón **Adapter** (Semana 13) | `SocketMessageAdapter` (traduce texto TCP ↔ `PlayerCommand` / `WorldSnapshot`) y `KeyInputAdapter` (traduce `KeyEvent` de Swing ↔ comandos). |
| Patrón **Decorator** (Semana 14) | `HeroStatDecorator` (`SpeedBoostDecorator`, `CamouflageDecorator`, `SuperchargeDecorator`, `ShieldDecorator`) para modificadores temporales. |
| Patrón **Command** (Semana 14) | `PlayerCommand` (`MoveCommand`, `ShootCommand`, `SpecialAbilityCommand`, `SelectHeroCommand`). |
| Patrón **State** (complemento IA) | `GuardState` (`PatrolState`, `ChaseState`). |

---

## 2. Principios S.O.L.I.D.

- **S (Single Responsibility):** `GameServer` solo acepta sockets; `ClientHandler` lee/escribe un cliente; `GameEngine` ejecuta ticks y reglas; `Pathfinder` solo calcula rutas; `GamePanel` solo dibuja snapshots.
- **O (Open/Closed):** agregar una nueva clase de héroe, un consumible o un `GameMode` (`SurvivalMode`) solo exige crear una nueva clase y registrarla en su fábrica/configuración, sin modificar el *game loop*.
- **L (Liskov Substitution):** cualquier subclase de `Hero` (`Tirador`, `Tanque`, `Saboteador`) o cualquier `HeroStatDecorator` puede sustituir a `Hero` / `HeroStats` sin romper el cálculo de movimiento, brillo o daño.
- **I (Interface Segregation):** interfaces pequeñas y específicas (`Moveable`, `Damageable`, `Renderable`, `GuardState`, `PlayerCommand`) en lugar de una interfaz monolítica.
- **D (Dependency Inversion):** `GameEngine` depende de las abstracciones `GameMode`, `Pathfinder` y `GameEventListener`, no de implementaciones concretas ni de Swing.

---

## 3. Protocolo Cliente-Servidor (TCP, sin librerías externas)

Mensajes delimitados por salto de línea (`\n`) con campos separados por `|`.

### Cliente → Servidor
```text
JOIN|<playerName>|<MARKSMAN|TANK|SABOTEUR>
CMD|MOVE|<UP|DOWN|LEFT|RIGHT|STOP>
CMD|SHOOT|<UP|DOWN|LEFT|RIGHT>
CMD|SPECIAL|<UP|DOWN|LEFT|RIGHT>
PING|<timestamp>
```

### Servidor → Cliente
```text
WELCOME|<playerId>|<mapWidth>|<mapHeight>|<tilesSerialized>
LOBBY|<connectedCount>/3|<playersSummary>
STATE|<tick>|<mode>|<phase>|<countdownMs>|<players>|<guards>|<crystals>|<projectiles>|<traps>|<powerUps>|<mapDiff>
EVENT|<type>|<payload>
ERROR|<codeName>|<message>
GAMEOVER|<winnerId>|<reason>
```

*(El formato exacto de serialización se centraliza únicamente en `SocketMessageAdapter` para respetar SRP y OCP).*

---

## 4. Diagrama de Clases Base (UML — evolución inicial)

```mermaid
classDiagram
    class Entity {
        <<abstract>>
        -String id
        -double x
        -double y
        -double radius
        +getId() String
        +getX() double
        +getY() double
    }

    class MovableEntity {
        <<abstract>>
        -double baseSpeed
        -Direction facing
        +move(double dt) void
    }

    class Hero {
        <<abstract>>
        -int hp
        -int maxHp
        -int carriedCrystals
        -int depositedCrystals
        -double cooldownRemaining
        +useSpecialAbility(GameEngine engine)* void
        +takeDamage(int amount) void
        +getEffectiveSpeed() double
        +getGlowRadius() double
    }

    class MarksmanHero {
        +useSpecialAbility(GameEngine engine) void
    }
    class TankHero {
        +useSpecialAbility(GameEngine engine) void
    }
    class SaboteurHero {
        +useSpecialAbility(GameEngine engine) void
    }

    class Guard {
        -GuardState state
        +updateAI(GameEngine engine, double dt) void
        +setState(GuardState state) void
    }

    class GuardState {
        <<interface>>
        +update(Guard guard, GameEngine engine, double dt) void
    }
    class PatrolState
    class ChaseState

    class PlayerCommand {
        <<interface>>
        +execute(GameEngine engine, String playerId) void
    }

    class HeroStats {
        <<interface>>
        +getSpeedMultiplier() double
        +getGlowMultiplier() double
        +getCooldownMultiplier() double
        +isShieldActive() boolean
    }
    class HeroStatDecorator {
        <<abstract>>
        #HeroStats wrapped
    }

    class GameMode {
        <<interface>>
        +evaluateVictory(GameEngine engine) GameResult
    }

    Entity <|-- MovableEntity
    MovableEntity <|-- Hero
    MovableEntity <|-- Guard
    Hero <|-- MarksmanHero
    Hero <|-- TankHero
    Hero <|-- SaboteurHero
    Guard o-- GuardState
    GuardState <|.. PatrolState
    GuardState <|.. ChaseState
    HeroStats <|.. HeroStatDecorator
    HeroStatDecorator <|-- SpeedBoostDecorator
    HeroStatDecorator <|-- CamouflageDecorator
    HeroStatDecorator <|-- SuperchargeDecorator
    HeroStatDecorator <|-- ShieldDecorator
    GameMode <|.. ExtractionMode
```

---

## 5. Flujo de una Acción en Red (Diagrama de Secuencia)

```mermaid
sequenceDiagram
    participant U as Usuario
    participant K as KeyInputAdapter
    participant C as ClientConnection
    participant S as ClientHandler (Servidor)
    participant A as SocketMessageAdapter
    participant Q as CommandQueue
    participant E as GameEngine (GameLoop)

    U->>K: Presiona tecla (ej. Espacio)
    K->>C: SpecialAbilityCommand
    C->>S: "CMD|SPECIAL|RIGHT\n"
    S->>A: parse("CMD|SPECIAL|RIGHT")
    A-->>S: SpecialAbilityCommand
    S->>Q: offer(command)
    E->>Q: pollAll() en cada tick
    E->>E: command.execute(engine, playerId)
    E-->>S: WorldSnapshot actualizado
    S-->>C: "STATE|...\n"
    C-->>U: Repinta GamePanel (Swing)
```
