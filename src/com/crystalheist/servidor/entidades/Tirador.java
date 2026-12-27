package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.nucleo.AccionesEntorno;

/**
 * Heroe Tirador: dispara un proyectil de alta velocidad y alcance perforante
 * capaz de atravesar multiples bloques destructibles.
 */
public class Tirador extends Heroe {

    private static final int BLOQUES_PERFORABLES = 3;

    public Tirador(String id, String nombreJugador, int indiceJugador, PosicionGrilla puntoInicio) {
        super(id, nombreJugador, indiceJugador, ClaseHeroe.TIRADOR, puntoInicio);
    }

    @Override
    protected void ejecutarHabilidadEspecial(AccionesEntorno entorno, Direccion direccion) {
        ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
        String idProyectil = getId() + "_SP_" + System.nanoTime();
        double origenX = getX() + direccion.getDx() * (getRadio() + 0.18);
        double origenY = getY() + direccion.getDy() * (getRadio() + 0.18);
        entorno.agregarProyectil(new Proyectil(
                idProyectil,
                getId(),
                origenX,
                origenY,
                direccion,
                cfg.getVelocidadProyectilPerforante(),
                cfg.getDanioProyectilPerforante(),
                true,
                BLOQUES_PERFORABLES));
    }
}
