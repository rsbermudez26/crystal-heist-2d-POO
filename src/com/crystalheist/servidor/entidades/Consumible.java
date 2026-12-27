package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.comun.modelo.TipoConsumible;

/**
 * Consumible / modificador (bonus) revelado al destruir un bloque.
 */
public class Consumible extends Entidad {

    private static final double RADIO_CONSUMIBLE = 0.26;

    private final TipoConsumible tipo;
    private final PosicionGrilla celda;

    public Consumible(String id, TipoConsumible tipo, PosicionGrilla celda) {
        super(id, celda.getColumna() + 0.5, celda.getFila() + 0.5, RADIO_CONSUMIBLE);
        this.tipo = tipo;
        this.celda = celda;
    }

    public TipoConsumible getTipo() {
        return tipo;
    }

    public PosicionGrilla getCelda() {
        return celda;
    }
}
