package com.crystalheist.comun.excepciones;

/**
 * Se lanza cuando un jugador no puede entrar a la sala.
 */
public class ExcepcionSalaLlena extends ExcepcionCrystalHeist {

    public ExcepcionSalaLlena() {
        this("La sala esta llena.");
    }

    public ExcepcionSalaLlena(String mensaje) {
        super("SALA_LLENA", mensaje);
    }
}
