package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.excepciones.ExcepcionAccionInvalida;

/**
 * Comando del patron Command: una accion pedida por un jugador.
 * El motor los guarda en cola y los ejecuta al comenzar cada tick.
 */
public interface ComandoJugador {

    String getIdJugador();

    /**
     * @throws ExcepcionAccionInvalida si las reglas no permiten la accion en ese momento.
     */
    void ejecutar(MotorJuego motor) throws ExcepcionAccionInvalida;
}
