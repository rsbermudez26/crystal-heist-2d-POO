package com.crystalheist.servidor.modificadores;

/**
 * Efecto del Supercargador: elimina la recarga de la habilidad especial.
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
