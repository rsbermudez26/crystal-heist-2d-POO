package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.excepciones.ExcepcionSalaLlena;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.modos.ModoExtraccion;

/**
 * Simulacion rapida por consola para verificar MotorJuego, patron Command,
 * limite de 3 jugadores (ExcepcionSalaLlena), generacion de cristales
 * y victoria por Modo Extraccion con cuenta regresiva.
 */
public final class PruebaMotorConsola {

    private PruebaMotorConsola() {
    }

    public static void main(String[] args) throws ExcepcionSalaLlena {
        MotorJuego motor = new MotorJuego(MapaLaberinto.crearMapaPorDefecto(), new ModoExtraccion(10, 2.0));

        Heroe p1 = motor.registrarJugador("P1", "Ana", ClaseHeroe.TIRADOR);
        motor.registrarJugador("P2", "Luis", ClaseHeroe.TANQUE);
        motor.registrarJugador("P3", "Sofi", ClaseHeroe.SABOTEADOR);

        try {
            motor.registrarJugador("P4", "Extra", ClaseHeroe.TIRADOR);
            throw new AssertionError("Debio lanzar ExcepcionSalaLlena.");
        } catch (ExcepcionSalaLlena e) {
            System.out.println("Excepcion esperada: " + e.getCodigoError() + " -> " + e.getMessage());
        }

        motor.encolarComando(new ComandoMover("P1", Direccion.IZQUIERDA));
        motor.encolarComando(new ComandoHabilidadEspecial("P1", Direccion.ABAJO));
        motor.encolarComando(new ComandoHabilidadEspecial("P2", Direccion.DERECHA));
        motor.encolarComando(new ComandoHabilidadEspecial("P3", Direccion.IZQUIERDA));

        double dt = 1.0 / 30.0;
        InstantaneaMundo snap = motor.avanzarTick(dt);
        System.out.println("Tick " + snap.getTick()
                + " | Fase=" + snap.getFase()
                + " | Cristales=" + snap.getCristales().size()
                + " | Proyectiles=" + snap.getProyectiles().size()
                + " | Bloque(3,10)=" + motor.getMapa().getCelda(3, 10));

        // Simula 10 cristales recolectados y depositados por P1 en su Zona de Escape (Z1)
        for (int i = 0; i < 10; i++) {
            p1.recogerCristal();
        }
        p1.depositarCristales();

        for (int i = 0; i < 80 && !motor.getResultado().estaFinalizada(); i++) {
            snap = motor.avanzarTick(dt);
        }

        System.out.println("Estado final: fase=" + snap.getFase()
                + " | finalizada=" + snap.getResultado().estaFinalizada()
                + " | ganador=" + snap.getResultado().getNombreGanador());
        System.out.println("Motivo: " + snap.getResultado().getMotivo());
    }
}
