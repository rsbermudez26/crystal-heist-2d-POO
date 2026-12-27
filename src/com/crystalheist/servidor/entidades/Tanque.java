package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.modificadores.DecoradorEscudo;
import com.crystalheist.servidor.nucleo.AccionesEntorno;

/**
 * Heroe Tanque: despliega un escudo temporal que absorbe danio entrante
 * y le permite embestir y romper bloques destructibles al contacto.
 */
public class Tanque extends Heroe {

    public Tanque(String id, String nombreJugador, int indiceJugador, PosicionGrilla puntoInicio) {
        super(id, nombreJugador, indiceJugador, ClaseHeroe.TANQUE, puntoInicio);
    }

    @Override
    protected void ejecutarHabilidadEspecial(AccionesEntorno entorno, Direccion direccion) {
        double duracion = ConfiguracionJuego.obtenerInstancia().getDuracionEscudoTanqueSeg();
        aplicarDecorador(new DecoradorEscudo(getEstadisticas(), duracion));
    }
}
