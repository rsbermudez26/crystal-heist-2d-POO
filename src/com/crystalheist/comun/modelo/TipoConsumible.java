package com.crystalheist.comun.modelo;

/**
 * Objetos que pueden aparecer al romper un bloque.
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
