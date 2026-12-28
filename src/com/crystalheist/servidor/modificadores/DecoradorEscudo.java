package com.crystalheist.servidor.modificadores;

/**
 * Escudo del Tanque: evita el danio mientras dura.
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
