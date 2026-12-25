package com.crystalheist.comun.excepciones;

/**
 * Se lanza cuando un jugador intenta ejecutar una accion invalida segun las reglas
 * (por ejemplo, usar una habilidad en recarga o actuar mientras esta incapacitado).
 */
public class ExcepcionAccionInvalida extends ExcepcionCrystalHeist {

    public ExcepcionAccionInvalida(String mensaje) {
        super("ACCION_INVALIDA", mensaje);
    }
}
