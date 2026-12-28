package com.crystalheist.ia;

import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.nucleo.ControladorGuardias;
import com.crystalheist.servidor.nucleo.InstantaneaMundo;
import com.crystalheist.servidor.nucleo.MapaLaberinto;
import com.crystalheist.servidor.nucleo.MotorJuego;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Implementacion concreta de ControladorGuardias.
 * Gestiona los guardias IA autonomos dentro del laberinto (2 por defecto en esquinas opuestas).
 */
public class GestorGuardiasIA implements ControladorGuardias {

    private final List<Guardia> guardias;

    public GestorGuardiasIA(MapaLaberinto mapa) {
        this(mapa, new BuscadorRutasBFS());
    }

    public GestorGuardiasIA(MapaLaberinto mapa, BuscadorRutas buscadorRutas) {
        this.guardias = new ArrayList<>();
        List<PosicionGrilla> puntos = mapa.getPuntosPatrulla();
        PosicionGrilla inicioG1 = new PosicionGrilla(1, 1);
        PosicionGrilla inicioG2 = new PosicionGrilla(mapa.getFilas() - 2, mapa.getColumnas() - 2);

        if (mapa.esTransitable(inicioG1)) {
            guardias.add(new Guardia("G1", inicioG1, puntos, 1, buscadorRutas));
        }
        if (mapa.esTransitable(inicioG2)) {
            guardias.add(new Guardia("G2", inicioG2, puntos, 3, buscadorRutas));
        }
    }

    public List<Guardia> getGuardias() {
        return Collections.unmodifiableList(guardias);
    }

    @Override
    public List<InstantaneaMundo.InfoGuardia> actualizar(
            MapaLaberinto mapa,
            Collection<Heroe> heroes,
            MotorJuego motor,
            double dt) {
        List<InstantaneaMundo.InfoGuardia> instantaneas = new ArrayList<>(guardias.size());
        for (Guardia guardia : guardias) {
            guardia.actualizarIA(mapa, heroes, motor, dt);
            instantaneas.add(new InstantaneaMundo.InfoGuardia(
                    guardia.getId(),
                    guardia.getX(),
                    guardia.getY(),
                    guardia.getModoActual()));
        }
        return instantaneas;
    }
}
