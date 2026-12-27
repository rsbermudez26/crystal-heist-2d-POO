package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.excepciones.ExcepcionAccionInvalida;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.entidades.Proyectil;
import com.crystalheist.servidor.entidades.Trampa;
import com.crystalheist.servidor.fabricas.FabricaHeroes;

import java.util.ArrayList;
import java.util.List;

/**
 * Prueba rapida por consola para verificar mapa, Factory, polimorfismo de heroes,
 * peso/brillo por cristales, excepciones propias y reaparicion en 5 segundos.
 */
public final class PruebaNucleoConsola {

    private PruebaNucleoConsola() {
    }

    public static void main(String[] args) throws ExcepcionAccionInvalida {
        MapaLaberinto mapa = MapaLaberinto.crearMapaPorDefecto();
        System.out.println("=== MAPA " + mapa.getColumnas() + "x" + mapa.getFilas() + " ===");
        System.out.println(mapa);
        System.out.println("Nucleo: " + mapa.getPosicionNucleo());
        System.out.println("Zonas escape: Z1=" + mapa.getZonaEscape(0)
                + " Z2=" + mapa.getZonaEscape(1)
                + " Z3=" + mapa.getZonaEscape(2));

        List<Proyectil> proyectiles = new ArrayList<>();
        List<Trampa> trampas = new ArrayList<>();

        AccionesEntorno entorno = new AccionesEntorno() {
            @Override
            public void agregarProyectil(Proyectil proyectil) {
                proyectiles.add(proyectil);
            }

            @Override
            public void agregarTrampa(Trampa trampa) {
                trampas.add(trampa);
            }

            @Override
            public boolean colocarMuroArtificial(PosicionGrilla celda) {
                return mapa.colocarMuroArtificial(celda);
            }

            @Override
            public boolean esCeldaLibreParaConstruir(PosicionGrilla celda) {
                return mapa.esTransitable(celda) && !celda.equals(mapa.getPosicionNucleo());
            }
        };

        Heroe p1 = FabricaHeroes.crearHeroe("P1", "Ana", 0, ClaseHeroe.TIRADOR, mapa.getPuntoInicio(0));
        Heroe p2 = FabricaHeroes.crearHeroe("P2", "Luis", 1, ClaseHeroe.TANQUE, mapa.getPuntoInicio(1));
        Heroe p3 = FabricaHeroes.crearHeroe("P3", "Sofi", 2, ClaseHeroe.SABOTEADOR, mapa.getPuntoInicio(2));

        p1.intentarUsarEspecial(entorno, Direccion.ABAJO);
        p2.intentarUsarEspecial(entorno, Direccion.DERECHA);
        p3.intentarUsarEspecial(entorno, Direccion.IZQUIERDA);

        System.out.println("Proyectiles creados (Tirador perforante): " + proyectiles.size()
                + ", perforante=" + proyectiles.get(0).esPerforante());
        System.out.println("Escudo activo en Tanque: " + p2.tieneEscudoActivo());
        System.out.println("Muro artificial colocado por Saboteador en "
                + p3.getCeldaActual().desplazar(Direccion.IZQUIERDA) + ": "
                + mapa.getCelda(p3.getCeldaActual().desplazar(Direccion.IZQUIERDA).getFila(),
                p3.getCeldaActual().desplazar(Direccion.IZQUIERDA).getColumna()));

        try {
            p1.intentarUsarEspecial(entorno, Direccion.ABAJO);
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
}
