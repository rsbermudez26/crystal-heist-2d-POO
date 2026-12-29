package com.crystalheist.comun.protocolo;

import com.crystalheist.comun.modelo.Direccion;

/**
 * Acciones que un jugador puede pedir con un mensaje CMD.
 */
public enum TipoAccionRed {
    MOVER,
    DISPARAR,
    ESPECIAL;

    /**
     * Solo MOVER admite NINGUNA, que significa detenerse.
     */
    public boolean admiteDireccion(Direccion direccion) {
        return direccion != null && (this == MOVER || direccion.estaEnMovimiento());
    }
}
