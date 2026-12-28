package com.crystalheist.ia;

import com.crystalheist.comun.excepciones.ExcepcionSalaLlena;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.comun.modelo.TipoConsumible;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.modificadores.AplicadorConsumiblesDecorador;
import com.crystalheist.servidor.nucleo.MapaLaberinto;
import com.crystalheist.servidor.nucleo.MotorJuego;

import java.util.List;

/**
 * Prueba por consola para verificar pathfinding BFS dinamico, transicion
 * de estados de los Guardias IA (Patrullaje <-> Persecucion), danio por colision
 * y los 4 consumibles con patron Decorator.
 */
public final class PruebaIAConsola {

    private PruebaIAConsola() {
    }

    public static void main(String[] args) throws ExcepcionSalaLlena {
        MapaLaberinto mapa = MapaLaberinto.crearMapaPorDefecto();
        BuscadorRutasBFS bfs = new BuscadorRutasBFS();

        // 1. Verificar BFS y desvio ante muro artificial del Saboteador
        PosicionGrilla origen = new PosicionGrilla(1, 1);
        PosicionGrilla destino = new PosicionGrilla(1, 6);
        List<PosicionGrilla> rutaInicial = bfs.calcularRuta(mapa, origen, destino);
        System.out.println("Ruta BFS inicial (pasos): " + rutaInicial.size() + " -> " + rutaInicial);

        mapa.colocarMuroArtificial(new PosicionGrilla(1, 3));
        List<PosicionGrilla> rutaDesviada = bfs.calcularRuta(mapa, origen, destino);
        System.out.println("Ruta BFS tras muro en (1,3): " + rutaDesviada.size() + " -> " + rutaDesviada);

        // 2. Verificar Guardia IA (Patrullaje -> Persecucion -> Camuflaje -> Patrullaje)
        MotorJuego motor = new MotorJuego(MapaLaberinto.crearMapaPorDefecto(), new com.crystalheist.servidor.modos.ModoExtraccion());
        GestorGuardiasIA gestor = new GestorGuardiasIA(motor.getMapa());
        AplicadorConsumiblesDecorador aplicador = new AplicadorConsumiblesDecorador();
        motor.setControladorGuardias(gestor);
        motor.setAplicadorConsumibles(aplicador);

        Heroe p1 = motor.registrarJugador("P1", "Ana", ClaseHeroe.TIRADOR);
        p1.setX(4.5);
        p1.setY(1.5); // En el corredor superior cerca de G1 en (1,1)
        motor.iniciarPartida();

        Guardia g1 = gestor.getGuardias().get(0);
        System.out.println("Modo inicial G1: " + g1.getModoActual());

        motor.avanzarTick(1.0 / 30.0);
        System.out.println("Tras ver a P1 en (1,4): " + g1.getModoActual() + " | objetivo=" + g1.getIdObjetivo());

        // Simular persecucion hasta colisionar
        for (int i = 0; i < 60; i++) {
            motor.avanzarTick(1.0 / 30.0);
        }
        System.out.println("Tras 2s de persecucion: G1=("
                + String.format("%.2f,%.2f", g1.getX(), g1.getY())
                + ") | HP P1=" + p1.getHp() + "/" + p1.getHpMaximo());

        // Probar los 4 consumibles (Decorator + Pocion)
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
}
