package com.crystalheist.ia;

import com.crystalheist.comun.modelo.ModoGuardia;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.nucleo.MapaLaberinto;
import com.crystalheist.servidor.nucleo.MotorJuego;

import java.util.Collection;

/**
 * Estado del patron State: define como actua el guardia en cada tick.
 */
public interface EstadoGuardia {

    ModoGuardia getModo();

    void actualizar(
            Guardia guardia,
            MapaLaberinto mapa,
            Collection<Heroe> heroes,
            MotorJuego motor,
            double dt);
}
