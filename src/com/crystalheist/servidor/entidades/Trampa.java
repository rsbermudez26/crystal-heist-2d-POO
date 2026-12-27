package com.crystalheist.servidor.entidades;

/**
 * Trampa colocada por el Saboteador que explota y causa danio al contacto.
 */
public class Trampa extends Entidad {

    private static final double RADIO_TRAMPA = 0.28;

    private final String idPropietario;
    private final int danio;
    private double tiempoVidaRestante;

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
