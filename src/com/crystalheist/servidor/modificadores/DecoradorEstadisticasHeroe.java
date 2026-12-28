package com.crystalheist.servidor.modificadores;

/**
 * Decorador base: envuelve unas estadisticas y las deja pasar sin cambios.
 * Cada decorador concreto modifica solo el valor que le corresponde.
 */
public abstract class DecoradorEstadisticasHeroe implements EstadisticasHeroe {

    private EstadisticasHeroe envuelto;
    private double tiempoRestante;

    protected DecoradorEstadisticasHeroe(EstadisticasHeroe envuelto, double duracionSeg) {
        this.envuelto = (envuelto != null) ? envuelto : new EstadisticasBase();
        this.tiempoRestante = Math.max(0.0, duracionSeg);
    }

    public boolean haExpirado() {
        return tiempoRestante <= 0.0;
    }

    public double getTiempoRestante() {
        return tiempoRestante;
    }

    @Override
    public double getMultiplicadorVelocidad() {
        return envuelto.getMultiplicadorVelocidad();
    }

    @Override
    public double getMultiplicadorBrillo() {
        return envuelto.getMultiplicadorBrillo();
    }

    @Override
    public double getMultiplicadorEnfriamiento() {
        return envuelto.getMultiplicadorEnfriamiento();
    }

    @Override
    public boolean tieneEscudoActivo() {
        return envuelto.tieneEscudoActivo();
    }

    @Override
    public void actualizar(double dt) {
        if (dt > 0.0) {
            tiempoRestante = Math.max(0.0, tiempoRestante - dt);
        }
        envuelto.actualizar(dt);
    }

    @Override
    public EstadisticasHeroe desenvolverExpirados() {
        envuelto = envuelto.desenvolverExpirados();
        if (haExpirado()) {
            return envuelto;
        }
        return this;
    }
}
