package com.crystalheist.servidor.modificadores;

/**
 * Efecto del Propulsor: aumenta la velocidad para compensar el peso de los cristales.
 * Varios propulsores se acumulan, pero solo hasta un maximo.
 */
public class DecoradorVelocidad extends DecoradorEstadisticasHeroe {

    private static final double MULTIPLICADOR_MAXIMO = 2.0;

    private final double multiplicador;

    public DecoradorVelocidad(EstadisticasHeroe envuelto, double multiplicador, double duracionSeg) {
        super(envuelto, duracionSeg);
        this.multiplicador = Math.max(1.0, multiplicador);
    }

    @Override
    public double getMultiplicadorVelocidad() {
        return Math.min(MULTIPLICADOR_MAXIMO, super.getMultiplicadorVelocidad() * multiplicador);
    }
}
