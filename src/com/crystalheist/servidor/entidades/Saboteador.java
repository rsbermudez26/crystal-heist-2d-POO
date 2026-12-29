package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.nucleo.AccionesEntorno;

/**
 * Su habilidad es levantar un muro en la celda de enfrente.
 */
public class Saboteador extends Heroe {

    public Saboteador(String id, String nombreJugador, int indiceJugador, PosicionGrilla puntoInicio) {
        super(id, nombreJugador, indiceJugador, ClaseHeroe.SABOTEADOR, puntoInicio);
    }

    /**
     * Si la celda de enfrente no admite un muro, deja una trampa en el lugar donde esta parado.
     */
    @Override
    protected void ejecutarHabilidadEspecial(AccionesEntorno entorno, Direccion direccion) {
        PosicionGrilla destino = getCeldaActual().desplazar(direccion);
        if (entorno.esCeldaLibreParaConstruir(destino)) {
            entorno.colocarMuroArtificial(destino);
        } else {
            ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
            String idTrampa = entorno.siguienteId(getId() + "_TR_");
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
