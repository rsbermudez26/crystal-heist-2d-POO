package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.modelo.Direccion;

/**
 * Disparo de un heroe. El perforante puede romper varios bloques antes de desaparecer.
 */
public class Proyectil extends Entidad {

    private static final double RADIO_PROYECTIL = 0.14;

    private final String idPropietario;
    private final Direccion direccion;
    private final double velocidad;
    private final int danio;
    private final boolean perforante;
    private int bloquesRestantes;

    public Proyectil() {
        this("", "", 0.0, 0.0, Direccion.NINGUNA, 0.0, 0, false, 1);
    }

    public Proyectil(
            String id,
            String idPropietario,
            double x,
            double y,
            Direccion direccion,
            double velocidad,
            int danio,
            boolean perforante,
            int bloquesRestantes) {
        super(id, x, y, RADIO_PROYECTIL);
        this.idPropietario = idPropietario;
        this.direccion = direccion;
        this.velocidad = velocidad;
        this.danio = danio;
        this.perforante = perforante;
        this.bloquesRestantes = Math.max(1, bloquesRestantes);
    }

    public String getIdPropietario() {
        return idPropietario;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public double getVelocidad() {
        return velocidad;
    }

    public int getDanio() {
        return danio;
    }

    public boolean esPerforante() {
        return perforante;
    }

    public int getBloquesRestantes() {
        return bloquesRestantes;
    }

    /**
     * Avanza en linea recta segun su velocidad.
     *
     * @param dt segundos transcurridos.
     */
    public void actualizar(double dt) {
        if (!estaActiva() || dt <= 0.0) {
            return;
        }
        setX(getX() + direccion.getDx() * velocidad * dt);
        setY(getY() + direccion.getDy() * velocidad * dt);
    }

    /**
     * Cuenta un bloque roto y desactiva el proyectil cuando ya no puede romper mas.
     */
    public void registrarBloqueDestruido() {
        bloquesRestantes--;
        if (bloquesRestantes <= 0) {
            setActiva(false);
        }
    }
}
