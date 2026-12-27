package com.crystalheist.servidor.modificadores;

/**
 * Implementacion base de EstadisticasHeroe sin modificadores activos.
 */
public final class EstadisticasBase implements EstadisticasHeroe {

    public static final EstadisticasBase INSTANCIA = new EstadisticasBase();

    private EstadisticasBase() {
    }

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
        // Sin estado temporal que actualizar.
    }

    @Override
    public EstadisticasHeroe desenvolverExpirados() {
        return this;
    }
}
