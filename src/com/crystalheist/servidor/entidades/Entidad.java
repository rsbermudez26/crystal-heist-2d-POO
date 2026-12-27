package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.modelo.PosicionGrilla;

/**
 * Clase abstracta raiz para toda entidad ubicada dentro del laberinto.
 * Las coordenadas (x, y) se expresan en unidades de celda (el centro de la celda
 * (fila, columna) se ubica en (columna + 0.5, fila + 0.5)).
 */
public abstract class Entidad {

    private final String id;
    private double x;
    private double y;
    private final double radio;
    private boolean activa;

    protected Entidad(String id, double x, double y, double radio) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.radio = radio;
        this.activa = true;
    }

    public String getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getRadio() {
        return radio;
    }

    public boolean estaActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public PosicionGrilla getCeldaActual() {
        return new PosicionGrilla((int) Math.floor(y), (int) Math.floor(x));
    }

    public double distanciaA(Entidad otra) {
        double dx = this.x - otra.x;
        double dy = this.y - otra.y;
        return Math.hypot(dx, dy);
    }

    public boolean colisionaCon(Entidad otra) {
        if (otra == null || !this.activa || !otra.activa) {
            return false;
        }
        return distanciaA(otra) <= (this.radio + otra.radio);
    }
}
