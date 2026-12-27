package com.crystalheist.servidor.modificadores;

/**
 * Clase abstracta base del patron Decorator para modificadores temporales de heroe.
 */
public abstract class DecoradorEstadisticasHeroe implements EstadisticasHeroe {

    protected EstadisticasHeroe envuelto;
    protected double tiempoRestante;

    protected DecoradorEstadisticasHeroe(EstadisticasHeroe envuelto, double duracionSeg) {
        this.envuelto = (envuelto != null) ? envuelto : EstadisticasBase.INSTANCIA;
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
