package com.crystalheist.comun.excepciones;

/**
 * Se lanza cuando la definicion del laberinto no cumple invariantes estructurales
 * (dimensiones invalidas, falta de Nucleo de Energia o Zonas de Escape incompletas).
 */
public class ExcepcionMapaInvalido extends ExcepcionCrystalHeist {

    public ExcepcionMapaInvalido(String mensaje) {
        super("MAPA_INVALIDO", mensaje);
    }
}
