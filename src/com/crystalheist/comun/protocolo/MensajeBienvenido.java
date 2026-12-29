package com.crystalheist.comun.protocolo;

/**
 * Respuesta al jugador que entro a la sala: su id y el mapa de la partida.
 */
public final class MensajeBienvenido {

    private final String idJugador;
    private final int filas;
    private final int columnas;
    private final String celdasSerializadas;

    public MensajeBienvenido(String idJugador, int filas, int columnas, String celdasSerializadas) {
        this.idJugador = idJugador;
        this.filas = filas;
        this.columnas = columnas;
        this.celdasSerializadas = celdasSerializadas;
    }

    public String getIdJugador() {
        return idJugador;
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public String getCeldasSerializadas() {
        return celdasSerializadas;
    }
}
