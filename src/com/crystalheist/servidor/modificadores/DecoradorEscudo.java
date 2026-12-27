package com.crystalheist.servidor.modificadores;

/**
 * Decorador concreto que otorga un escudo temporal capaz de absorber danio
 * y permitir al Tanque romper bloques destructibles al contacto.
 */
public class DecoradorEscudo extends DecoradorEstadisticasHeroe {

    public DecoradorEscudo(EstadisticasHeroe envuelto, double duracionSeg) {
        super(envuelto, duracionSeg);
    }

    @Override
    public boolean tieneEscudoActivo() {
        return true;
    }
}
