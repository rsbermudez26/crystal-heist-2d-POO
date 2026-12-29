package com.crystalheist.comun.protocolo;

/**
 * Primer campo de cada linea: indica que clase de mensaje es.
 */
public enum TipoMensaje {
    // Del cliente al servidor
    UNIRSE,
    CMD,
    PING,
    // Del servidor al cliente
    BIENVENIDO,
    SALA,
    ESTADO,
    EVENTO,
    ERROR,
    FIN,
    PONG
}
