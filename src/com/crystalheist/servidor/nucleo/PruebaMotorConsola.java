package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.excepciones.ExcepcionSalaLlena;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.InstantaneaMundo;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.comun.modelo.TipoCelda;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.entidades.Proyectil;
import com.crystalheist.servidor.modificadores.DecoradorEscudo;
import com.crystalheist.servidor.modificadores.DecoradorVelocidad;
import com.crystalheist.servidor.modos.ModoExtraccion;

/**
 * Prueba por consola de una partida completa en Modo Extraccion, el ingreso
 * a la sala, los muros del Saboteador, el limite de velocidad, la embestida del Tanque,
 * el empate durante la cuenta regresiva, el lugar de los cristales y el giro en pasillos.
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
        probarDatosVaciosAlRegistrar();
        probarMurosDelSaboteador();
        probarBonusAlRomper();
        probarLimiteDeVelocidad();
        probarEmbestidaDescentrada();
        probarEmpateEnExtraccion();
        probarLugarDeLosCristales();
        probarGiroEnPasillo();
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

    private static void probarDatosVaciosAlRegistrar() throws ExcepcionSalaLlena {
        MotorJuego motor = new MotorJuego();
        verificar(tieneDatosInvalidos(motor, null, "Ana") && tieneDatosInvalidos(motor, "   ", "Ana"),
                "se rechaza un id nulo o en blanco");
        verificar(tieneDatosInvalidos(motor, "P1", null) && tieneDatosInvalidos(motor, "P1", ""),
                "se rechaza un nombre nulo o en blanco");
        motor.registrarJugador("P1", "Ana", ClaseHeroe.TIRADOR);
        verificar(motor.getHeroes().size() == 1, "tras los rechazos P1 entra con normalidad");
    }

    private static boolean tieneDatosInvalidos(MotorJuego motor, String id, String nombre) throws ExcepcionSalaLlena {
        try {
            motor.registrarJugador(id, nombre, ClaseHeroe.TIRADOR);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static void probarMurosDelSaboteador() throws ExcepcionSalaLlena {
        MotorJuego motor = crearPartida();
        probarMuro(motor, 18.5, 7.5, Direccion.IZQUIERDA, true, "pasillo libre");

        motor = crearPartida();
        ubicar(motor.getHeroe("P1"), 17.5, 7.5);
        probarMuro(motor, 18.5, 7.5, Direccion.IZQUIERDA, false, "sobre un heroe");

        motor = crearPartida();
        ubicar(motor.getHeroe("P1"), 1.5, 1.5);
        probarMuro(motor, 10.5, 1.5, Direccion.ABAJO, false, "sobre un punto de inicio");

        motor = crearPartida();
        probarMuro(motor, 18.1, 7.5, Direccion.IZQUIERDA, false, "sobre el borde del propio Saboteador");

        // Desde el Nucleo, el cristal inicial siempre esta en una celda vecina.
        motor = crearPartida();
        InstantaneaMundo.InfoCristal cristal = motor.construirInstantanea().getCristales().get(0);
        PosicionGrilla nucleo = motor.getMapa().getPosicionNucleo();
        PosicionGrilla celdaCristal = new PosicionGrilla((int) cristal.getY(), (int) cristal.getX());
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

    private static void probarBonusAlRomper() throws ExcepcionSalaLlena {
        // Los bloques del mapa sirven de control: con 100 intentos es casi imposible que no suelten nada.
        verificar(contarBonusPorDisparo(TipoCelda.MURO_ARTIFICIAL) == 0,
                "100 muros artificiales rotos a disparos no sueltan consumibles");
        verificar(contarBonusPorDisparo(TipoCelda.BLOQUE_DESTRUCTIBLE) > 0,
                "los bloques rotos a disparos si sueltan consumibles");
        verificar(contarBonusPorEmbestida(TipoCelda.MURO_ARTIFICIAL) == 0,
                "100 muros artificiales embestidos no sueltan consumibles");
        verificar(contarBonusPorEmbestida(TipoCelda.BLOQUE_DESTRUCTIBLE) > 0,
                "los bloques embestidos si sueltan consumibles");
    }

    private static int contarBonusPorDisparo(TipoCelda tipo) throws ExcepcionSalaLlena {
        MotorJuego motor = crearPartida();
        for (int i = 0; i < 100; i++) {
            motor.getMapa().setCelda(1, 5, tipo);
            motor.agregarProyectil(new Proyectil("D" + i, "P1", 4.9, 1.5, Direccion.DERECHA, 9.0, 20, false, 1));
            motor.avanzarTick(DT);
            exigirCeldaRota(motor, 1, 5);
        }
        return motor.construirInstantanea().getConsumibles().size();
    }

    private static int contarBonusPorEmbestida(TipoCelda tipo) throws ExcepcionSalaLlena {
        MotorJuego motor = crearPartida();
        Heroe tanque = motor.getHeroe("P2");
        tanque.aplicarDecorador(new DecoradorEscudo(tanque.getEstadisticas(), 60.0));
        motor.encolarComando(new ComandoMover("P2", Direccion.DERECHA));
        for (int i = 0; i < 100; i++) {
            motor.getMapa().setCelda(1, 5, tipo);
            ubicar(tanque, 4.6, 1.5);
            motor.avanzarTick(DT);
            exigirCeldaRota(motor, 1, 5);
        }
        return motor.construirInstantanea().getConsumibles().size();
    }

    private static void probarLimiteDeVelocidad() throws ExcepcionSalaLlena {
        MotorJuego motor = crearPartida();
        Heroe heroe = motor.getHeroe("P1");
        for (int i = 0; i < 3; i++) {
            heroe.aplicarDecorador(new DecoradorVelocidad(heroe.getEstadisticas(), 1.45, 60.0));
        }
        double velocidadMaxima = heroe.getVelocidadBase() * 2.0;
        verificar(heroe.getVelocidadEfectiva() <= velocidadMaxima + 1e-9,
                "3 propulsores no pasan del doble de la velocidad base");

        ubicar(heroe, 1.5, 1.5);
        motor.encolarComando(new ComandoMover("P1", Direccion.DERECHA));
        motor.avanzarTick(1.0);
        double avance = heroe.getX() - 1.5;
        verificar(avance > 0.0 && avance <= velocidadMaxima * 0.05 + 1e-9,
                "un tick de 1.0 s avanza como maximo lo que corresponde a 0.05 s");

        // Bajo (1,7) hay un muro # y luego pasillo: un salto de 2 celdas caeria justo al otro lado.
        double[] tiempos = {0.1, 0.5, 1.0, 2.0 / heroe.getVelocidadEfectiva()};
        motor.encolarComando(new ComandoMover("P1", Direccion.ABAJO));
        for (double dt : tiempos) {
            ubicar(heroe, 7.5, 1.5);
            for (int i = 0; i < 20; i++) {
                motor.avanzarTick(dt);
            }
            verificar(heroe.getY() < 2.0, String.format("con dt=%.2f el heroe no atraviesa el muro", dt));
        }

        ubicar(heroe, 7.5, 1.4);
        boolean avanzo = heroe.mover(Direccion.ABAJO, 2.0, 1.0, motor.getMapa());
        verificar(avanzo && heroe.getY() < 2.0, "mover 2 celdas de golpe avanza solo hasta el muro");
        verificar(!heroe.mover(Direccion.ABAJO, 2.0, 1.0, motor.getMapa()), "pegado al muro mover devuelve false");

        long tick = motor.avanzarTick(DT).getTick();
        verificar(motor.avanzarTick(0.0).getTick() == tick && motor.avanzarTick(-1.0).getTick() == tick,
                "un dt nulo o negativo no avanza la partida");
    }

    private static void probarEmbestidaDescentrada() throws ExcepcionSalaLlena {
        // El centro del Tanque baja por el pasillo (6,10), pero su esquina izquierda toca el bloque (6,9).
        MotorJuego motor = crearPartida();
        Heroe tanque = motor.getHeroe("P2");
        ubicar(tanque, 10.1, 5.5); // Demasiado desviado para que el giro asistido lo acomode.
        motor.encolarComando(new ComandoMover("P2", Direccion.ABAJO));
        avanzar(motor, 15);
        verificar(tanque.getY() < 6.0 && motor.getMapa().getCelda(6, 9) == TipoCelda.BLOQUE_DESTRUCTIBLE,
                "sin escudo el bloque de la esquina detiene al Tanque");

        motor.encolarComando(new ComandoHabilidadEspecial("P2", Direccion.ABAJO));
        avanzar(motor, 15);
        exigirCeldaRota(motor, 6, 9);
        verificar(tanque.getY() > 6.5, "con escudo rompe el bloque de la esquina y avanza");
        verificar(motor.getMapa().getCelda(6, 8) == TipoCelda.BLOQUE_DESTRUCTIBLE
                && motor.getMapa().getCelda(6, 11) == TipoCelda.BLOQUE_DESTRUCTIBLE,
                "la embestida no rompe los bloques que no toca");
    }

    private static void probarEmpateEnExtraccion() throws ExcepcionSalaLlena {
        ModoExtraccion modo = new ModoExtraccion(10, 2.0);
        MotorJuego motor = new MotorJuego(MapaLaberinto.crearMapaPorDefecto(), modo);
        Heroe p1 = motor.registrarJugador("P1", "Ana", ClaseHeroe.TIRADOR);
        Heroe p2 = motor.registrarJugador("P2", "Luis", ClaseHeroe.TANQUE);
        motor.registrarJugador("P3", "Sofi", ClaseHeroe.SABOTEADOR);

        depositar(p2, 10);
        avanzar(motor, 16);
        double tiempoAntes = modo.getTiempoCuentaRegresivaSeg();
        depositar(p1, 10);
        avanzar(motor, 15);
        double transcurrido = tiempoAntes - modo.getTiempoCuentaRegresivaSeg();
        verificar("P2".equals(modo.getIdLiderCuentaRegresiva()) && Math.abs(transcurrido - 0.5) < 1e-6,
                "con empate 10-10 P2 sigue de lider y su cuenta regresiva no se reinicia");

        depositar(p1, 1);
        avanzar(motor, 1);
        verificar("P1".equals(modo.getIdLiderCuentaRegresiva()) && modo.getTiempoCuentaRegresivaSeg() == 2.0,
                "con 11 cristales P1 toma el liderato y empieza su propia cuenta");

        depositar(p2, 1);
        avanzar(motor, 70);
        verificar("P1".equals(motor.getResultado().getIdGanador()), "P2 empata a 11 y aun asi gana P1");
    }

    private static void depositar(Heroe heroe, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            heroe.recogerCristal();
        }
        heroe.depositarCristales();
    }

    private static void probarLugarDeLosCristales() throws ExcepcionSalaLlena {
        MotorJuego motor = crearPartida();
        for (int i = 0; i < 1800; i++) {
            motor.avanzarTick(0.05);
        }
        verificar(contarCristalesEnPasillo(motor) == 14, "el Nucleo genera sus 14 cristales solo en pasillos");

        double[][] lugares = {{10.5, 1.5}, {1.5, 7.5}, {19.5, 7.5}, {10.5, 7.5}};
        String[] nombres = {"la Zona 1", "la Zona 2", "la Zona 3", "el Nucleo"};
        for (int i = 0; i < lugares.length; i++) {
            motor = crearPartida();
            derramarEn(motor, lugares[i][0], lugares[i][1]);
            verificar(contarCristalesEnPasillo(motor) == 8, "los cristales derramados en " + nombres[i] + " caen en pasillos");
        }

        motor = crearPartida();
        PosicionGrilla nucleo = motor.getMapa().getPosicionNucleo();
        for (Direccion dir : Direccion.values()) {
            PosicionGrilla vecina = nucleo.desplazar(dir);
            if (!vecina.equals(nucleo)) {
                motor.getMapa().setCelda(vecina.getFila(), vecina.getColumna(), TipoCelda.MURO_ARTIFICIAL);
            }
        }
        int antes = contarCristalesEnPasillo(motor);
        derramarEn(motor, 10.5, 7.5);
        verificar(contarCristalesEnPasillo(motor) == antes + 6, "encerrado en el Nucleo, tampoco caen encima de el");
    }

    private static void derramarEn(MotorJuego motor, double x, double y) {
        Heroe heroe = motor.getHeroe("P1");
        ubicar(heroe, x, y);
        for (int i = 0; i < 6; i++) {
            heroe.recogerCristal();
        }
        motor.aplicarDanioExterno("P1", heroe.getHpMaximo());
    }

    private static int contarCristalesEnPasillo(MotorJuego motor) {
        int cantidad = 0;
        for (InstantaneaMundo.InfoCristal cristal : motor.construirInstantanea().getCristales()) {
            if (motor.getMapa().getCelda((int) cristal.getY(), (int) cristal.getX()) == TipoCelda.PASILLO) {
                cantidad++;
            }
        }
        return cantidad;
    }

    private static void probarGiroEnPasillo() throws ExcepcionSalaLlena {
        // El heroe va por la fila 1 y baja por el pasillo de la columna 5, con muros # a los lados.
        verificar(bajarDesde(5.25).getY() > 2.5, "gira aunque venga 0.25 celdas a la izquierda");
        verificar(bajarDesde(5.75).getY() > 2.5, "gira aunque venga 0.25 celdas a la derecha");
        verificar(bajarDesde(5.1).getY() < 2.0, "con un desvio de 0.40 no se acomoda solo");
        verificar(bajarDesde(7.25).getX() == 7.25, "frente a un muro cerrado no se desliza");
    }

    private static Heroe bajarDesde(double x) throws ExcepcionSalaLlena {
        MotorJuego motor = crearPartida();
        Heroe heroe = motor.getHeroe("P1");
        ubicar(heroe, x, 1.5);
        motor.encolarComando(new ComandoMover("P1", Direccion.ABAJO));
        avanzar(motor, 15);
        return heroe;
    }

    private static void avanzar(MotorJuego motor, int ticks) {
        for (int i = 0; i < ticks; i++) {
            motor.avanzarTick(DT);
        }
    }

    private static void exigirCeldaRota(MotorJuego motor, int fila, int columna) {
        if (motor.getMapa().getCelda(fila, columna) != TipoCelda.PASILLO) {
            throw new AssertionError("Fallo: la celda (" + fila + "," + columna + ") debio romperse");
        }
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
