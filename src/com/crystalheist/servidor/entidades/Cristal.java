package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.modelo.PosicionGrilla;

/**
 * Fragmento de cristal que se puede recoger. Lo genera el Nucleo o lo suelta un heroe eliminado.
 */
public class Cristal extends Entidad {

    private static final double RADIO_CRISTAL = 0.24;

    private final PosicionGrilla celda;
    private final boolean desdeNucleo;

    public Cristal() {
        this("", new PosicionGrilla(), false);
    }

    public Cristal(String id, PosicionGrilla celda, boolean desdeNucleo) {
        super(id, celda.getColumna() + 0.5, celda.getFila() + 0.5, RADIO_CRISTAL);
        this.celda = celda;
        this.desdeNucleo = desdeNucleo;
    }

    public PosicionGrilla getCelda() {
        return celda;
    }

    public boolean esDesdeNucleo() {
        return desdeNucleo;
    }
}
