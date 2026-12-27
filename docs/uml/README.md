# Diagramas UML — CRYSTAL HEIST 2D

Documentación de modelado UML correspondiente a la **Unidad Temática V** del Plan de Clases de Programación Orientada a Objetos (UCAB — Prof. Jannelly Bello), alineada **1:1** con la arquitectura y el código Java del proyecto.

---

## Índice de diagramas

| # | Diagrama | Archivo | Qué modela |
|---|---|---|---|
| 1 | **Casos de Uso (DCU)** | [01-casos-de-uso.md](01-casos-de-uso.md) | Actores, objetivos del sistema, relaciones `«include»` y `«extend»`, e índice de especificaciones. |
| 2 | **Clases (DC)** | [02-diagrama-clases.md](02-diagrama-clases.md) | Visibilidad, atributos, métodos, herencia, realización, asociación, agregación, composición, dependencia, cardinalidad y patrones de diseño (`Singleton`, `Factory`, `Adapter`, `Decorator`, `Command`, `State`). |
| 3 | **Secuencia (DS)** | [03-diagrama-secuencia.md](03-diagrama-secuencia.md) | Flujos temporales: inicio de partida (3 jugadores), ejecución de habilidad en red y eliminación/reaparición (5 s). |
| 4 | **Colaboración / Comunicación** | [04-diagrama-colaboracion.md](04-diagrama-colaboracion.md) | Interacción estructural entre objetos con mensajes numerados para comandos de red y transición de IA (`Patrullaje` → `Persecución`). |

---

## Cómo visualizar y exportar a imagen / PDF

- **En GitHub:** todos los archivos se renderizan automáticamente al abrirlos desde el navegador.
- **Para el informe / defensa (PNG o SVG):** puedes pegar cualquier bloque `mermaid` en [mermaid.live](https://mermaid.live/) y exportarlo como **PNG de alta resolución** o **SVG**, o abrirlo en VS Code con una extensión de vista previa de Mermaid.
- **Mantenimiento:** cada vez que se modifique una clase o relación importante en Java, actualizar el archivo UML correspondiente dentro de un Pull Request (`docs/uml-...`).
