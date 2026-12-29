package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.configuracion.RegistroJuego;
import com.crystalheist.comun.excepciones.ExcepcionAccionInvalida;
import com.crystalheist.comun.excepciones.ExcepcionMapaInvalido;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.InstantaneaMundo;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.fabricas.FabricaHeroes;
import com.crystalheist.servidor.modificadores.DecoradorSupercarga;

import java.util.List;

/**
 * Prueba por consola del mapa y sus validaciones, las habilidades de los heroes,
 * el peso y brillo de los cristales y la reaparicion.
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

        probarSupercarga();
        probarIdsUnicos();
        probarValidacionDelMapa();

        RegistroJuego.obtenerInstancia().error("Prueba", "Mensaje de error de prueba, sin causa", null);
        System.out.println("OK: RegistroJuego.error acepta una causa nula");
    }

    private static void probarSupercarga() throws ExcepcionAccionInvalida {
        MotorJuego motor = new MotorJuego();
        Heroe heroe = crearHeroe(ClaseHeroe.TIRADOR, "P1", "Ana", 0, new PosicionGrilla(1, 1));

        // Ya tenia la recarga normal corriendo cuando recoge el Supercargador.
        heroe.intentarUsarEspecial(motor, Direccion.DERECHA);
        heroe.aplicarDecorador(new DecoradorSupercarga(heroe.getEstadisticas(), 5.0));
        heroe.actualizarTemporizadores(0.26);
        verificar(puedeUsarEspecial(heroe, motor), "la Supercarga recorta la recarga que ya estaba en curso");
        verificar(!puedeUsarEspecial(heroe, motor), "un segundo uso inmediato se bloquea aun con Supercarga");
        heroe.actualizarTemporizadores(0.20);
        verificar(!puedeUsarEspecial(heroe, motor), "a los 0.20 s sigue bloqueado");
        heroe.actualizarTemporizadores(0.06);
        verificar(puedeUsarEspecial(heroe, motor), "a los 0.26 s vuelve a permitirse");
    }

    private static boolean puedeUsarEspecial(Heroe heroe, MotorJuego motor) {
        try {
            heroe.intentarUsarEspecial(motor, Direccion.DERECHA);
            return true;
        } catch (ExcepcionAccionInvalida e) {
            return false;
        }
    }

    private static void probarIdsUnicos() throws ExcepcionAccionInvalida {
        MotorJuego motor = new MotorJuego();
        Heroe tirador = crearHeroe(ClaseHeroe.TIRADOR, "P1", "Ana", 0, new PosicionGrilla(1, 1));
        Heroe saboteador = crearHeroe(ClaseHeroe.SABOTEADOR, "P3", "Sofi", 2, new PosicionGrilla(1, 1));
        tirador.intentarDisparoPrimario(motor, Direccion.DERECHA);
        tirador.intentarUsarEspecial(motor, Direccion.DERECHA);
        saboteador.intentarUsarEspecial(motor, Direccion.ARRIBA); // Hay un muro #, asi que deja una trampa.

        InstantaneaMundo estado = motor.construirInstantanea();
        String ids = estado.getProyectiles().get(0).getId()
                + " " + estado.getProyectiles().get(1).getId()
                + " " + estado.getTrampas().get(0).getId();
        verificar(ids.equals("P1_P_1 P1_SP_2 P3_TR_3"), "los ids son unicos y seguidos: " + ids);
    }

    private static void probarValidacionDelMapa() {
        verificar(!esRechazado(3, 3, 'C'), "acepta un mapa correcto de 7x7");
        verificar(esRechazado(4, 4, '?'), "rechaza un caracter desconocido");
        verificar(esRechazado(0, 2, '.'), "rechaza un borde abierto");
        verificar(esRechazado(3, 6, 'B'), "rechaza un borde destructible");
        verificar(esRechazado(5, 5, 'C'), "rechaza un segundo Nucleo");
        verificar(esRechazado(5, 4, '2'), "rechaza una Zona de Escape repetida");
        verificar(esRechazado(2, 3, 'B'), "rechaza un punto de inicio bloqueado");
    }

    /**
     * Cambia una sola celda de un mapa correcto e intenta crearlo.
     */
    private static boolean esRechazado(int fila, int columna, char codigo) {
        String[] plantilla = {
            "#######",
            "#..1..#",
            "#.....#",
            "#2.C.3#",
            "#.....#",
            "#.....#",
            "#######"
        };
        String linea = plantilla[fila];
        plantilla[fila] = linea.substring(0, columna) + codigo + linea.substring(columna + 1);
        try {
            new MapaLaberinto(plantilla);
            return false;
        } catch (ExcepcionMapaInvalido e) {
            System.out.println("   " + e.getMessage());
            return true;
        }
    }

    private static void verificar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError("Fallo: " + descripcion);
        }
        System.out.println("OK: " + descripcion);
    }

    private static Heroe crearHeroe(ClaseHeroe clase, String id, String nombre, int indice, PosicionGrilla inicio) {
        FabricaHeroes fabrica = FabricaHeroes.obtenerFabrica(clase);
        return fabrica.crearHeroe(id, nombre, indice, inicio);
    }
}
