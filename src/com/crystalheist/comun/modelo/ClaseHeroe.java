package com.crystalheist.comun.modelo;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;

/**
 * Clases de heroe que el jugador puede elegir antes de la partida.
 */
public enum ClaseHeroe {
    TIRADOR("Tirador"),
    TANQUE("Tanque"),
    SABOTEADOR("Saboteador");

    private final String nombreVisible;

    ClaseHeroe(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    public int getHpMaximo() {
        ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
        switch (this) {
            case TIRADOR:
                return cfg.getHpMaximoTirador();
            case TANQUE:
                return cfg.getHpMaximoTanque();
            case SABOTEADOR:
                return cfg.getHpMaximoSaboteador();
            default:
                return cfg.getHpMaximoSaboteador();
        }
    }

    public double getVelocidadBase() {
        ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
        switch (this) {
            case TIRADOR:
                return cfg.getVelocidadBaseTirador();
            case TANQUE:
                return cfg.getVelocidadBaseTanque();
            case SABOTEADOR:
                return cfg.getVelocidadBaseSaboteador();
            default:
                return cfg.getVelocidadBaseSaboteador();
        }
    }

    public double getEnfriamientoEspecialSeg() {
        ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
        switch (this) {
            case TIRADOR:
                return cfg.getEnfriamientoEspecialTiradorSeg();
            case TANQUE:
                return cfg.getEnfriamientoEspecialTanqueSeg();
            case SABOTEADOR:
                return cfg.getEnfriamientoEspecialSaboteadorSeg();
            default:
                return cfg.getEnfriamientoEspecialSaboteadorSeg();
        }
    }
}
