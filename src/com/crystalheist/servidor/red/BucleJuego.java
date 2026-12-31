package com.crystalheist.servidor.red;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.configuracion.RegistroJuego;

/**
 * Hilo que hace avanzar la partida unas 30 veces por segundo.
 */
class BucleJuego implements Runnable {

    private static final String ORIGEN_LOG = "BucleJuego";
    private static final double NANOS_POR_SEGUNDO = 1_000_000_000.0;
    private static final long NANOS_POR_MS = 1_000_000L;

    private final SalaJuego sala;
    private final RegistroJuego log;
    private volatile boolean activo;

    BucleJuego(SalaJuego sala) {
        this.sala = sala;
        this.log = RegistroJuego.obtenerInstancia();
        this.activo = true;
    }

    void detener() {
        this.activo = false;
    }

    @Override
    public void run() {
        long duracionTickMs = ConfiguracionJuego.obtenerInstancia().getDuracionTickMs();
        long anterior = System.nanoTime();
        try {
            while (activo) {
                long inicio = System.nanoTime();
                avanzarSala((inicio - anterior) / NANOS_POR_SEGUNDO);
                anterior = inicio;

                long usadoMs = (System.nanoTime() - inicio) / NANOS_POR_MS;
                Thread.sleep(Math.max(0L, duracionTickMs - usadoMs));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void avanzarSala(double dt) {
        try {
            sala.avanzar(dt);
        } catch (RuntimeException e) {
            // Un fallo en un tick no debe dejar a todos los jugadores con la partida congelada.
            log.error(ORIGEN_LOG, "Fallo al avanzar la partida (" + e.getClass().getSimpleName() + ")", e);
        }
    }
}
