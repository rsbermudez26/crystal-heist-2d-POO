package com.crystalheist.comun.modelo;

/**
 * Tipos de celda que componen la matriz del laberinto dinamico.
 */
public enum TipoCelda {
    PASILLO('.', false, false, -1),
    MURO_INDESTRUCTIBLE('#', true, false, -1),
    BLOQUE_DESTRUCTIBLE('B', true, true, -1),
    NUCLEO_ENERGIA('C', false, false, -1),
    ZONA_ESCAPE_1('1', false, false, 0),
    ZONA_ESCAPE_2('2', false, false, 1),
    ZONA_ESCAPE_3('3', false, false, 2),
    MURO_ARTIFICIAL('T', true, true, -1);

    private final char codigo;
    private final boolean solida;
    private final boolean destructible;
    private final int indicePropietarioEscape;

    TipoCelda(char codigo, boolean solida, boolean destructible, int indicePropietarioEscape) {
        this.codigo = codigo;
        this.solida = solida;
        this.destructible = destructible;
        this.indicePropietarioEscape = indicePropietarioEscape;
    }

    public char getCodigo() {
        return codigo;
    }

    public boolean esSolida() {
        return solida;
    }

    public boolean esDestructible() {
        return destructible;
    }

    public boolean esZonaEscape() {
        return indicePropietarioEscape >= 0;
    }

    public int getIndicePropietarioEscape() {
        return indicePropietarioEscape;
    }

    public static TipoCelda desdeCodigo(char codigo) {
        for (TipoCelda tipo : values()) {
            if (tipo.codigo == codigo) {
                return tipo;
            }
        }
        return PASILLO;
    }
}
