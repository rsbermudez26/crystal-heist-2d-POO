package com.crystalheist.comun.protocolo;

import com.crystalheist.comun.modelo.Direccion;

/**
 * Accion que pide un jugador durante la partida. No lleva su id:
 * el servidor sabe quien es por la conexion que la envio.
 */
public final class MensajeComando {

    private final TipoAccionRed accion;
    private final Direccion direccion;

    /**
     * @throws IllegalArgumentException si falta la accion o no admite esa direccion.
     */
    public MensajeComando(TipoAccionRed accion, Direccion direccion) {
        if (accion == null || !accion.admiteDireccion(direccion)) {
            throw new IllegalArgumentException("Direccion no valida para " + accion + ": " + direccion);
        }
        this.accion = accion;
        this.direccion = direccion;
    }

    public TipoAccionRed getAccion() {
        return accion;
    }

    public Direccion getDireccion() {
        return direccion;
    }
}
