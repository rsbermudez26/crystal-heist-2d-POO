package com.crystalheist.comun.protocolo;

/**
 * Rechazo del servidor. El codigo es el mismo que usan las excepciones del juego.
 */
public final class MensajeError {

    private final String codigo;
    private final String mensaje;

    public MensajeError(String codigo, String mensaje) {
        this.codigo = codigo;
        this.mensaje = mensaje;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMensaje() {
        return mensaje;
    }
}
