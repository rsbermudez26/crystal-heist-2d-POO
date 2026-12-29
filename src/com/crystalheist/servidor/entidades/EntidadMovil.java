package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.nucleo.MapaLaberinto;

/**
 * Entidad que puede desplazarse por el laberinto sin atravesar los muros.
 */
public abstract class EntidadMovil extends Entidad {

    private static final double DISTANCIA_MAXIMA_SUBPASO = 0.20;
    private static final double TOLERANCIA_GIRO = 0.35;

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
     * Los recorridos largos se hacen por tramos para no saltar por encima de un muro. Si al girar
     * una esquina le corta el paso por poco, se acomoda hacia el centro del pasillo.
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
            if (posicionValida(nuevoX, nuevoY, mapa)) {
                setX(nuevoX);
                setY(nuevoY);
            } else if (!acomodarEnPasillo(direccion, velocidadEfectiva * subDt, mapa)) {
                return avanzo;
            }
            avanzo = true;
        }
        return avanzo;
    }

    /**
     * Desliza la entidad hacia el centro de su celda, de lado respecto a la direccion pedida.
     * Solo ayuda si la celda de enfrente esta libre y el desvio es pequeno.
     *
     * @return true si se movio.
     */
    private boolean acomodarEnPasillo(Direccion direccion, double paso, MapaLaberinto mapa) {
        PosicionGrilla celda = getCeldaActual();
        if (!mapa.esTransitable(celda.desplazar(direccion))) {
            return false;
        }
        boolean avanceVertical = direccion.getDx() == 0;
        double desvio = avanceVertical
                ? celda.getColumna() + 0.5 - getX()
                : celda.getFila() + 0.5 - getY();
        if (desvio == 0.0 || Math.abs(desvio) > TOLERANCIA_GIRO) {
            return false;
        }
        double ajuste = Math.signum(desvio) * Math.min(paso, Math.abs(desvio));
        double nuevoX = avanceVertical ? getX() + ajuste : getX();
        double nuevoY = avanceVertical ? getY() : getY() + ajuste;
        if (!posicionValida(nuevoX, nuevoY, mapa)) {
            return false;
        }
        setX(nuevoX);
        setY(nuevoY);
        return true;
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
