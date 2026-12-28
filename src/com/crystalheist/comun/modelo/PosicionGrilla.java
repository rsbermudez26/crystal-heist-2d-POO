package com.crystalheist.comun.modelo;

import java.util.Objects;

/**
 * Celda del mapa identificada por su fila y su columna. No cambia una vez creada.
 */
public final class PosicionGrilla {

    private final int fila;
    private final int columna;

    public PosicionGrilla() {
        this(0, 0);
    }

    public PosicionGrilla(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    /**
     * @return la celda vecina en la direccion dada.
     */
    public PosicionGrilla desplazar(Direccion direccion) {
        return new PosicionGrilla(fila + direccion.getDy(), columna + direccion.getDx());
    }

    /**
     * @return cantidad de celdas entre ambas posiciones, sin contar diagonales.
     */
    public int distanciaManhattan(PosicionGrilla otra) {
        return Math.abs(this.fila - otra.fila) + Math.abs(this.columna - otra.columna);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof PosicionGrilla)) {
            return false;
        }
        PosicionGrilla otra = (PosicionGrilla) obj;
        return fila == otra.fila && columna == otra.columna;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fila, columna);
    }

    @Override
    public String toString() {
        return "(" + fila + "," + columna + ")";
    }
}
