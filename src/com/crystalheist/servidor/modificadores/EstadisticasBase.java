package com.crystalheist.servidor.modificadores;

/**
 * Estadisticas normales de un heroe, sin ningun modificador.
 */
public class EstadisticasBase implements EstadisticasHeroe {

    @Override
    public double getMultiplicadorVelocidad() {
        return 1.0;
    }

    @Override
    public double getMultiplicadorBrillo() {
        return 1.0;
    }

    @Override
    public double getMultiplicadorEnfriamiento() {
        return 1.0;
    }

    @Override
    public boolean tieneEscudoActivo() {
        return false;
    }

    @Override
    public void actualizar(double dt) {
        // No hay tiempos que descontar.
    }

    @Override
    public EstadisticasHeroe desenvolverExpirados() {
        return this;
    }
}
