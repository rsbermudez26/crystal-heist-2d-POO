package com.crystalheist.comun.excepciones;

/**
 * Se lanza cuando la plantilla del laberinto esta incompleta o mal formada.
 */
public class ExcepcionMapaInvalido extends ExcepcionCrystalHeist {

    public ExcepcionMapaInvalido() {
        this("El mapa no es valido.");
    }

    public ExcepcionMapaInvalido(String mensaje) {
        super("MAPA_INVALIDO", mensaje);
    }
}
