package com.crystalheist.ia;

import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.nucleo.MapaLaberinto;

import java.util.List;

/**
 * Calcula caminos dentro del laberinto. Permite cambiar de algoritmo
 * sin tocar a los guardias.
 */
public interface BuscadorRutas {

    /**
     * @return celdas a recorrer sin incluir el origen, o una lista vacia si no hay camino.
     */
    List<PosicionGrilla> calcularRuta(MapaLaberinto mapa, PosicionGrilla origen, PosicionGrilla destino);
}
