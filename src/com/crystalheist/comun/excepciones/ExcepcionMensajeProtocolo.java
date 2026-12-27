package com.crystalheist.comun.excepciones;

/**
 * Se lanza cuando un mensaje recibido por red no cumple el formato del protocolo.
 */
public class ExcepcionMensajeProtocolo extends ExcepcionCrystalHeist {

    public ExcepcionMensajeProtocolo(String mensaje) {
        super("PROTOCOLO_INVALIDO", mensaje);
    }

    public ExcepcionMensajeProtocolo(String mensaje, Throwable causa) {
        super("PROTOCOLO_INVALIDO", mensaje, causa);
    }
}
