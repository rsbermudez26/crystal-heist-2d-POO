package com.crystalheist.servidor.modificadores;

/**
 * Efecto del Propulsor: aumenta la velocidad para compensar el peso de los cristales.
 */
public class DecoradorVelocidad extends DecoradorEstadisticasHeroe {

    private final double multiplicador;

    public DecoradorVelocidad(EstadisticasHeroe envuelto, double multiplicador, double duracionSeg) {
        super(envuelto, duracionSeg);
        this.multiplicador = Math.max(1.0, multiplicador);
    }

    @Override
    public double getMultiplicadorVelocidad() {
        return super.getMultiplicadorVelocidad() * multiplicador;
    }
}
