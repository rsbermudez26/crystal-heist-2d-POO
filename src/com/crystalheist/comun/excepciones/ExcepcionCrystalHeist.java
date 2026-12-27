package com.crystalheist.comun.excepciones;

/**
 * Excepcion raiz verificada del dominio CRYSTAL HEIST 2D.
 * Facilita una jerarquia de excepciones coherente y captura uniforme.
 */
public class ExcepcionCrystalHeist extends Exception {

    private final String codigoError;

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
