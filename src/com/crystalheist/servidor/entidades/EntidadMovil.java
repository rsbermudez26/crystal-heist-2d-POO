package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.servidor.nucleo.MapaLaberinto;

/**
 * Entidad que puede desplazarse por el laberinto sin atravesar los muros.
 */
public abstract class EntidadMovil extends Entidad {

    private static final double DISTANCIA_MAXIMA_SUBPASO = 0.20;

    private final double velocidadBase;
    private Direccion orientacion;

    protected EntidadMovil(String id, double x, double y, double radio, double velocidadBase) {
        super(id, x, y, radio);
        this.velocidadBase = velocidadBase;
        this.orientacion = Direccion.ABAJO;
    }

    public double getVelocidadBase() {
        return velocidadBase;
    }

    public Direccion getOrientacion() {
        return orientacion;
    }

    public void setOrientacion(Direccion orientacion) {
        if (orientacion != null && orientacion.estaEnMovimiento()) {
            this.orientacion = orientacion;
        }
    }

    /**
     * Desplaza la entidad en la direccion indicada hasta donde el mapa lo permita.
     * Los recorridos largos se hacen por tramos para no saltar por encima de un muro.
     *
     * @return true si logro avanzar aunque sea un tramo, false si no habia movimiento o un muro lo impidio.
     */
    public boolean mover(Direccion direccion, double velocidadEfectiva, double dt, MapaLaberinto mapa) {
        if (direccion == null || !direccion.estaEnMovimiento() || dt <= 0.0) {
            return false;
        }
        setOrientacion(direccion);

        int subpasos = Math.max(1, (int) Math.ceil(velocidadEfectiva * dt / DISTANCIA_MAXIMA_SUBPASO));
        double subDt = dt / subpasos;
        // Las direcciones no son diagonales: solo uno de los dos pasos es distinto de cero.
        double pasoX = direccion.getDx() * velocidadEfectiva * subDt;
        double pasoY = direccion.getDy() * velocidadEfectiva * subDt;

        boolean avanzo = false;
        for (int i = 0; i < subpasos; i++) {
            double nuevoX = getX() + pasoX;
            double nuevoY = getY() + pasoY;
            if (!posicionValida(nuevoX, nuevoY, mapa)) {
                return avanzo;
            }
            setX(nuevoX);
            setY(nuevoY);
            avanzo = true;
        }
        return avanzo;
    }

    /**
     * Revisa todas las celdas que tocaria la entidad si estuviera centrada en (cx, cy).
     */
    protected boolean posicionValida(double cx, double cy, MapaLaberinto mapa) {
        double r = getRadio();
        int colMin = (int) Math.floor(cx - r);
        int colMax = (int) Math.floor(cx + r);
        int filaMin = (int) Math.floor(cy - r);
        int filaMax = (int) Math.floor(cy + r);

        for (int f = filaMin; f <= filaMax; f++) {
            for (int c = colMin; c <= colMax; c++) {
                if (!mapa.esTransitable(f, c)) {
                    return false;
                }
            }
        }
        return true;
    }
}
