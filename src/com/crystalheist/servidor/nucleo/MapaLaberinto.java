package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.excepciones.ExcepcionMapaInvalido;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.comun.modelo.TipoCelda;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Laberinto de la partida. Guarda el tipo de cada celda, que puede cambiar
 * cuando se rompe un bloque o se levanta un muro.
 */
public class MapaLaberinto {

    // # muro, B bloque destructible, . pasillo, C Nucleo y 1, 2, 3 las Zonas de Escape
    private static final String[] PLANTILLA_POR_DEFECTO = {
        "#####################",
        "#.........1.........#",
        "#.###.###...###.###.#",
        "#.#B..B...B...B..B#.#",
        "#.#.#.###.#.###.#.#.#",
        "#...B..B.....B..B...#",
        "###.#.#.BB.BB.#.#.###",
        "#2..B...B.C.B...B..3#",
        "###.#.#.BB.BB.#.#.###",
        "#...B..B.....B..B...#",
        "#.#.#.###.#.###.#.#.#",
        "#.#B..B...B...B..B#.#",
        "#.###.###...###.###.#",
        "#...................#",
        "#####################"
    };

    private final int filas;
    private final int columnas;
    private final TipoCelda[][] celdas;
    private final PosicionGrilla posicionNucleo;
    private final PosicionGrilla[] zonasEscape;
    private final PosicionGrilla[] puntosInicio;
    private final List<PosicionGrilla> puntosPatrulla;

    /**
     * Arma el mapa a partir de una plantilla de texto, con una letra por celda.
     *
     * @throws ExcepcionMapaInvalido si la plantilla tiene letras desconocidas, filas desiguales, el borde
     *                               abierto, un punto de inicio tapado, o si falta o se repite el Nucleo
     *                               o una Zona de Escape.
     */
    public MapaLaberinto(String[] plantilla) throws ExcepcionMapaInvalido {
        if (plantilla == null || plantilla.length == 0 || plantilla[0] == null || plantilla[0].isEmpty()) {
            throw new ExcepcionMapaInvalido("La plantilla del laberinto no puede estar vacia.");
        }

        this.filas = plantilla.length;
        this.columnas = plantilla[0].length();
        this.celdas = new TipoCelda[filas][columnas];
        this.zonasEscape = new PosicionGrilla[3];
        this.puntosInicio = new PosicionGrilla[3];
        PosicionGrilla nucleoEncontrado = null;

        for (int f = 0; f < filas; f++) {
            String linea = plantilla[f];
            if (linea == null || linea.length() != columnas) {
                throw new ExcepcionMapaInvalido("Todas las filas del mapa deben tener igual longitud. Fila: " + f);
            }
            for (int c = 0; c < columnas; c++) {
                char codigo = linea.charAt(c);
                if (!TipoCelda.esCodigoValido(codigo)) {
                    throw new ExcepcionMapaInvalido("Caracter desconocido '" + codigo + "' en (" + f + "," + c + ").");
                }
                TipoCelda tipo = TipoCelda.desdeCodigo(codigo);
                celdas[f][c] = tipo;
                if (tipo == TipoCelda.NUCLEO_ENERGIA) {
                    if (nucleoEncontrado != null) {
                        throw new ExcepcionMapaInvalido("El mapa solo puede tener un Nucleo de Energia (C).");
                    }
                    nucleoEncontrado = new PosicionGrilla(f, c);
                } else if (tipo.esZonaEscape()) {
                    int idx = tipo.getIndicePropietarioEscape();
                    if (zonasEscape[idx] != null) {
                        throw new ExcepcionMapaInvalido("La Zona de Escape #" + (idx + 1) + " esta repetida.");
                    }
                    zonasEscape[idx] = new PosicionGrilla(f, c);
                }
            }
        }

        this.posicionNucleo = nucleoEncontrado;
        validar();

        this.puntosInicio[0] = new PosicionGrilla(zonasEscape[0].getFila() + 1, zonasEscape[0].getColumna());
        this.puntosInicio[1] = new PosicionGrilla(zonasEscape[1].getFila(), zonasEscape[1].getColumna() + 1);
        this.puntosInicio[2] = new PosicionGrilla(zonasEscape[2].getFila(), zonasEscape[2].getColumna() - 1);
        validarPuntosInicio();

        this.puntosPatrulla = construirPuntosPatrulla();
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public PosicionGrilla getPosicionNucleo() {
        return posicionNucleo;
    }

    public PosicionGrilla getZonaEscape(int indiceJugador) {
        if (indiceJugador < 0 || indiceJugador >= zonasEscape.length) {
            throw new IllegalArgumentException("Indice de jugador fuera de rango: " + indiceJugador);
        }
        return zonasEscape[indiceJugador];
    }

    public PosicionGrilla getPuntoInicio(int indiceJugador) {
        if (indiceJugador < 0 || indiceJugador >= puntosInicio.length) {
            throw new IllegalArgumentException("Indice de jugador fuera de rango: " + indiceJugador);
        }
        return puntosInicio[indiceJugador];
    }

    public PosicionGrilla[] getZonasEscape() {
        return Arrays.copyOf(zonasEscape, zonasEscape.length);
    }

    public List<PosicionGrilla> getPuntosPatrulla() {
        return puntosPatrulla;
    }

    /**
     * @return el mapa de 21x15 basado en el dibujo del enunciado.
     */
    public static MapaLaberinto crearMapaPorDefecto() {
        try {
            return new MapaLaberinto(PLANTILLA_POR_DEFECTO);
        } catch (ExcepcionMapaInvalido e) {
            throw new IllegalStateException("La plantilla por defecto es invalida: " + e.getMessage(), e);
        }
    }

    /**
     * Comprueba que el mapa tenga el tamano minimo, un Nucleo, las tres Zonas de Escape
     * y el borde cerrado con muros.
     */
    public void validar() throws ExcepcionMapaInvalido {
        if (filas < 7 || columnas < 7) {
            throw new ExcepcionMapaInvalido("Dimensiones minimas del mapa: 7x7.");
        }
        if (posicionNucleo == null) {
            throw new ExcepcionMapaInvalido("El mapa debe contener un Nucleo de Energia (C).");
        }
        for (int i = 0; i < zonasEscape.length; i++) {
            if (zonasEscape[i] == null) {
                throw new ExcepcionMapaInvalido("Falta la Zona de Escape #" + (i + 1) + ".");
            }
        }
        validarBorde();
    }

    private void validarBorde() throws ExcepcionMapaInvalido {
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                boolean esBorde = f == 0 || f == filas - 1 || c == 0 || c == columnas - 1;
                if (esBorde && celdas[f][c] != TipoCelda.MURO_INDESTRUCTIBLE) {
                    throw new ExcepcionMapaInvalido("El borde del mapa debe ser de muros (#). Revisa (" + f + "," + c + ").");
                }
            }
        }
    }

    private void validarPuntosInicio() throws ExcepcionMapaInvalido {
        for (int i = 0; i < puntosInicio.length; i++) {
            // esTransitable tambien descarta las posiciones fuera del mapa.
            if (!esTransitable(puntosInicio[i])) {
                throw new ExcepcionMapaInvalido(
                        "El punto de inicio #" + (i + 1) + " esta bloqueado en " + puntosInicio[i] + ".");
            }
        }
    }

    private List<PosicionGrilla> construirPuntosPatrulla() {
        List<PosicionGrilla> puntos = new ArrayList<>();
        PosicionGrilla[] candidatos = {
            new PosicionGrilla(1, 1),
            new PosicionGrilla(1, columnas - 2),
            new PosicionGrilla(filas - 2, columnas - 2),
            new PosicionGrilla(filas - 2, 1),
            new PosicionGrilla(5, columnas / 2),
            new PosicionGrilla(filas - 6, columnas / 2)
        };
        for (PosicionGrilla pos : candidatos) {
            if (esTransitable(pos.getFila(), pos.getColumna())) {
                puntos.add(pos);
            }
        }
        return Collections.unmodifiableList(puntos);
    }

    public boolean estaDentro(int fila, int columna) {
        return fila >= 0 && fila < filas && columna >= 0 && columna < columnas;
    }

    public TipoCelda getCelda(int fila, int columna) {
        if (!estaDentro(fila, columna)) {
            return TipoCelda.MURO_INDESTRUCTIBLE;
        }
        return celdas[fila][columna];
    }

    public void setCelda(int fila, int columna, TipoCelda tipo) {
        if (estaDentro(fila, columna) && tipo != null) {
            celdas[fila][columna] = tipo;
        }
    }

    public boolean esTransitable(int fila, int columna) {
        return estaDentro(fila, columna) && !celdas[fila][columna].esSolida();
    }

    public boolean esTransitable(PosicionGrilla pos) {
        return pos != null && esTransitable(pos.getFila(), pos.getColumna());
    }

    /**
     * Convierte un bloque destructible en pasillo.
     *
     * @return true si habia un bloque que romper.
     */
    public boolean destruirBloque(int fila, int columna) {
        if (!estaDentro(fila, columna)) {
            return false;
        }
        if (celdas[fila][columna].esDestructible()) {
            celdas[fila][columna] = TipoCelda.PASILLO;
            return true;
        }
        return false;
    }

    /**
     * Levanta un muro del Saboteador, solo sobre un pasillo.
     *
     * @return true si se pudo colocar.
     */
    public boolean colocarMuroArtificial(PosicionGrilla pos) {
        if (pos == null || !estaDentro(pos.getFila(), pos.getColumna())) {
            return false;
        }
        if (celdas[pos.getFila()][pos.getColumna()] == TipoCelda.PASILLO) {
            celdas[pos.getFila()][pos.getColumna()] = TipoCelda.MURO_ARTIFICIAL;
            return true;
        }
        return false;
    }

    /**
     * @return las celdas vecinas por las que se puede caminar.
     */
    public List<PosicionGrilla> obtenerCeldasAdyacentesLibres(PosicionGrilla origen) {
        List<PosicionGrilla> libres = new ArrayList<>();
        Direccion[] dirs = {Direccion.ARRIBA, Direccion.ABAJO, Direccion.IZQUIERDA, Direccion.DERECHA};
        for (Direccion d : dirs) {
            PosicionGrilla vecina = origen.desplazar(d);
            if (esTransitable(vecina)) {
                libres.add(vecina);
            }
        }
        return libres;
    }

    /**
     * @return el codigo de todas las celdas en una sola linea, fila por fila.
     */
    public String serializarCeldas() {
        StringBuilder sb = new StringBuilder(filas * columnas);
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                sb.append(celdas[f][c].getCodigo());
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                sb.append(celdas[f][c].getCodigo());
            }
            if (f < filas - 1) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }
}
