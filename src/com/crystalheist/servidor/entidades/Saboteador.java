package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.nucleo.AccionesEntorno;

/**
 * Heroe Saboteador: coloca una trampa explosiva y/o muro artificial en la grilla
 * para bloquear el paso de rivales o alterar la ruta de los guardias IA.
 */
public class Saboteador extends Heroe {

    public Saboteador(String id, String nombreJugador, int indiceJugador, PosicionGrilla puntoInicio) {
        super(id, nombreJugador, indiceJugador, ClaseHeroe.SABOTEADOR, puntoInicio);
    }

    @Override
    protected void ejecutarHabilidadEspecial(AccionesEntorno entorno, Direccion direccion) {
        PosicionGrilla destino = getCeldaActual().desplazar(direccion);
        if (entorno.esCeldaLibreParaConstruir(destino)) {
            entorno.colocarMuroArtificial(destino);
        } else {
            ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
            String idTrampa = getId() + "_TR_" + System.nanoTime();
            entorno.agregarTrampa(new Trampa(
                    idTrampa,
                    getId(),
                    getX(),
                    getY(),
                    cfg.getDanioTrampa(),
                    cfg.getDuracionTrampaSeg()));
        }
    }
}
