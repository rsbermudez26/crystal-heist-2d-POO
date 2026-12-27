package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.servidor.nucleo.MapaLaberinto;

/**
 * Clase abstracta para entidades con capacidad de desplazamiento bidireccional
 * y deteccion de colisiones suaves contra las celdas solidas del mapa.
 */
public abstract class EntidadMovil extends Entidad {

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

    public void mover(Direccion direccion, double velocidadEfectiva, double dt, MapaLaberinto mapa) {
        if (direccion == null || !direccion.estaEnMovimiento() || dt <= 0.0) {
            return;
        }
        setOrientacion(direccion);

        double pasoX = direccion.getDx() * velocidadEfectiva * dt;
        double pasoY = direccion.getDy() * velocidadEfectiva * dt;

        double nuevoX = getX() + pasoX;
        if (posicionValida(nuevoX, getY(), mapa)) {
            setX(nuevoX);
        }

        double nuevoY = getY() + pasoY;
        if (posicionValida(getX(), nuevoY, mapa)) {
            setY(nuevoY);
        }
    }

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
