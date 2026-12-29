package com.crystalheist.comun.protocolo;

import com.crystalheist.comun.modelo.ClaseHeroe;

/**
 * Solicitud de un jugador para entrar a la sala con la clase que eligio.
 */
public final class MensajeUnirse {

    private final String nombreJugador;
    private final ClaseHeroe claseHeroe;

    public MensajeUnirse(String nombreJugador, ClaseHeroe claseHeroe) {
        this.nombreJugador = nombreJugador;
        this.claseHeroe = claseHeroe;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public ClaseHeroe getClaseHeroe() {
        return claseHeroe;
    }
}
