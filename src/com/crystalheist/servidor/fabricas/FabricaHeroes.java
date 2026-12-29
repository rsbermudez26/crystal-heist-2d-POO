package com.crystalheist.servidor.fabricas;

import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.Heroe;

/**
 * Creadora del patron Factory Method: declara el metodo fabrica
 * y cada subclase decide que heroe construir.
 */
public abstract class FabricaHeroes {

    /**
     * Crea el heroe de un jugador en su punto de inicio.
     *
     * @param indiceJugador puesto en la sala, de 0 a 2.
     */
    public abstract Heroe crearHeroe(String id, String nombreJugador, int indiceJugador, PosicionGrilla puntoInicio);

    /**
     * @return la fabrica que corresponde a la clase elegida por el jugador.
     */
    public static FabricaHeroes obtenerFabrica(ClaseHeroe claseHeroe) {
        if (claseHeroe == null) {
            throw new IllegalArgumentException("La clase de heroe no puede ser nula.");
        }
        switch (claseHeroe) {
            case TIRADOR:
                return new FabricaTirador();
            case TANQUE:
                return new FabricaTanque();
            case SABOTEADOR:
                return new FabricaSaboteador();
            default:
                throw new IllegalArgumentException("Clase de heroe no soportada: " + claseHeroe);
        }
    }
}
