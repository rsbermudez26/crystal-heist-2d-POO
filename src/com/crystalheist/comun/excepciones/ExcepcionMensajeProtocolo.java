package com.crystalheist.comun.excepciones;

/**
 * Se lanza cuando un mensaje recibido por la red no tiene el formato esperado.
 */
public class ExcepcionMensajeProtocolo extends ExcepcionCrystalHeist {

    public ExcepcionMensajeProtocolo() {
        this("El mensaje no cumple el protocolo.");
    }

    public ExcepcionMensajeProtocolo(String mensaje) {
        super("PROTOCOLO_INVALIDO", mensaje);
    }

    public ExcepcionMensajeProtocolo(String mensaje, Throwable causa) {
        super("PROTOCOLO_INVALIDO", mensaje, causa);
    }
}
