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
 * Estado de Persecucion: incrementa la velocidad, recalcula ruta minima hacia
 * el jugador objetivo y causa danio al colisionar con el.
 */
public class EstadoPersecucion implements EstadoGuardia {

    private static final double MARGEN_PERDIDA_CELDAS = 1.5;
    private static final double INTERVALO_RECALCULO_SEG = 0.25;
    private static final double UMBRAL_CAMUFLAJE = 0.01;

    private double temporizadorRecalculo = 0.0;

    @Override
    public ModoGuardia getModo() {
        return ModoGuardia.PERSECUCION;
    }

    @Override
    public void actualizar(
            Guardia guardia,
            MapaLaberinto mapa,
            Collection<Heroe> heroes,
            MotorJuego motor,
            double dt) {
        ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
        Heroe objetivo = guardia.buscarHeroePorId(heroes, guardia.getIdObjetivo());

        if (objetivo == null || !objetivo.estaVivo() || objetivo.getRadioBrillo() <= UMBRAL_CAMUFLAJE) {
            volverAPatrullaje(guardia);
            return;
        }

        double bonusBrillo = Math.max(0.0, objetivo.getRadioBrillo() - cfg.getRadioBrilloBaseCeldas());
        double distanciaMax = cfg.getRangoVisionGuardiaCeldas() + bonusBrillo + MARGEN_PERDIDA_CELDAS;
        if (guardia.distanciaA(objetivo) > distanciaMax) {
            volverAPatrullaje(guardia);
            return;
        }

        temporizadorRecalculo -= dt;
        if (temporizadorRecalculo <= 0.0 || !guardia.tieneRutaActiva()) {
            List<PosicionGrilla> ruta = guardia.getBuscadorRutas()
                    .calcularRuta(mapa, guardia.getCeldaActual(), objetivo.getCeldaActual());
            guardia.setRutaActual(ruta);
            temporizadorRecalculo = INTERVALO_RECALCULO_SEG;
        }

        guardia.seguirRuta(cfg.getVelocidadPersecucionGuardia(), dt, mapa);

        if (guardia.colisionaCon(objetivo) && guardia.puedeAtacar()) {
            motor.aplicarDanioExterno(objetivo.getId(), cfg.getDanioContactoGuardia());
            guardia.reiniciarEnfriamientoAtaque();
        }
    }

    private void volverAPatrullaje(Guardia guardia) {
        guardia.setIdObjetivo(null);
        guardia.cambiarEstado(new EstadoPatrullaje());
    }
}
