package com.crystalheist.servidor.red;

import com.crystalheist.comun.excepciones.ExcepcionMensajeProtocolo;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.FaseJuego;
import com.crystalheist.comun.modelo.InstantaneaMundo;
import com.crystalheist.comun.modelo.ResultadoPartida;
import com.crystalheist.comun.protocolo.AdaptadorMensajesSocket;
import com.crystalheist.comun.protocolo.MensajeBienvenido;
import com.crystalheist.comun.protocolo.MensajeComando;
import com.crystalheist.comun.protocolo.MensajeError;
import com.crystalheist.comun.protocolo.MensajeEvento;
import com.crystalheist.comun.protocolo.MensajeUnirse;
import com.crystalheist.comun.protocolo.TipoAccionRed;
import com.crystalheist.comun.protocolo.TipoMensaje;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.nucleo.MotorJuego;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/**
 * Prueba por consola del servidor con clientes reales conectados por socket en la misma PC:
 * sala, partida, mensajes incorrectos, desconexiones y paso a la siguiente partida.
 */
public final class PruebaServidorConsola {

    private static final AdaptadorMensajesSocket ADAPTADOR = new AdaptadorMensajesSocket();

    private PruebaServidorConsola() {
    }

    public static void main(String[] args) throws IOException, ExcepcionMensajeProtocolo {
        ServidorJuego servidor = new ServidorJuego(0);
        servidor.iniciar();
        try {
            probarSala(servidor.getPuerto());
            probarPartida(servidor);
            probarDetener(servidor);
        } finally {
            servidor.detener();
        }
    }

    private static void probarSala(int puerto) throws IOException, ExcepcionMensajeProtocolo {
        ClienteDePrueba ana = new ClienteDePrueba(puerto);
        ana.enviar("CMD|MOVER|ARRIBA");
        verificar(ana.esperarError().getCodigo().equals("ACCION_INVALIDA"), "sin unirse no se puede enviar CMD");
        ana.enviar("HOLA");
        verificar(ana.esperarError().getCodigo().equals("PROTOCOLO_INVALIDO"), "un mensaje desconocido recibe ERROR");
        ana.enviar("ESTADO|1");
        verificar(ana.esperarError().getCodigo().equals("ACCION_INVALIDA"), "un cliente no puede enviar ESTADO");
        ana.enviar("PING|77");
        verificar(ana.esperar(TipoMensaje.PONG).equals("PONG|77"), "tras los errores la conexion sigue viva");

        ana.unirse("Ana", ClaseHeroe.TIRADOR);
        verificar(ana.esperar(TipoMensaje.SALA).endsWith(",Ana,TIRADOR"), "Ana entra a la sala");
        ana.enviar(ADAPTADOR.serializarUnirse(new MensajeUnirse("Ana", ClaseHeroe.TANQUE)));
        verificar(ana.esperarError().getCodigo().equals("ACCION_INVALIDA"), "no puede unirse dos veces");

        ClienteDePrueba luis = new ClienteDePrueba(puerto);
        luis.unirse("Luis", ClaseHeroe.TANQUE);
        verificar(ADAPTADOR.interpretarSala(ana.esperar(TipoMensaje.SALA)).getConectados() == 2,
                "Ana se entera de que entro Luis");
        luis.cerrar();
        verificar(ADAPTADOR.interpretarSala(ana.esperar(TipoMensaje.SALA)).getConectados() == 1,
                "Ana se entera de que Luis salio de la sala");
        ana.cerrar();
    }

    private static void probarPartida(ServidorJuego servidor) throws IOException, ExcepcionMensajeProtocolo {
        int puerto = servidor.getPuerto();
        esperarSalaVacia(servidor);
        ClienteDePrueba ana = new ClienteDePrueba(puerto);
        ClienteDePrueba luis = new ClienteDePrueba(puerto);
        ClienteDePrueba sofi = new ClienteDePrueba(puerto);
        ana.unirse("Ana", ClaseHeroe.TIRADOR);
        luis.unirse("Luis", ClaseHeroe.TANQUE);
        sofi.unirse("Sofi", ClaseHeroe.SABOTEADOR);
        verificar(ana.esperarEvento().getTipo().equals(MensajeEvento.PARTIDA_INICIADA)
                && luis.esperarEvento().getTipo().equals(MensajeEvento.PARTIDA_INICIADA)
                && sofi.esperarEvento().getTipo().equals(MensajeEvento.PARTIDA_INICIADA),
                "con 3 jugadores comienza la partida para todos");

        ClienteDePrueba tarde = new ClienteDePrueba(puerto);
        tarde.enviar(ADAPTADOR.serializarUnirse(new MensajeUnirse("Tarde", ClaseHeroe.TIRADOR)));
        verificar(tarde.esperarError().getCodigo().equals("SALA_LLENA"), "un cuarto jugador recibe SALA_LLENA");

        probarMovimiento(ana, luis);
        probarFrecuencia(luis);

        sofi.cerrar();
        MensajeEvento salida = ana.esperarEvento();
        verificar(salida.getTipo().equals(MensajeEvento.JUGADOR_SALIO) && salida.getDetalle().startsWith("Sofi"),
                "Ana recibe el aviso de que Sofi se desconecto");
        verificar(ana.esperarEstado().getHeroes().size() == 2, "la partida continua con los otros dos");

        probarFinal(servidor, ana, luis);
        tarde.unirse("Tarde", ClaseHeroe.SABOTEADOR);
        verificar(ana.esperarEvento().getTipo().equals(MensajeEvento.PARTIDA_INICIADA)
                && ana.esperarEstado().getHeroes().size() == 3, "los mismos clientes juegan una segunda partida");

        ana.cerrar();
        luis.cerrar();
        tarde.cerrar();
        esperarSalaVacia(servidor);
        ClienteDePrueba nuevo = new ClienteDePrueba(puerto);
        nuevo.unirse("Nuevo", ClaseHeroe.TANQUE);
        verificar(nuevo.getId().equals("P1"), "si todos abandonan la partida, se puede empezar otra");
        nuevo.cerrar();
    }

    private static void probarMovimiento(ClienteDePrueba ana, ClienteDePrueba luis)
            throws IOException, ExcepcionMensajeProtocolo {
        InstantaneaMundo.InfoHeroe antes = buscarHeroe(luis.esperarEstado(), ana.getId());
        double xLuis = buscarHeroe(luis.esperarEstado(), luis.getId()).getX();
        ana.enviar(ADAPTADOR.serializarComando(new MensajeComando(TipoAccionRed.MOVER, Direccion.DERECHA)));

        InstantaneaMundo estado = luis.esperarEstado();
        for (int i = 0; i < 60 && buscarHeroe(estado, ana.getId()).getX() <= antes.getX(); i++) {
            estado = luis.esperarEstado();
        }
        verificar(buscarHeroe(estado, ana.getId()).getX() > antes.getX(), "Luis ve moverse a Ana");
        verificar(buscarHeroe(estado, luis.getId()).getX() == xLuis, "el comando de Ana no mueve a Luis");
    }

    private static void probarFrecuencia(ClienteDePrueba cliente) throws IOException, ExcepcionMensajeProtocolo {
        long primerTick = cliente.esperarEstado().getTick();
        long inicio = System.nanoTime();
        InstantaneaMundo ultimo = null;
        for (int i = 0; i < 60; i++) {
            ultimo = cliente.esperarEstado();
        }
        double segundos = (System.nanoTime() - inicio) / 1_000_000_000.0;
        verificar(ultimo.getTick() == primerTick + 60, "llegan los 60 estados siguientes, en orden y sin saltos");
        // Margen amplio: una PC ocupada puede atrasar un poco el bucle.
        verificar(segundos > 1.5 && segundos < 4.0, String.format("60 estados en %.2f s (lo ideal son 2 s)", segundos));
    }

    /**
     * Para no esperar una partida completa se depositan los cristales de Ana y se adelanta el motor.
     */
    private static void probarFinal(ServidorJuego servidor, ClienteDePrueba ana, ClienteDePrueba luis)
            throws IOException, ExcepcionMensajeProtocolo {
        MotorJuego motor = servidor.getSala().getMotor();
        synchronized (motor) {
            Heroe heroe = motor.getHeroe(ana.getId());
            for (int i = 0; i < 10; i++) {
                heroe.recogerCristal();
            }
            heroe.depositarCristales();
            for (int i = 0; i < 400 && motor.getFase() != FaseJuego.FINALIZADA; i++) {
                motor.avanzarTick(0.05);
            }
        }
        ResultadoPartida finAna = ADAPTADOR.interpretarFin(ana.esperar(TipoMensaje.FIN));
        ResultadoPartida finLuis = ADAPTADOR.interpretarFin(luis.esperar(TipoMensaje.FIN));
        verificar(finAna.getNombreGanador().equals("Ana") && finLuis.getIdGanador().equals(finAna.getIdGanador()),
                "los dos reciben FIN con la victoria de Ana");

        luis.enviar("CMD|MOVER|ARRIBA");
        verificar(luis.esperarError().getCodigo().equals("ACCION_INVALIDA"),
                "un comando atrasado no entra en la partida siguiente");
        ana.unirse("Ana", ClaseHeroe.TANQUE);
        luis.unirse("Luis", ClaseHeroe.TIRADOR);
    }

    private static void probarDetener(ServidorJuego servidor) throws IOException {
        ClienteDePrueba cliente = new ClienteDePrueba(servidor.getPuerto());
        servidor.detener();
        verificar(cliente.terminoConexion(), "al detener el servidor se desconecta a los clientes");

        boolean rechazado = false;
        try {
            new ClienteDePrueba(servidor.getPuerto()).cerrar();
        } catch (IOException e) {
            rechazado = true;
        }
        verificar(rechazado, "un servidor detenido ya no acepta conexiones");
    }

    private static InstantaneaMundo.InfoHeroe buscarHeroe(InstantaneaMundo mundo, String id) {
        for (InstantaneaMundo.InfoHeroe heroe : mundo.getHeroes()) {
            if (heroe.getId().equals(id)) {
                return heroe;
            }
        }
        throw new AssertionError("Fallo: no aparece el heroe " + id);
    }

    /**
     * El servidor nota una desconexion un instante despues de que ocurre.
     */
    private static void esperarSalaVacia(ServidorJuego servidor) {
        long limite = System.nanoTime() + 5_000_000_000L;
        while (!servidor.getSala().getMotor().getHeroes().isEmpty() && System.nanoTime() < limite) {
            Thread.yield();
        }
        verificar(servidor.getSala().getMotor().getHeroes().isEmpty(), "al irse todos, la sala queda vacia");
    }

    private static void verificar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError("Fallo: " + descripcion);
        }
        System.out.println("OK: " + descripcion);
    }

    /**
     * Cliente minimo: envia lineas y espera la respuesta que le interesa.
     */
    private static class ClienteDePrueba {

        private static final int ESPERA_MAXIMA_MS = 5000;

        private final Socket socket;
        private final BufferedReader entrada;
        private final PrintWriter salida;
        private String id;

        ClienteDePrueba(int puerto) throws IOException {
            this.socket = new Socket(InetAddress.getLoopbackAddress(), puerto);
            this.socket.setSoTimeout(ESPERA_MAXIMA_MS);
            this.entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            this.salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        }

        String getId() {
            return id;
        }

        void enviar(String linea) {
            salida.println(linea);
        }

        void unirse(String nombre, ClaseHeroe clase) throws IOException, ExcepcionMensajeProtocolo {
            enviar(ADAPTADOR.serializarUnirse(new MensajeUnirse(nombre, clase)));
            MensajeBienvenido bienvenido = ADAPTADOR.interpretarBienvenido(esperar(TipoMensaje.BIENVENIDO));
            this.id = bienvenido.getIdJugador();
        }

        /**
         * Lee y descarta mensajes hasta que llegue uno del tipo pedido.
         */
        String esperar(TipoMensaje tipo) throws IOException, ExcepcionMensajeProtocolo {
            String linea = entrada.readLine();
            while (linea != null && ADAPTADOR.interpretarTipo(linea) != tipo) {
                linea = entrada.readLine();
            }
            if (linea == null) {
                throw new IOException("El servidor cerro la conexion mientras se esperaba " + tipo);
            }
            return linea;
        }

        MensajeError esperarError() throws IOException, ExcepcionMensajeProtocolo {
            return ADAPTADOR.interpretarError(esperar(TipoMensaje.ERROR));
        }

        MensajeEvento esperarEvento() throws IOException, ExcepcionMensajeProtocolo {
            return ADAPTADOR.interpretarEvento(esperar(TipoMensaje.EVENTO));
        }

        InstantaneaMundo esperarEstado() throws IOException, ExcepcionMensajeProtocolo {
            return ADAPTADOR.interpretarEstado(esperar(TipoMensaje.ESTADO));
        }

        /**
         * @return true si el servidor cerro la conexion, false si sigue abierta.
         */
        boolean terminoConexion() throws IOException {
            try {
                return entrada.readLine() == null;
            } catch (SocketTimeoutException e) {
                return false;
            } catch (SocketException e) {
                return true;
            }
        }

        void cerrar() throws IOException {
            socket.close();
        }
    }
}
