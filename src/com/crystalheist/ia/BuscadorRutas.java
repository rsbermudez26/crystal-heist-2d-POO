package com.crystalheist.ia;

import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.nucleo.MapaLaberinto;

import java.util.List;

/**
 * Contrato de busqueda de caminos sobre la grilla dinamica del laberinto.
 * Permite intercambiar BFS por A* sin modificar a los Guardias (DIP / OCP).
 */
public interface BuscadorRutas {

    /**
     * Calcula la ruta mas corta desde origen hasta destino excluyendo la celda origen.
     * Devuelve una lista vacia si no existe camino alcanzable.
     */
    List<PosicionGrilla> calcularRuta(MapaLaberinto mapa, PosicionGrilla origen, PosicionGrilla destino);
}
