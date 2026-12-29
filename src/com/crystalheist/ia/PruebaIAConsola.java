package com.crystalheist.ia;

import com.crystalheist.comun.excepciones.ExcepcionSalaLlena;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.ModoGuardia;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.comun.modelo.TipoCelda;
import com.crystalheist.comun.modelo.TipoConsumible;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.entidades.Tirador;
import com.crystalheist.servidor.modificadores.AplicadorConsumiblesDecorador;
import com.crystalheist.servidor.nucleo.ComandoHabilidadEspecial;
import com.crystalheist.servidor.nucleo.InstantaneaMundo;
import com.crystalheist.servidor.nucleo.MapaLaberinto;
import com.crystalheist.servidor.nucleo.MotorJuego;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Prueba por consola de los guardias (rutas, vision, persecucion y giro en esquinas)
 * y de los efectos de los consumibles.
 */
public final class PruebaIAConsola {

    private static final double DT = 1.0 / 30.0;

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
        probarVision();
        probarObjetivoEncerrado(0);
        probarObjetivoEncerrado(3);
        probarIgnoradoNoTapaAOtro();
        probarObjetivoEnMismaCelda();
        probarMuroEnRutaDePatrulla();
        probarBuffsEnInstantanea();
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

    private static void probarVision() {
        MapaLaberinto mapa = MapaLaberinto.crearMapaPorDefecto();
        Guardia guardia = new Guardia("G", new PosicionGrilla(1, 7), null, 0, null);

        // Entre (1,7) y (3,7) esta el muro # de la celda (2,7).
        Heroe trasMuro = new Tirador("P1", "Ana", 0, new PosicionGrilla(3, 7));
        verificar(!detecta(guardia, mapa, trasMuro), "a 2 celdas tras un muro y sin cristales no lo detecta");
        trasMuro.recogerCristal();
        verificar(detecta(guardia, mapa, trasMuro), "a 2 celdas tras un muro y con un cristal lo delata el brillo");
        new AplicadorConsumiblesDecorador().aplicar(trasMuro, TipoConsumible.CAMUFLAJE);
        verificar(!detecta(guardia, mapa, trasMuro), "con Camuflaje no lo detecta ni con cristales");

        Heroe enPasillo = new Tirador("P2", "Luis", 1, new PosicionGrilla(1, 4));
        verificar(detecta(guardia, mapa, enPasillo), "a 3 celdas con la vista despejada lo detecta");
        mapa.colocarMuroArtificial(new PosicionGrilla(1, 5));
        verificar(!detecta(guardia, mapa, enPasillo), "un muro artificial tambien tapa la vista");

        mapa.destruirBloque(1, 5);
        enPasillo.setX(2.5);
        verificar(!detecta(guardia, mapa, enPasillo), "a 5 celdas sin cristales queda fuera de rango");
        enPasillo.recogerCristal();
        enPasillo.recogerCristal();
        verificar(detecta(guardia, mapa, enPasillo), "a 5 celdas con 2 cristales lo detecta");
    }

    private static boolean detecta(Guardia guardia, MapaLaberinto mapa, Heroe heroe) {
        List<Heroe> heroes = new ArrayList<>();
        heroes.add(heroe);
        return guardia.buscarObjetivoVisible(mapa, heroes, 0.0) == heroe;
    }

    /**
     * Encierra al objetivo en plena persecucion. Con cristales es mas dificil,
     * porque el guardia lo sigue notando a traves de los muros.
     */
    private static void probarObjetivoEncerrado(int cristales) throws ExcepcionSalaLlena {
        MotorJuego motor = new MotorJuego();
        MapaLaberinto mapa = motor.getMapa();
        Heroe heroe = motor.registrarJugador("P1", "Ana", ClaseHeroe.TIRADOR);
        heroe.setX(4.5);
        heroe.setY(1.5);
        for (int i = 0; i < cristales; i++) {
            heroe.recogerCristal();
        }
        BuscadorConContador buscador = new BuscadorConContador();
        Guardia guardia = new Guardia("G", new PosicionGrilla(1, 1), mapa.getPuntosPatrulla(), 1, buscador);
        String caso = "objetivo encerrado con " + cristales + " cristales: ";

        guardia.actualizarIA(mapa, motor.getHeroes(), motor, DT);
        verificar(guardia.getModoActual() == ModoGuardia.PERSECUCION, caso + "primero lo persigue");
        mapa.colocarMuroArtificial(new PosicionGrilla(1, 3));
        mapa.colocarMuroArtificial(new PosicionGrilla(1, 5));

        int ticks = 0;
        while (guardia.getModoActual() == ModoGuardia.PERSECUCION && ticks < 90) {
            guardia.actualizarIA(mapa, motor.getHeroes(), motor, DT);
            ticks++;
        }
        // Si se rindiera antes de 0.25 s, estaria buscando ruta en cada tick.
        boolean espero = ticks * DT >= 0.25;
        verificar(guardia.getModoActual() == ModoGuardia.PATRULLAJE && buscador.getBusquedas() <= 2 && espero,
                caso + "vuelve a patrullar en " + ticks + " ticks y " + buscador.getBusquedas() + " busquedas");

        Set<PosicionGrilla> visitadas = new HashSet<>();
        for (int i = 0; i < 300; i++) {
            guardia.actualizarIA(mapa, motor.getHeroes(), motor, DT);
            visitadas.add(guardia.getCeldaActual());
        }
        verificar(visitadas.size() >= 8, caso + "patrulla " + visitadas.size() + " celdas en 10 s");
    }

    private static void probarIgnoradoNoTapaAOtro() throws ExcepcionSalaLlena {
        MotorJuego motor = new MotorJuego();
        MapaLaberinto mapa = motor.getMapa();
        Guardia guardia = new Guardia("G", new PosicionGrilla(1, 5), mapa.getPuntosPatrulla(), 1, null);

        // A esta encerrado a 2 celdas y lo delata su cristal; B esta a 4, en el mismo pasillo del guardia.
        Heroe a = motor.registrarJugador("A", "Ana", ClaseHeroe.TIRADOR);
        a.setX(5.5);
        a.setY(3.5);
        a.recogerCristal();
        mapa.colocarMuroArtificial(new PosicionGrilla(2, 5));
        mapa.colocarMuroArtificial(new PosicionGrilla(4, 5));
        Heroe b = motor.registrarJugador("B", "Luis", ClaseHeroe.TANQUE);
        b.setX(9.5);
        b.setY(1.5);

        guardia.actualizarIA(mapa, motor.getHeroes(), motor, DT);
        verificar("A".equals(guardia.getIdObjetivo()), "primero persigue a A, que esta mas cerca");
        for (int i = 0; i < 15; i++) {
            guardia.actualizarIA(mapa, motor.getHeroes(), motor, DT);
        }
        verificar("B".equals(guardia.getIdObjetivo()), "al no poder llegar a A, detecta y persigue a B");
        for (int i = 0; i < 60; i++) {
            guardia.actualizarIA(mapa, motor.getHeroes(), motor, DT);
        }
        verificar(b.getHp() < b.getHpMaximo(), "el guardia alcanza a B y lo golpea");
    }

    private static void probarObjetivoEnMismaCelda() throws ExcepcionSalaLlena {
        MotorJuego motor = new MotorJuego();
        Heroe heroe = motor.registrarJugador("P1", "Ana", ClaseHeroe.TIRADOR);
        BuscadorConContador buscador = new BuscadorConContador();
        Guardia guardia = new Guardia("G", new PosicionGrilla(5, 10), null, 0, buscador);
        // Comparten la celda (5,10), cada uno en un borde y sin llegar a tocarse.
        guardia.setX(10.02);
        heroe.setX(10.95);
        heroe.setY(5.5);

        for (int i = 0; i < 10; i++) {
            guardia.actualizarIA(motor.getMapa(), motor.getHeroes(), motor, DT);
        }
        verificar(heroe.getHp() < heroe.getHpMaximo() && buscador.getBusquedas() == 0,
                "en la misma celda se acerca y golpea sin buscar ruta");
    }

    private static void probarMuroEnRutaDePatrulla() {
        MotorJuego motor = new MotorJuego();
        MapaLaberinto mapa = motor.getMapa();
        Guardia guardia = new Guardia("G", new PosicionGrilla(1, 1), mapa.getPuntosPatrulla(), 1, null);

        // Va por la fila 1 hacia la otra esquina y le cierran el paso en (1,5).
        guardia.actualizarIA(mapa, motor.getHeroes(), motor, DT);
        mapa.colocarMuroArtificial(new PosicionGrilla(1, 5));

        int ticksQuieto = 0;
        int maximoQuieto = 0;
        Set<PosicionGrilla> visitadas = new HashSet<>();
        for (int i = 0; i < 600; i++) {
            double x = guardia.getX();
            double y = guardia.getY();
            guardia.actualizarIA(mapa, motor.getHeroes(), motor, DT);
            ticksQuieto = (x == guardia.getX() && y == guardia.getY()) ? ticksQuieto + 1 : 0;
            maximoQuieto = Math.max(maximoQuieto, ticksQuieto);
            visitadas.add(guardia.getCeldaActual());
        }
        verificar(visitadas.contains(new PosicionGrilla(1, 4)) && maximoQuieto <= 3 && visitadas.size() >= 15,
                "con un muro en su ruta de patrulla busca otro camino (" + visitadas.size() + " celdas en 20 s)");
    }

    private static void probarBuffsEnInstantanea() throws ExcepcionSalaLlena {
        MotorJuego motor = new MotorJuego();
        Heroe heroe = motor.registrarJugador("P1", "Ana", ClaseHeroe.TIRADOR);
        InstantaneaMundo.InfoHeroe info = motor.construirInstantanea().getHeroes().get(0);
        verificar(!info.tieneVelocidadAumentada() && !info.tieneSupercargaActiva() && !info.tieneCamuflajeActivo()
                && info.getEnfriamientoEspecialMaximo() == 5.0,
                "la instantanea trae la recarga maxima y ningun efecto al inicio");

        AplicadorConsumiblesDecorador aplicador = new AplicadorConsumiblesDecorador();
        aplicador.aplicar(heroe, TipoConsumible.PROPULSOR_VELOCIDAD);
        info = motor.construirInstantanea().getHeroes().get(0);
        verificar(info.tieneVelocidadAumentada() && !info.tieneSupercargaActiva() && !info.tieneCamuflajeActivo(),
                "con el Propulsor solo marca la velocidad");

        aplicador.aplicar(heroe, TipoConsumible.SUPERCARGADOR);
        info = motor.construirInstantanea().getHeroes().get(0);
        verificar(info.tieneSupercargaActiva() && !info.tieneCamuflajeActivo(), "con el Supercargador marca la supercarga");

        aplicador.aplicar(heroe, TipoConsumible.CAMUFLAJE);
        info = motor.construirInstantanea().getHeroes().get(0);
        verificar(info.tieneVelocidadAumentada() && info.tieneSupercargaActiva() && info.tieneCamuflajeActivo(),
                "con los tres consumibles marca los tres efectos");

        heroe.actualizarTemporizadores(10.0);
        info = motor.construirInstantanea().getHeroes().get(0);
        verificar(!info.tieneVelocidadAumentada() && !info.tieneSupercargaActiva() && !info.tieneCamuflajeActivo(),
                "al vencer los efectos se apagan los indicadores");
    }

    private static void verificar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError("Fallo: " + descripcion);
        }
        System.out.println("OK: " + descripcion);
    }

    /**
     * BFS que ademas cuenta cuantas veces se uso.
     */
    private static class BuscadorConContador extends BuscadorRutasBFS {

        private int busquedas = 0;

        public int getBusquedas() {
            return busquedas;
        }

        @Override
        public List<PosicionGrilla> calcularRuta(MapaLaberinto mapa, PosicionGrilla origen, PosicionGrilla destino) {
            busquedas++;
            return super.calcularRuta(mapa, origen, destino);
        }
    }
}
