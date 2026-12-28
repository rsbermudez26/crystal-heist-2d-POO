package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.excepciones.ExcepcionSalaLlena;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.ModoGuardia;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.comun.modelo.TipoCelda;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.modos.ModoExtraccion;

import java.util.Collections;

/**
 * Simulacion rapida por consola para verificar MotorJuego, patron Command,
 * limite de 3 jugadores (ExcepcionSalaLlena), generacion de cristales,
 * victoria por Modo Extraccion con cuenta regresiva, reingreso a la sala
 * y restricciones del muro del Saboteador.
 */
public final class PruebaMotorConsola {

    private static final double DT = 1.0 / 30.0;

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

        InstantaneaMundo snap = motor.avanzarTick(DT);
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
            snap = motor.avanzarTick(DT);
        }

        System.out.println("Estado final: fase=" + snap.getFase()
                + " | finalizada=" + snap.getResultado().estaFinalizada()
                + " | ganador=" + snap.getResultado().getNombreGanador());
        System.out.println("Motivo: " + snap.getResultado().getMotivo());

        probarReingresoEnSala();
        probarMurosDelSaboteador();
    }

    private static void probarReingresoEnSala() throws ExcepcionSalaLlena {
        MotorJuego motor = new MotorJuego();
        motor.registrarJugador("P1", "Ana", ClaseHeroe.TIRADOR);
        Heroe p2 = motor.registrarJugador("P2", "Luis", ClaseHeroe.TANQUE);
        motor.removerJugador("P1");
        Heroe p3 = motor.registrarJugador("P3", "Sofi", ClaseHeroe.SABOTEADOR);

        verificar(p3.getIndiceJugador() == 0 && p2.getIndiceJugador() == 1,
                "P3 ocupa el indice 0 que dejo P1 y P2 conserva el 1");
        verificar(esRechazado(motor, "P2"), "se rechaza un id repetido");

        // Con un cupo libre en plena partida, lo que debe impedir el ingreso es la fase.
        motor.iniciarPartida();
        verificar(esRechazado(motor, "P4"), "se rechaza el ingreso con la partida iniciada");
    }

    private static void probarMurosDelSaboteador() throws ExcepcionSalaLlena {
        MotorJuego motor = crearPartida();
        probarMuro(motor, 18.5, 7.5, Direccion.IZQUIERDA, true, "pasillo libre");

        motor = crearPartida();
        ubicar(motor.getHeroe("P1"), 17.5, 7.5);
        probarMuro(motor, 18.5, 7.5, Direccion.IZQUIERDA, false, "sobre un heroe");

        motor = crearPartida();
        motor.setControladorGuardias((mapa, heroes, m, dt) -> Collections.singletonList(
                new InstantaneaMundo.InfoGuardia("G1", 17.5, 7.5, ModoGuardia.PATRULLAJE)));
        motor.avanzarTick(DT);
        probarMuro(motor, 18.5, 7.5, Direccion.IZQUIERDA, false, "sobre un guardia");

        motor = crearPartida();
        ubicar(motor.getHeroe("P1"), 1.5, 1.5);
        probarMuro(motor, 10.5, 1.5, Direccion.ABAJO, false, "sobre un punto de inicio");

        motor = crearPartida();
        probarMuro(motor, 18.1, 7.5, Direccion.IZQUIERDA, false, "sobre el borde del propio Saboteador");

        // Desde el Nucleo, el cristal inicial siempre esta en una celda vecina.
        motor = crearPartida();
        InstantaneaMundo.InfoCristal cristal = motor.construirInstantanea().getCristales().get(0);
        PosicionGrilla nucleo = motor.getMapa().getPosicionNucleo();
        PosicionGrilla celdaCristal = new PosicionGrilla((int) cristal.y, (int) cristal.x);
        for (Direccion dir : Direccion.values()) {
            if (nucleo.desplazar(dir).equals(celdaCristal)) {
                probarMuro(motor, 10.5, 7.5, dir, false, "sobre un cristal");
            }
        }
    }

    private static void probarMuro(
            MotorJuego motor, double x, double y, Direccion dir, boolean seEsperaMuro, String caso) {
        Heroe saboteador = motor.getHeroe("P3");
        ubicar(saboteador, x, y);
        PosicionGrilla destino = saboteador.getCeldaActual().desplazar(dir);
        motor.encolarComando(new ComandoHabilidadEspecial("P3", dir));
        InstantaneaMundo snap = motor.avanzarTick(DT);

        boolean hayMuro = motor.getMapa().getCelda(destino.getFila(), destino.getColumna()) == TipoCelda.MURO_ARTIFICIAL;
        boolean hayTrampa = !snap.getTrampas().isEmpty();
        verificar(hayMuro == seEsperaMuro && hayTrampa != seEsperaMuro,
                "Saboteador " + caso + " -> " + (seEsperaMuro ? "muro" : "trampa"));
    }

    private static MotorJuego crearPartida() throws ExcepcionSalaLlena {
        MotorJuego motor = new MotorJuego();
        motor.registrarJugador("P1", "Ana", ClaseHeroe.TIRADOR);
        motor.registrarJugador("P2", "Luis", ClaseHeroe.TANQUE);
        motor.registrarJugador("P3", "Sofi", ClaseHeroe.SABOTEADOR);
        return motor;
    }

    private static void ubicar(Heroe heroe, double x, double y) {
        heroe.setX(x);
        heroe.setY(y);
    }

    private static boolean esRechazado(MotorJuego motor, String idJugador) {
        try {
            motor.registrarJugador(idJugador, "Extra", ClaseHeroe.TIRADOR);
            return false;
        } catch (ExcepcionSalaLlena e) {
            return true;
        }
    }

    private static void verificar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError("Fallo: " + descripcion);
        }
        System.out.println("OK: " + descripcion);
    }
}
