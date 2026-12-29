package com.crystalheist.ia;

import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.nucleo.MapaLaberinto;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Busqueda en anchura (BFS): encuentra el camino con menos celdas.
 * Usa el mapa actual, asi que toma en cuenta bloques rotos y muros nuevos.
 */
public class BuscadorRutasBFS implements BuscadorRutas {

    @Override
    public List<PosicionGrilla> calcularRuta(MapaLaberinto mapa, PosicionGrilla origen, PosicionGrilla destino) {
        if (mapa == null || origen == null || destino == null || origen.equals(destino)) {
            return new ArrayList<>();
        }
        if (!mapa.esTransitable(destino)) {
            return new ArrayList<>();
        }

        Queue<PosicionGrilla> cola = new ArrayDeque<>();
        Set<PosicionGrilla> visitadas = new HashSet<>();
        Map<PosicionGrilla, PosicionGrilla> padres = new HashMap<>();

        cola.offer(origen);
        visitadas.add(origen);

        boolean encontrado = false;
        while (!cola.isEmpty()) {
            PosicionGrilla actual = cola.poll();
            if (actual.equals(destino)) {
                encontrado = true;
                break;
            }
            for (PosicionGrilla vecina : mapa.obtenerCeldasAdyacentesLibres(actual)) {
                if (visitadas.add(vecina)) {
                    padres.put(vecina, actual);
                    cola.offer(vecina);
                }
            }
        }

        if (!encontrado) {
            return new ArrayList<>();
        }

        // Se arma la ruta desde el destino hacia atras y luego se invierte.
        List<PosicionGrilla> ruta = new ArrayList<>();
        PosicionGrilla paso = destino;
        while (paso != null && !paso.equals(origen)) {
            ruta.add(paso);
            paso = padres.get(paso);
        }
        Collections.reverse(ruta);
        return ruta;
    }
}
