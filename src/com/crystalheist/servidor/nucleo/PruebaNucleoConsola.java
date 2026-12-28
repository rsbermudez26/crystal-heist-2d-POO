package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.excepciones.ExcepcionAccionInvalida;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.fabricas.FabricaHeroes;

import java.util.List;

/**
 * Prueba por consola del mapa, las habilidades de los heroes, el peso y brillo
 * de los cristales y la reaparicion.
 */
public final class PruebaNucleoConsola {

    private PruebaNucleoConsola() {
    }

    public static void main(String[] args) throws ExcepcionAccionInvalida {
        MotorJuego motor = new MotorJuego();
        MapaLaberinto mapa = motor.getMapa();
        System.out.println("=== MAPA " + mapa.getColumnas() + "x" + mapa.getFilas() + " ===");
        System.out.println(mapa);
        System.out.println("Nucleo: " + mapa.getPosicionNucleo());
        System.out.println("Zonas escape: Z1=" + mapa.getZonaEscape(0)
                + " Z2=" + mapa.getZonaEscape(1)
                + " Z3=" + mapa.getZonaEscape(2));

        Heroe p1 = crearHeroe(ClaseHeroe.TIRADOR, "P1", "Ana", 0, mapa.getPuntoInicio(0));
        Heroe p2 = crearHeroe(ClaseHeroe.TANQUE, "P2", "Luis", 1, mapa.getPuntoInicio(1));
        Heroe p3 = crearHeroe(ClaseHeroe.SABOTEADOR, "P3", "Sofi", 2, mapa.getPuntoInicio(2));

        p1.intentarUsarEspecial(motor, Direccion.ABAJO);
        p2.intentarUsarEspecial(motor, Direccion.DERECHA);
        p3.intentarUsarEspecial(motor, Direccion.IZQUIERDA);

        List<InstantaneaMundo.InfoProyectil> proyectiles = motor.construirInstantanea().getProyectiles();
        System.out.println("Proyectiles creados (Tirador perforante): " + proyectiles.size()
                + ", perforante=" + proyectiles.get(0).esPerforante());
        System.out.println("Escudo activo en Tanque: " + p2.tieneEscudoActivo());
        PosicionGrilla celdaMuro = p3.getCeldaActual().desplazar(Direccion.IZQUIERDA);
        System.out.println("Muro artificial colocado por Saboteador en " + celdaMuro + ": "
                + mapa.getCelda(celdaMuro.getFila(), celdaMuro.getColumna()));

        try {
            p1.intentarUsarEspecial(motor, Direccion.ABAJO);
            throw new AssertionError("Debio lanzar ExcepcionAccionInvalida por enfriamiento.");
        } catch (ExcepcionAccionInvalida e) {
            System.out.println("Excepcion esperada capturada: " + e.getCodigoError() + " -> " + e.getMessage());
        }

        double velSin = p1.getVelocidadEfectiva();
        double brilloSin = p1.getRadioBrillo();
        p1.recogerCristal();
        p1.recogerCristal();
        p1.recogerCristal();
        System.out.printf("Peso/Brillo con 3 cristales: vel %.2f -> %.2f | brillo %.2f -> %.2f%n",
                velSin, p1.getVelocidadEfectiva(), brilloSin, p1.getRadioBrillo());

        p1.recibirDanio(200);
        int derramados = p1.derramarCristales();
        System.out.println("P1 eliminado -> vivo=" + p1.estaVivo() + ", derramados=" + derramados
                + ", respawn=" + p1.getTiempoReaparicion() + "s");

        p1.actualizarTemporizadores(5.1);
        System.out.println("Tras 5.1s -> vivo=" + p1.estaVivo() + ", HP=" + p1.getHp()
                + ", pos=" + p1.getCeldaActual());
    }

    private static Heroe crearHeroe(ClaseHeroe clase, String id, String nombre, int indice, PosicionGrilla inicio) {
        FabricaHeroes fabrica = FabricaHeroes.obtenerFabrica(clase);
        return fabrica.crearHeroe(id, nombre, indice, inicio);
    }
}
