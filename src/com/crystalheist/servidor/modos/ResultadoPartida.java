package com.crystalheist.servidor.modos;

/**
 * Indica si la partida sigue o termino y, en ese caso, quien gano y por que.
 */
public final class ResultadoPartida {

    private static final ResultadoPartida EN_PROGRESO = new ResultadoPartida(false, null, null, null);

    private final boolean finalizada;
    private final String idGanador;
    private final String nombreGanador;
    private final String motivo;

    private ResultadoPartida(boolean finalizada, String idGanador, String nombreGanador, String motivo) {
        this.finalizada = finalizada;
        this.idGanador = idGanador;
        this.nombreGanador = nombreGanador;
        this.motivo = motivo;
    }

    public static ResultadoPartida enProgreso() {
        return EN_PROGRESO;
    }

    public static ResultadoPartida victoria(String idGanador, String nombreGanador, String motivo) {
        return new ResultadoPartida(true, idGanador, nombreGanador, motivo);
    }

    public boolean estaFinalizada() {
        return finalizada;
    }

    public String getIdGanador() {
        return idGanador;
    }

    public String getNombreGanador() {
        return nombreGanador;
    }

    public String getMotivo() {
        return motivo;
    }
}
