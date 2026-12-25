package com.crystalheist.comun.modelo;

/**
 * Consumibles y modificadores aleatorios revelados al destruir bloques.
 */
public enum TipoConsumible {
    POCION_SALUD("Poción de Salud"),
    PROPULSOR_VELOCIDAD("Propulsor de Velocidad"),
    SUPERCARGADOR("Supercargador"),
    CAMUFLAJE("Camuflaje");

    private final String nombreVisible;

    TipoConsumible(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }
}
