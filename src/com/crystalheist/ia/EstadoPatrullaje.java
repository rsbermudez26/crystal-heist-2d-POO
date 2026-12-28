package com.crystalheist.ia;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.modelo.ModoGuardia;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.nucleo.MapaLaberinto;
import com.crystalheist.servidor.nucleo.MotorJuego;

import java.util.Collection;
import java.util.List;

/**
 * Estado de Patrullaje: recorre los puntos del laberinto usando BFS.
 * Si detecta un jugador visible o emitiendo brillo, cambia a EstadoPersecucion.
 */
public class EstadoPatrullaje implements EstadoGuardia {

    @Override
    public ModoGuardia getModo() {
        return ModoGuardia.PATRULLAJE;
    }

    @Override
    public void actualizar(
            Guardia guardia,
            MapaLaberinto mapa,
            Collection<Heroe> heroes,
            MotorJuego motor,
            double dt) {
        Heroe objetivo = guardia.buscarObjetivoVisible(heroes, 0.0);
        if (objetivo != null) {
            guardia.setIdObjetivo(objetivo.getId());
            guardia.cambiarEstado(new EstadoPersecucion());
            return;
        }

        if (!guardia.tieneRutaActiva()) {
            PosicionGrilla destino = guardia.obtenerSiguientePuntoPatrulla();
            if (destino != null) {
                List<PosicionGrilla> ruta = guardia.getBuscadorRutas()
                        .calcularRuta(mapa, guardia.getCeldaActual(), destino);
                guardia.setRutaActual(ruta);
            }
        }

        double velocidad = ConfiguracionJuego.obtenerInstancia().getVelocidadPatrullajeGuardia();
        guardia.seguirRuta(velocidad, dt, mapa);
    }
}
