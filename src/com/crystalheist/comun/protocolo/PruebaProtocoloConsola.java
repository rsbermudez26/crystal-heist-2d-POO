package com.crystalheist.comun.protocolo;

import com.crystalheist.comun.excepciones.ExcepcionAccionInvalida;
import com.crystalheist.comun.excepciones.ExcepcionMensajeProtocolo;
import com.crystalheist.comun.excepciones.ExcepcionSalaLlena;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.FaseJuego;
import com.crystalheist.comun.modelo.InstantaneaMundo;
import com.crystalheist.comun.modelo.ResultadoPartida;
import com.crystalheist.comun.modelo.TipoCelda;
import com.crystalheist.comun.modelo.TipoConsumible;
import com.crystalheist.ia.GestorGuardiasIA;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.entidades.Proyectil;
import com.crystalheist.servidor.modificadores.AplicadorConsumiblesDecorador;
import com.crystalheist.servidor.nucleo.MotorJuego;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Prueba por consola del protocolo: cada mensaje debe volver igual despues de convertirlo
 * en texto, y las lineas corruptas deben rechazarse. Usa el motor solo para obtener una partida real.
 */
public final class PruebaProtocoloConsola {

    private static final double DT = 1.0 / 30.0;
    private static final AdaptadorMensajesSocket ADAPTADOR = new AdaptadorMensajesSocket();

    private PruebaProtocoloConsola() {
    }

    public static void main(String[] args)
            throws ExcepcionMensajeProtocolo, ExcepcionSalaLlena, ExcepcionAccionInvalida {
        probarMensajesDelCliente();
        probarMensajesDelServidor();
        probarTextosPeligrosos();
        probarEstadoCompleto();
        probarEstadoVacioYFinal();
        probarIdiomas();
        probarLineasInvalidas();
    }

    private static void probarMensajesDelCliente() throws ExcepcionMensajeProtocolo {
        String linea = ADAPTADOR.serializarUnirse(new MensajeUnirse("Ana", ClaseHeroe.TANQUE));
        MensajeUnirse unirse = ADAPTADOR.interpretarUnirse(linea);
        verificar(linea.equals("UNIRSE|Ana|TANQUE") && unirse.getNombreJugador().equals("Ana")
                && unirse.getClaseHeroe() == ClaseHeroe.TANQUE, linea);

        for (TipoAccionRed accion : TipoAccionRed.values()) {
            for (Direccion direccion : Direccion.values()) {
                if (accion.admiteDireccion(direccion)) {
                    linea = ADAPTADOR.serializarComando(new MensajeComando(accion, direccion));
                    MensajeComando comando = ADAPTADOR.interpretarComando(linea);
                    verificar(linea.equals("CMD|" + accion + "|" + direccion)
                            && comando.getAccion() == accion && comando.getDireccion() == direccion, linea);
                }
            }
        }

        linea = ADAPTADOR.serializarPing(1767052800123L);
        verificar(linea.equals("PING|1767052800123") && ADAPTADOR.interpretarPing(linea) == 1767052800123L, linea);
    }

    private static void probarMensajesDelServidor() throws ExcepcionMensajeProtocolo {
        String linea = ADAPTADOR.serializarPong(1767052800123L);
        verificar(linea.equals("PONG|1767052800123") && ADAPTADOR.interpretarPong(linea) == 1767052800123L, linea);

        linea = ADAPTADOR.serializarBienvenido(new MensajeBienvenido("P1", 2, 3, "###.C#"));
        MensajeBienvenido bienvenido = ADAPTADOR.interpretarBienvenido(linea);
        verificar(linea.equals("BIENVENIDO|P1|2|3|###.C#") && bienvenido.getIdJugador().equals("P1")
                && bienvenido.getFilas() == 2 && bienvenido.getColumnas() == 3
                && bienvenido.getCeldasSerializadas().equals("###.C#"), linea);

        List<JugadorSala> jugadores = new ArrayList<>();
        linea = ADAPTADOR.serializarSala(new MensajeSala(3, jugadores));
        verificar(linea.equals("SALA|0|3|") && ADAPTADOR.interpretarSala(linea).getConectados() == 0, linea);
        jugadores.add(new JugadorSala("P1", "Ana", ClaseHeroe.TIRADOR));
        jugadores.add(new JugadorSala("P2", "Luis", ClaseHeroe.TANQUE));
        linea = ADAPTADOR.serializarSala(new MensajeSala(3, jugadores));
        MensajeSala sala = ADAPTADOR.interpretarSala(linea);
        JugadorSala segundo = sala.getJugadores().get(1);
        verificar(linea.equals("SALA|2|3|P1,Ana,TIRADOR;P2,Luis,TANQUE") && sala.getConectados() == 2
                && sala.getRequeridos() == 3 && segundo.getId().equals("P2") && segundo.getNombre().equals("Luis")
                && segundo.getClase() == ClaseHeroe.TANQUE, linea);

        linea = ADAPTADOR.serializarEvento(new MensajeEvento("ELIMINADO", "Ana fue eliminada"));
        MensajeEvento evento = ADAPTADOR.interpretarEvento(linea);
        verificar(linea.equals("EVENTO|ELIMINADO|Ana fue eliminada") && evento.getTipo().equals("ELIMINADO")
                && evento.getDetalle().equals("Ana fue eliminada"), linea);

        linea = ADAPTADOR.serializarError(new MensajeError("SALA_LLENA", "La sala ya esta llena"));
        MensajeError error = ADAPTADOR.interpretarError(linea);
        verificar(linea.equals("ERROR|SALA_LLENA|La sala ya esta llena") && error.getCodigo().equals("SALA_LLENA")
                && error.getMensaje().equals("La sala ya esta llena"), linea);

        linea = ADAPTADOR.serializarFin(ResultadoPartida.victoria("P2", "Luis", "Extrajo 10 cristales"));
        ResultadoPartida fin = ADAPTADOR.interpretarFin(linea);
        verificar(linea.equals("FIN|P2|Luis|Extrajo 10 cristales") && fin.estaFinalizada()
                && fin.getIdGanador().equals("P2") && fin.getNombreGanador().equals("Luis")
                && fin.getMotivo().equals("Extrajo 10 cristales"), linea);
        verificar(ADAPTADOR.interpretarTipo(linea) == TipoMensaje.FIN, "interpretarTipo reconoce el mensaje FIN");
    }

    private static void probarTextosPeligrosos() throws ExcepcionMensajeProtocolo {
        String nombre = "Ana|Luis;x,y\r\nCMD|MOVER|ARRIBA";
        String linea = ADAPTADOR.serializarUnirse(new MensajeUnirse(nombre, ClaseHeroe.TIRADOR));
        verificar(linea.equals("UNIRSE|Ana Luis x.y  CMD MOVER ARRIBA|TIRADOR"), "nombre peligroso -> " + linea);
        verificar(ADAPTADOR.interpretarUnirse(linea).getNombreJugador().equals("Ana Luis x.y  CMD MOVER ARRIBA"),
                "el nombre limpio se interpreta completo");

        List<JugadorSala> jugadores = new ArrayList<>();
        jugadores.add(new JugadorSala("P1", nombre, ClaseHeroe.TIRADOR));
        jugadores.add(new JugadorSala("P2", "Jose Nunez", ClaseHeroe.TANQUE));
        MensajeSala sala = ADAPTADOR.interpretarSala(ADAPTADOR.serializarSala(new MensajeSala(3, jugadores)));
        verificar(sala.getConectados() == 2 && sala.getJugadores().get(1).getNombre().equals("Jose Nunez"),
                "un nombre peligroso no rompe la lista de la sala");

        linea = ADAPTADOR.serializarError(new MensajeError("ACCION_INVALIDA", "En recarga (5,0 s)."));
        verificar(ADAPTADOR.interpretarError(linea).getMensaje().equals("En recarga (5.0 s)."), linea);
    }

    /**
     * Partida real con al menos un elemento de cada tipo y un efecto distinto en cada heroe.
     */
    private static MotorJuego crearPartidaCompleta() throws ExcepcionSalaLlena, ExcepcionAccionInvalida {
        MotorJuego motor = new MotorJuego();
        motor.setControladorGuardias(new GestorGuardiasIA(motor.getMapa()));
        Heroe tirador = motor.registrarJugador("P1", "Ana", ClaseHeroe.TIRADOR);
        Heroe tanque = motor.registrarJugador("P2", "Luis", ClaseHeroe.TANQUE);
        Heroe saboteador = motor.registrarJugador("P3", "Sofi", ClaseHeroe.SABOTEADOR);

        AplicadorConsumiblesDecorador aplicador = new AplicadorConsumiblesDecorador();
        aplicador.aplicar(tirador, TipoConsumible.PROPULSOR_VELOCIDAD);
        aplicador.aplicar(tirador, TipoConsumible.CAMUFLAJE);
        aplicador.aplicar(saboteador, TipoConsumible.SUPERCARGADOR);
        saboteador.recogerCristal();
        saboteador.recogerCristal();
        tanque.recibirDanio(37);
        tanque.intentarUsarEspecial(motor, Direccion.DERECHA);
        saboteador.intentarUsarEspecial(motor, Direccion.DERECHA); // Es una Zona de Escape: deja una trampa.

        // Se rompe el mismo bloque hasta que suelte algun consumible.
        for (int i = 0; i < 200 && motor.construirInstantanea().getConsumibles().isEmpty(); i++) {
            motor.getMapa().setCelda(13, 5, TipoCelda.BLOQUE_DESTRUCTIBLE);
            motor.agregarProyectil(new Proyectil("D" + i, "P1", 4.9, 13.5, Direccion.DERECHA, 9.0, 20, false, 1));
            motor.avanzarTick(DT);
        }
        motor.agregarProyectil(new Proyectil("N", "P1", 3.1, 1.5, Direccion.DERECHA, 9.0, 20, false, 1));
        motor.agregarProyectil(new Proyectil("E", "P1", 2.3, 13.5, Direccion.DERECHA, 13.5, 35, true, 3));
        motor.avanzarTick(DT);
        return motor;
    }

    private static void probarEstadoCompleto()
            throws ExcepcionMensajeProtocolo, ExcepcionSalaLlena, ExcepcionAccionInvalida {
        MotorJuego motor = crearPartidaCompleta();
        InstantaneaMundo original = motor.construirInstantanea();
        verificar(original.getHeroes().size() == 3 && original.getGuardias().size() == 2
                && !original.getCristales().isEmpty() && original.getProyectiles().size() == 2
                && original.getTrampas().size() == 1 && !original.getConsumibles().isEmpty(),
                "la partida de prueba tiene elementos de todos los tipos");

        String linea = ADAPTADOR.serializarEstado(original);
        System.out.println(linea);
        verificar(describir(ADAPTADOR.interpretarEstado(linea)).equals(describir(original)),
                "ESTADO completo vuelve igual, con todos sus decimales (" + linea.length() + " caracteres)");

        // Un heroe eliminado y el lider de la cuenta regresiva cambian varios campos mas.
        motor.getHeroe("P1").recibirDanio(500);
        Heroe tanque = motor.getHeroe("P2");
        for (int i = 0; i < 10; i++) {
            tanque.recogerCristal();
        }
        tanque.depositarCristales();
        InstantaneaMundo conCuenta = null;
        boolean igualesSiempre = true;
        for (int i = 0; i < 100; i++) {
            conCuenta = motor.avanzarTick(DT);
            InstantaneaMundo recibida = ADAPTADOR.interpretarEstado(ADAPTADOR.serializarEstado(conCuenta));
            igualesSiempre = igualesSiempre && describir(recibida).equals(describir(conCuenta));
        }
        verificar(conCuenta.getFase() == FaseJuego.CUENTA_REGRESIVA && "P2".equals(conCuenta.getIdLiderCuenta())
                && igualesSiempre, "ESTADO vuelve igual en 100 ticks seguidos con cuenta regresiva");
    }

    private static void probarEstadoVacioYFinal()
            throws ExcepcionMensajeProtocolo, ExcepcionSalaLlena, ExcepcionAccionInvalida {
        InstantaneaMundo vacia = new MotorJuego().construirInstantanea();
        String linea = ADAPTADOR.serializarEstado(vacia);
        InstantaneaMundo recibida = ADAPTADOR.interpretarEstado(linea);
        verificar(linea.endsWith("||||||") && describir(recibida).equals(describir(vacia))
                && recibida.getIdLiderCuenta() == null && recibida.getHeroes().isEmpty(),
                "ESTADO con todas las listas vacias vuelve igual");

        MotorJuego motor = crearPartidaCompleta();
        Heroe saboteador = motor.getHeroe("P3");
        for (int i = 0; i < 10; i++) {
            saboteador.recogerCristal();
        }
        saboteador.depositarCristales();
        for (int i = 0; i < 300 && !motor.getResultado().estaFinalizada(); i++) {
            motor.avanzarTick(DT);
        }
        InstantaneaMundo terminada = motor.construirInstantanea();
        recibida = ADAPTADOR.interpretarEstado(ADAPTADOR.serializarEstado(terminada));
        verificar(recibida.getResultado().estaFinalizada() && "P3".equals(recibida.getResultado().getIdGanador())
                && describir(recibida).equals(describir(terminada)), "ESTADO de una partida terminada vuelve igual");
    }

    /**
     * Junta todos los datos de la instantanea para poder comparar dos.
     */
    private static String describir(InstantaneaMundo m) {
        StringBuilder sb = new StringBuilder();
        ResultadoPartida r = m.getResultado();
        sb.append(m.getTick() + " " + m.getTipoModo() + " " + m.getFase() + " " + m.getCuentaRegresivaSeg()
                + " " + m.getIdLiderCuenta() + " " + r.estaFinalizada() + " " + r.getIdGanador()
                + " " + r.getNombreGanador() + " " + r.getMotivo() + " " + m.getFilas() + " " + m.getColumnas()
                + " " + m.getCeldasSerializadas());
        for (InstantaneaMundo.InfoHeroe h : m.getHeroes()) {
            sb.append("\nHeroe " + h.getId() + " " + h.getNombre() + " " + h.getIndiceJugador() + " " + h.getClase()
                    + " " + h.getX() + " " + h.getY() + " " + h.getOrientacion() + " " + h.getHp()
                    + " " + h.getHpMaximo() + " " + h.getCristalesLlevados() + " " + h.getCristalesDepositados()
                    + " " + h.getRadioBrillo() + " " + h.getEnfriamientoEspecial()
                    + " " + h.getEnfriamientoEspecialMaximo() + " " + h.getTiempoReaparicion() + " " + h.estaVivo()
                    + " " + h.tieneEscudoActivo() + " " + h.tieneVelocidadAumentada()
                    + " " + h.tieneSupercargaActiva() + " " + h.tieneCamuflajeActivo());
        }
        for (InstantaneaMundo.InfoGuardia g : m.getGuardias()) {
            sb.append("\nGuardia " + g.getId() + " " + g.getX() + " " + g.getY() + " " + g.getModo());
        }
        for (InstantaneaMundo.InfoCristal c : m.getCristales()) {
            sb.append("\nCristal " + c.getId() + " " + c.getX() + " " + c.getY());
        }
        for (InstantaneaMundo.InfoProyectil p : m.getProyectiles()) {
            sb.append("\nProyectil " + p.getId() + " " + p.getIdPropietario() + " " + p.getX() + " " + p.getY()
                    + " " + p.esPerforante());
        }
        for (InstantaneaMundo.InfoTrampa t : m.getTrampas()) {
            sb.append("\nTrampa " + t.getId() + " " + t.getIdPropietario() + " " + t.getX() + " " + t.getY());
        }
        for (InstantaneaMundo.InfoConsumible c : m.getConsumibles()) {
            sb.append("\nConsumible " + c.getId() + " " + c.getTipo() + " " + c.getX() + " " + c.getY());
        }
        return sb.toString();
    }

    private static void probarIdiomas()
            throws ExcepcionMensajeProtocolo, ExcepcionSalaLlena, ExcepcionAccionInvalida {
        InstantaneaMundo original = crearPartidaCompleta().construirInstantanea();
        Locale idiomaInicial = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("es-VE"));
        String enEspanol = ADAPTADOR.serializarEstado(original);
        Locale.setDefault(Locale.US);
        String enIngles = ADAPTADOR.serializarEstado(original);
        InstantaneaMundo recibida = ADAPTADOR.interpretarEstado(enEspanol);
        Locale.setDefault(idiomaInicial);
        verificar(enEspanol.equals(enIngles) && describir(recibida).equals(describir(original)),
                "una PC en espanol y otra en ingles generan la misma linea");
    }

    private static void probarLineasInvalidas()
            throws ExcepcionSalaLlena, ExcepcionAccionInvalida {
        String[] lineas = {
            null,
            "",
            "   ",
            "SALTAR|1",
            "unirse|Ana|TIRADOR",
            "UNIRSE|Ana",
            "UNIRSE||TIRADOR",
            "UNIRSE|;;|TIRADOR",
            "UNIRSE|Ana|MAGO",
            "UNIRSE|Ana|TIRADOR|extra",
            "CMD|VOLAR|ARRIBA",
            "CMD|MOVER|DIAGONAL",
            "CMD|MOVER",
            "CMD|DISPARAR|NINGUNA",
            "PING|abc",
            "PING|",
            "PING|1\nPING|2",
            "BIENVENIDO|P1|2|x|###.C#",
            "BIENVENIDO|P1|2|3|###.C",
            "BIENVENIDO|P1|2|3|###?C#",
            "SALA|2|3|P1,Ana,TIRADOR",
            "SALA|1|3|P1,Ana",
            "ERROR|SALA_LLENA",
            "FIN|P1|Ana"
        };
        for (String linea : lineas) {
            verificar(esRechazada(linea), "rechaza " + (linea == null ? "null" : "'" + linea.replace("\n", "\\n") + "'"));
        }

        String estado = ADAPTADOR.serializarEstado(crearPartidaCompleta().construirInstantanea());
        String[] campos = estado.split("\\|", -1);
        verificar(esRechazada(estado.substring(0, estado.lastIndexOf('|'))), "rechaza un ESTADO truncado");
        verificar(esRechazada(estado.replace("|" + campos[4] + "|", "|0,0|")), "rechaza un decimal con coma");
        verificar(esRechazada(estado.replace("|" + campos[4] + "|", "|NaN|")), "rechaza un decimal NaN");
        verificar(esRechazada(estado.replace("EN_CURSO", "PAUSA")), "rechaza una fase desconocida");
        verificar(esRechazada(estado.replace(",TANQUE,", ",")), "rechaza un heroe con un dato menos");
        verificar(esRechazada(estado + ";"), "rechaza un elemento vacio en una lista");
    }

    /**
     * Interpreta la linea segun su tipo, como hara quien la reciba por el socket.
     */
    private static boolean esRechazada(String linea) {
        try {
            switch (ADAPTADOR.interpretarTipo(linea)) {
                case UNIRSE:
                    ADAPTADOR.interpretarUnirse(linea);
                    break;
                case CMD:
                    ADAPTADOR.interpretarComando(linea);
                    break;
                case PING:
                    ADAPTADOR.interpretarPing(linea);
                    break;
                case BIENVENIDO:
                    ADAPTADOR.interpretarBienvenido(linea);
                    break;
                case SALA:
                    ADAPTADOR.interpretarSala(linea);
                    break;
                case ESTADO:
                    ADAPTADOR.interpretarEstado(linea);
                    break;
                case EVENTO:
                    ADAPTADOR.interpretarEvento(linea);
                    break;
                case ERROR:
                    ADAPTADOR.interpretarError(linea);
                    break;
                case FIN:
                    ADAPTADOR.interpretarFin(linea);
                    break;
                case PONG:
                    ADAPTADOR.interpretarPong(linea);
                    break;
                default:
                    break;
            }
            return false;
        } catch (ExcepcionMensajeProtocolo e) {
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
}
