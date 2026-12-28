package com.crystalheist.servidor.modificadores;

/**
 * Decorador concreto para el Propulsor de Velocidad.
 * Incrementa temporalmente la agilidad para mitigar el peso de los cristales.
 */
public class DecoradorVelocidad extends DecoradorEstadisticasHeroe {

    private final double multiplicador;

    public DecoradorVelocidad(EstadisticasHeroe envuelto, double multiplicador, double duracionSeg) {
        super(envuelto, duracionSeg);
        this.multiplicador = Math.max(1.0, multiplicador);
    }

    @Override
    public double getMultiplicadorVelocidad() {
        return envuelto.getMultiplicadorVelocidad() * multiplicador;
    }
}
