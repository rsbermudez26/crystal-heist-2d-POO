package com.crystalheist.comun.excepciones;

/**
 * Se lanza cuando un jugador intenta algo que las reglas no permiten,
 * como usar una habilidad en recarga.
 */
public class ExcepcionAccionInvalida extends ExcepcionCrystalHeist {

    public ExcepcionAccionInvalida() {
        this("La accion no esta permitida.");
    }

    public ExcepcionAccionInvalida(String mensaje) {
        super("ACCION_INVALIDA", mensaje);
    }
}
