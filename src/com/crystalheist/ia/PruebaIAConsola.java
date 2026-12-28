package com.crystalheist.ia;

import com.crystalheist.comun.excepciones.ExcepcionSalaLlena;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.comun.modelo.TipoCelda;
import com.crystalheist.comun.modelo.TipoConsumible;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.modificadores.AplicadorConsumiblesDecorador;
import com.crystalheist.servidor.nucleo.ComandoHabilidadEspecial;
import com.crystalheist.servidor.nucleo.InstantaneaMundo;
import com.crystalheist.servidor.nucleo.MapaLaberinto;
import com.crystalheist.servidor.nucleo.MotorJuego;

import java.util.List;

/**
 * Prueba por consola de los guardias (rutas, persecucion y giro en esquinas)
 * y de los efectos de los consumibles.
 */
public final class PruebaIAConsola {

    private PruebaIAConsola() {
    }

    public static void main(String[] args) throws ExcepcionSalaLlena {
        MapaLaberinto mapa = MapaLaberinto.crearMapaPorDefecto();
        BuscadorRutasBFS bfs = new BuscadorRutasBFS();

        // La ruta debe desviarse cuando aparece un muro en el camino.
        PosicionGrilla origen = new PosicionGrilla(1, 1);
        PosicionGrilla destino = new PosicionGrilla(1, 6);
        List<PosicionGrilla> rutaInicial = bfs.calcularRuta(mapa, origen, destino);
        System.out.println("Ruta BFS inicial (pasos): " + rutaInicial.size() + " -> " + rutaInicial);

        mapa.colocarMuroArtificial(new PosicionGrilla(1, 3));
        List<PosicionGrilla> rutaDesviada = bfs.calcularRuta(mapa, origen, destino);
        System.out.println("Ruta BFS tras muro en (1,3): " + rutaDesviada.size() + " -> " + rutaDesviada);

        MotorJuego motor = new MotorJuego();
        GestorGuardiasIA gestor = new GestorGuardiasIA(motor.getMapa());
        AplicadorConsumiblesDecorador aplicador = new AplicadorConsumiblesDecorador();
        motor.setControladorGuardias(gestor);
        motor.setAplicadorConsumibles(aplicador);

        Heroe p1 = motor.registrarJugador("P1", "Ana", ClaseHeroe.TIRADOR);
        p1.setX(4.5);
        p1.setY(1.5); // Mismo pasillo donde empieza G1
        motor.iniciarPartida();

        Guardia g1 = gestor.getGuardias().get(0);
        System.out.println("Modo inicial G1: " + g1.getModoActual());

        motor.avanzarTick(1.0 / 30.0);
        System.out.println("Tras ver a P1 en (1,4): " + g1.getModoActual() + " | objetivo=" + g1.getIdObjetivo());

        for (int i = 0; i < 60; i++) {
            motor.avanzarTick(1.0 / 30.0);
        }
        System.out.println("Tras 2s de persecucion: G1=("
                + String.format("%.2f,%.2f", g1.getX(), g1.getY())
                + ") | HP P1=" + p1.getHp() + "/" + p1.getHpMaximo());

        aplicador.aplicar(p1, TipoConsumible.POCION_SALUD);
        double velAntes = p1.getVelocidadEfectiva();
        aplicador.aplicar(p1, TipoConsumible.PROPULSOR_VELOCIDAD);
        aplicador.aplicar(p1, TipoConsumible.SUPERCARGADOR);
        aplicador.aplicar(p1, TipoConsumible.CAMUFLAJE);

        System.out.printf("Decoradores -> vel %.2f -> %.2f | multCD=%.1f | brillo=%.2f | HP=%d%n",
                velAntes,
                p1.getVelocidadEfectiva(),
                p1.getEstadisticas().getMultiplicadorEnfriamiento(),
                p1.getRadioBrillo(),
                p1.getHp());

        motor.avanzarTick(1.0 / 30.0);
        System.out.println("Tras activar Camuflaje -> modo G1: " + g1.getModoActual());

        probarGiroEnEsquina(bfs);
        probarMuroSobreGuardia();
    }

    /**
     * El guardia recalcula la ruta en cada tick, justo el caso que lo dejaba
     * atascado al girar con el borde todavia en la celda anterior.
     */
    private static void probarGiroEnEsquina(BuscadorRutas bfs) {
        MapaLaberinto mapa = MapaLaberinto.crearMapaPorDefecto();
        PosicionGrilla destino = new PosicionGrilla(2, 5);
        Guardia guardia = new Guardia("G", new PosicionGrilla(1, 1), null, 0, bfs);

        int ticks = 0;
        while (!guardia.getCeldaActual().equals(destino) && ticks < 150) {
            guardia.setRutaActual(bfs.calcularRuta(mapa, guardia.getCeldaActual(), destino));
            guardia.seguirRuta(3.2, 1.0 / 30.0, mapa);
            ticks++;
        }
        if (!guardia.getCeldaActual().equals(destino)) {
            throw new AssertionError("El guardia se atasco en la esquina, celda " + guardia.getCeldaActual());
        }
        System.out.println("Giro en esquina: G llego a " + destino + " en " + ticks + " ticks");
    }

    private static void probarMuroSobreGuardia() throws ExcepcionSalaLlena {
        MotorJuego motor = new MotorJuego();
        GestorGuardiasIA gestor = new GestorGuardiasIA(motor.getMapa());
        motor.setControladorGuardias(gestor);
        motor.registrarJugador("P1", "Ana", ClaseHeroe.TIRADOR);
        motor.registrarJugador("P2", "Luis", ClaseHeroe.TANQUE);
        Heroe saboteador = motor.registrarJugador("P3", "Sofi", ClaseHeroe.SABOTEADOR);

        // Se espera a que G1 patrulle hasta la celda (1,3) y se pone al Saboteador al lado.
        PosicionGrilla celdaGuardia = new PosicionGrilla(1, 3);
        Guardia g1 = gestor.getGuardias().get(0);
        for (int i = 0; i < 90 && !g1.getCeldaActual().equals(celdaGuardia); i++) {
            motor.avanzarTick(1.0 / 30.0);
        }
        saboteador.setX(4.5);
        saboteador.setY(1.5);
        motor.encolarComando(new ComandoHabilidadEspecial("P3", Direccion.IZQUIERDA));
        InstantaneaMundo estado = motor.avanzarTick(1.0 / 30.0);

        if (motor.getMapa().getCelda(1, 3) != TipoCelda.PASILLO || estado.getTrampas().size() != 1) {
            throw new AssertionError("El Saboteador pudo encerrar a un guardia.");
        }
        System.out.println("Saboteador sobre un guardia: deja una trampa en vez del muro");
    }
}
