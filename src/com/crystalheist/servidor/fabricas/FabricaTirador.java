package com.crystalheist.servidor.fabricas;

import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.entidades.Tirador;

/**
 * Creadora concreta de heroes Tirador.
 */
public class FabricaTirador extends FabricaHeroes {

    @Override
    public Heroe crearHeroe(String id, String nombreJugador, int indiceJugador, PosicionGrilla puntoInicio) {
        return new Tirador(id, nombreJugador, indiceJugador, puntoInicio);
    }
}
