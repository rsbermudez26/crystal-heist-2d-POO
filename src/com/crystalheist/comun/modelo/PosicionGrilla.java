package com.crystalheist.comun.modelo;

import java.util.Objects;

/**
 * Objeto de valor inmutable que representa una coordenada (fila, columna) en la grilla.
 */
public final class PosicionGrilla {

    private final int fila;
    private final int columna;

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

    public PosicionGrilla desplazar(Direccion direccion) {
        return new PosicionGrilla(fila + direccion.getDy(), columna + direccion.getDx());
    }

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
