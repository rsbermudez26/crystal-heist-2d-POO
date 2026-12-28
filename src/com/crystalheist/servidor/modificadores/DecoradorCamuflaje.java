package com.crystalheist.servidor.modificadores;

/**
 * Decorador concreto para el Camuflaje.
 * Reduce el brillo del heroe a cero durante unos segundos, volviendolo
 * invisible para los Guardias IA y oculto en la niebla de guerra de los rivales.
 */
public class DecoradorCamuflaje extends DecoradorEstadisticasHeroe {

    public DecoradorCamuflaje(EstadisticasHeroe envuelto, double duracionSeg) {
        super(envuelto, duracionSeg);
    }

    @Override
    public double getMultiplicadorBrillo() {
        return 0.0;
    }
}
