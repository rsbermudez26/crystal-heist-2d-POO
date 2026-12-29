package com.crystalheist.comun.protocolo;

/**
 * Aviso de algo que paso en la partida, para mostrarlo en pantalla.
 */
public final class MensajeEvento {

    private final String tipo;
    private final String detalle;

    public MensajeEvento(String tipo, String detalle) {
        this.tipo = tipo;
        this.detalle = detalle;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDetalle() {
        return detalle;
    }
}
