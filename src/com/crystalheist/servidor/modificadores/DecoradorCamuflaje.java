package com.crystalheist.servidor.modificadores;

/**
 * Efecto del Camuflaje: apaga el brillo, asi los guardias no detectan al heroe.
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
