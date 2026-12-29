package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.modelo.InstantaneaMundo;
import com.crystalheist.servidor.entidades.Heroe;

import java.util.Collection;
import java.util.List;

/**
 * Maneja a los guardias de la partida. El motor lo llama en cada tick
 * sin conocer como funciona su IA.
 */
public interface ControladorGuardias {

    /**
     * Mueve a los guardias y aplica sus ataques.
     *
     * @param dt segundos transcurridos.
     * @return posicion y estado de cada guardia.
     */
    List<InstantaneaMundo.InfoGuardia> actualizar(
            MapaLaberinto mapa,
            Collection<Heroe> heroes,
            MotorJuego motor,
            double dt);
}
