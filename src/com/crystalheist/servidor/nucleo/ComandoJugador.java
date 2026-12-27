package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.excepciones.ExcepcionAccionInvalida;

/**
 * Contrato del patron Command (Unidad Tematica IX).
 * Encapsula toda accion recibida de un jugador por la red para procesarla
 * de manera segura dentro del bucle principal de MotorJuego.
 */
public interface ComandoJugador {

    String getIdJugador();

    void ejecutar(MotorJuego motor) throws ExcepcionAccionInvalida;
}
