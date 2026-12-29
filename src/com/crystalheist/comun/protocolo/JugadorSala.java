package com.crystalheist.comun.protocolo;

import com.crystalheist.comun.modelo.ClaseHeroe;

/**
 * Jugador que espera en la sala.
 */
public final class JugadorSala {

    private final String id;
    private final String nombre;
    private final ClaseHeroe clase;

    public JugadorSala(String id, String nombre, ClaseHeroe clase) {
        this.id = id;
        this.nombre = nombre;
        this.clase = clase;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public ClaseHeroe getClase() {
        return clase;
    }
}
