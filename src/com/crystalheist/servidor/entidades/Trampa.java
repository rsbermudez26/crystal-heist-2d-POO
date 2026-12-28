package com.crystalheist.servidor.entidades;

/**
 * Trampa del Saboteador. Explota cuando la pisa un rival o desaparece al vencer su tiempo.
 */
public class Trampa extends Entidad {

    private static final double RADIO_TRAMPA = 0.28;

    private final String idPropietario;
    private final int danio;
    private double tiempoVidaRestante;

    public Trampa() {
        this("", "", 0.0, 0.0, 0, 0.0);
    }

    public Trampa(String id, String idPropietario, double x, double y, int danio, double duracionSeg) {
        super(id, x, y, RADIO_TRAMPA);
        this.idPropietario = idPropietario;
        this.danio = danio;
        this.tiempoVidaRestante = Math.max(0.0, duracionSeg);
    }

    public String getIdPropietario() {
        return idPropietario;
    }

    public int getDanio() {
        return danio;
    }

    public double getTiempoVidaRestante() {
        return tiempoVidaRestante;
    }

    /**
     * Descuenta el tiempo de vida y la desactiva cuando se agota.
     *
     * @param dt segundos transcurridos.
     */
    public void actualizar(double dt) {
        if (!estaActiva() || dt <= 0.0) {
            return;
        }
        tiempoVidaRestante = Math.max(0.0, tiempoVidaRestante - dt);
        if (tiempoVidaRestante <= 0.0) {
            setActiva(false);
        }
    }

    public boolean haExpirado() {
        return tiempoVidaRestante <= 0.0;
    }
}
