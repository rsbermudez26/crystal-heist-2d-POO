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
 * El guardia recorre sus puntos de patrulla hasta que detecta a un jugador.
 */
public class EstadoPatrullaje implements EstadoGuardia {

    private static final double TIEMPO_IGNORAR_SEG = 3.0;

    private final String idInalcanzable;
    private double tiempoIgnorar;

    public EstadoPatrullaje() {
        this(null);
    }

    /**
     * @param idInalcanzable jugador al que no pudo llegar. Lo ignora unos segundos, porque su brillo
     *                       lo delataria a traves del muro y el guardia no llegaria a patrullar.
     */
    public EstadoPatrullaje(String idInalcanzable) {
        this.idInalcanzable = idInalcanzable;
        this.tiempoIgnorar = TIEMPO_IGNORAR_SEG;
    }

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
        tiempoIgnorar = Math.max(0.0, tiempoIgnorar - dt);
        Heroe objetivo = guardia.buscarObjetivoVisible(mapa, heroes, 0.0);
        if (objetivo != null && !estaIgnorado(objetivo)) {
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

    private boolean estaIgnorado(Heroe heroe) {
        return tiempoIgnorar > 0.0 && heroe.getId().equals(idInalcanzable);
    }
}
