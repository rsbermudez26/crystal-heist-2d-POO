package com.crystalheist.comun.excepciones;

/**
 * Excepcion base del juego. El codigo identifica el tipo de error
 * para poder enviarlo al cliente.
 */
public class ExcepcionCrystalHeist extends Exception {

    private final String codigoError;

    public ExcepcionCrystalHeist() {
        this("ERROR_JUEGO", "Ocurrio un error en el juego.");
    }

    public ExcepcionCrystalHeist(String codigoError, String mensaje) {
        super(mensaje);
        this.codigoError = codigoError;
    }

    public ExcepcionCrystalHeist(String codigoError, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigoError = codigoError;
    }

    public String getCodigoError() {
        return codigoError;
    }
}
