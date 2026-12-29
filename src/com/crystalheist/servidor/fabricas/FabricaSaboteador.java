package com.crystalheist.servidor.fabricas;

import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.entidades.Saboteador;

/**
 * Creadora concreta de heroes Saboteador.
 */
public class FabricaSaboteador extends FabricaHeroes {

    @Override
    public Heroe crearHeroe(String id, String nombreJugador, int indiceJugador, PosicionGrilla puntoInicio) {
        return new Saboteador(id, nombreJugador, indiceJugador, puntoInicio);
    }
}
