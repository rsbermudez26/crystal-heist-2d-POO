package com.crystalheist.comun.modelo;

/**
 * Tipos de celda del laberinto. El codigo es la letra con la que
 * aparece cada una en la plantilla del mapa.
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

    /**
     * @return indice del jugador dueno de la zona, o -1 si la celda no es una Zona de Escape.
     */
    public int getIndicePropietarioEscape() {
        return indicePropietarioEscape;
    }

    /**
     * @return true si algun tipo de celda usa ese codigo.
     */
    public static boolean esCodigoValido(char codigo) {
        for (TipoCelda tipo : values()) {
            if (tipo.codigo == codigo) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return el tipo que usa ese codigo, o PASILLO si no lo reconoce.
     */
    public static TipoCelda desdeCodigo(char codigo) {
        for (TipoCelda tipo : values()) {
            if (tipo.codigo == codigo) {
                return tipo;
            }
        }
        return PASILLO;
    }
}
