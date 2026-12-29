package com.crystalheist.comun.protocolo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Quienes estan en la sala y cuantos hacen falta para comenzar.
 */
public final class MensajeSala {

    private final int requeridos;
    private final List<JugadorSala> jugadores;

    public MensajeSala(int requeridos, List<JugadorSala> jugadores) {
        this.requeridos = requeridos;
        this.jugadores = Collections.unmodifiableList(new ArrayList<>(jugadores));
    }

    public int getConectados() {
        return jugadores.size();
    }

    public int getRequeridos() {
        return requeridos;
    }

    public List<JugadorSala> getJugadores() {
        return jugadores;
    }
}
