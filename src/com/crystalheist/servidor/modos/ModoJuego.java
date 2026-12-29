package com.crystalheist.servidor.modos;

import com.crystalheist.comun.modelo.ResultadoPartida;
import com.crystalheist.comun.modelo.TipoModoJuego;
import com.crystalheist.servidor.entidades.Heroe;

import java.util.Collection;

/**
 * Reglas de victoria de una partida. Cada modo de juego tiene las suyas.
 */
public interface ModoJuego {

    TipoModoJuego getTipo();

    /**
     * @return id del jugador que esta por ganar, o null si no hay cuenta regresiva.
     */
    String getIdLiderCuentaRegresiva();

    double getTiempoCuentaRegresivaSeg();

    /**
     * Revisa en cada tick si la partida ya termino.
     *
     * @param dt segundos transcurridos.
     */
    ResultadoPartida evaluar(Collection<Heroe> heroes, double dt);
}
