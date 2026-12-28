package com.crystalheist.servidor.modificadores;

/**
 * Decorador concreto para el Supercargador.
 * Reduce a cero el tiempo de recarga de la habilidad especial durante su efecto.
 */
public class DecoradorSupercarga extends DecoradorEstadisticasHeroe {

    public DecoradorSupercarga(EstadisticasHeroe envuelto, double duracionSeg) {
        super(envuelto, duracionSeg);
    }

    @Override
    public double getMultiplicadorEnfriamiento() {
        return 0.0;
    }
}
