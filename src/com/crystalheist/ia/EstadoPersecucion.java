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
 * El guardia corre hacia su objetivo y lo golpea al alcanzarlo.
 * Vuelve a patrullar si lo pierde, si muere, si usa Camuflaje o si no hay camino hasta el.
 */
public class EstadoPersecucion implements EstadoGuardia {

    private static final double MARGEN_PERDIDA_CELDAS = 1.5;
    private static final double INTERVALO_RECALCULO_SEG = 0.25;
    private static final double UMBRAL_CAMUFLAJE = 0.01;
    private static final int MAXIMO_INTENTOS_SIN_RUTA = 2;

    private double temporizadorRecalculo = 0.0;
    private int intentosSinRuta = 0;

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

        double velocidad = cfg.getVelocidadPersecucionGuardia();
        if (guardia.getCeldaActual().equals(objetivo.getCeldaActual())) {
            guardia.acercarseA(objetivo, velocidad, dt, mapa);
            // La ruta anterior ya no sirve: si el objetivo sale de la celda se calcula otra enseguida.
            temporizadorRecalculo = 0.0;
        } else {
            actualizarRuta(guardia, mapa, objetivo, dt);
            if (intentosSinRuta >= MAXIMO_INTENTOS_SIN_RUTA) {
                volverAPatrullaje(guardia, objetivo.getId());
                return;
            }
            guardia.seguirRuta(velocidad, dt, mapa);
        }

        if (guardia.colisionaCon(objetivo) && guardia.puedeAtacar()) {
            motor.aplicarDanioExterno(objetivo.getId(), cfg.getDanioContactoGuardia());
            guardia.reiniciarEnfriamientoAtaque();
        }
    }

    /**
     * Recalcula la ruta cada cierto tiempo, o antes si ya la termino. Cuando no hubo camino
     * siempre espera al siguiente intento, para no repetir la busqueda en cada tick.
     */
    private void actualizarRuta(Guardia guardia, MapaLaberinto mapa, Heroe objetivo, double dt) {
        temporizadorRecalculo -= dt;
        boolean terminoRuta = !guardia.tieneRutaActiva() && intentosSinRuta == 0;
        if (temporizadorRecalculo > 0.0 && !terminoRuta) {
            return;
        }
        List<PosicionGrilla> ruta = guardia.getBuscadorRutas()
                .calcularRuta(mapa, guardia.getCeldaActual(), objetivo.getCeldaActual());
        guardia.setRutaActual(ruta);
        temporizadorRecalculo = INTERVALO_RECALCULO_SEG;
        intentosSinRuta = ruta.isEmpty() ? intentosSinRuta + 1 : 0;
    }

    private void volverAPatrullaje(Guardia guardia) {
        volverAPatrullaje(guardia, null);
    }

    private void volverAPatrullaje(Guardia guardia, String idInalcanzable) {
        guardia.setIdObjetivo(null);
        guardia.cambiarEstado(new EstadoPatrullaje(idInalcanzable));
    }
}
