package com.crystalheist.servidor.fabricas;

import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.entidades.Tanque;

/**
 * Creadora concreta de heroes Tanque.
 */
public class FabricaTanque extends FabricaHeroes {

    @Override
    public Heroe crearHeroe(String id, String nombreJugador, int indiceJugador, PosicionGrilla puntoInicio) {
        return new Tanque(id, nombreJugador, indiceJugador, puntoInicio);
    }
}
