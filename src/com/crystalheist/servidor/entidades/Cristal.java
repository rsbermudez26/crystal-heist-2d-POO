package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.modelo.PosicionGrilla;

/**
 * Fragmento de Cristal recolectable generado por el Nucleo de Energia
 * o derramado cuando un heroe es eliminado.
 */
public class Cristal extends Entidad {

    private static final double RADIO_CRISTAL = 0.24;

    private final PosicionGrilla celda;
    private final boolean desdeNucleo;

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
