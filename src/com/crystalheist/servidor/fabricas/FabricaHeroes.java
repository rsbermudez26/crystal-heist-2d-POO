package com.crystalheist.servidor.fabricas;

import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.entidades.Saboteador;
import com.crystalheist.servidor.entidades.Tanque;
import com.crystalheist.servidor.entidades.Tirador;

/**
 * Fabrica concreta de heroes (patron Factory - Unidad Tematica IX).
 * Desacopla la creacion polimorfica de Tirador, Tanque y Saboteador.
 */
public final class FabricaHeroes {

    private FabricaHeroes() {
        // Clase utilitaria no instanciable.
    }

    public static Heroe crearHeroe(
            String id,
            String nombreJugador,
            int indiceJugador,
            ClaseHeroe claseHeroe,
            PosicionGrilla puntoInicio) {
        if (claseHeroe == null) {
            throw new IllegalArgumentException("La clase de heroe no puede ser nula.");
        }
        switch (claseHeroe) {
            case TIRADOR:
                return new Tirador(id, nombreJugador, indiceJugador, puntoInicio);
            case TANQUE:
                return new Tanque(id, nombreJugador, indiceJugador, puntoInicio);
            case SABOTEADOR:
                return new Saboteador(id, nombreJugador, indiceJugador, puntoInicio);
            default:
                throw new IllegalArgumentException("Clase de heroe no soportada: " + claseHeroe);
        }
    }
}
