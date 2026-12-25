package com.crystalheist.comun.excepciones;

/**
 * Se lanza cuando un cliente intenta unirse a una sala que ya alcanzo
 * el limite de 3 jugadores simultaneos.
 */
public class ExcepcionSalaLlena extends ExcepcionCrystalHeist {

    public ExcepcionSalaLlena(String mensaje) {
        super("SALA_LLENA", mensaje);
    }
}
