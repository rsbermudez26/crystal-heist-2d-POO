package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.modelo.InstantaneaMundo;
import com.crystalheist.servidor.entidades.Heroe;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Se usa cuando la partida no tiene guardias, por ejemplo en las pruebas.
 */
public class ControladorSinGuardias implements ControladorGuardias {

    @Override
    public List<InstantaneaMundo.InfoGuardia> actualizar(
            MapaLaberinto mapa,
            Collection<Heroe> heroes,
            MotorJuego motor,
            double dt) {
        return new ArrayList<>();
    }
}
