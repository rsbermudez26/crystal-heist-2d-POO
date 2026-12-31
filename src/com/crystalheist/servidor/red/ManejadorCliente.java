package com.crystalheist.servidor.red;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.configuracion.RegistroJuego;
import com.crystalheist.comun.excepciones.ExcepcionAccionInvalida;
import com.crystalheist.comun.excepciones.ExcepcionCrystalHeist;
import com.crystalheist.comun.protocolo.AdaptadorMensajesSocket;
import com.crystalheist.comun.protocolo.MensajeError;
import com.crystalheist.comun.protocolo.TipoMensaje;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/**
 * Hilo que atiende a un cliente: lee sus mensajes y los pasa a la sala.
 * El cliente debe enviar algo cada cierto tiempo, aunque sea un PING, para que no se le de por caido.
 */
class ManejadorCliente implements Runnable {

    private static final String ORIGEN_LOG = "ManejadorCliente";
    private static final int BUFER_ENVIO_BYTES = 64 * 1024;

    private final Socket socket;
    private final SalaJuego sala;
    private final BufferedReader entrada;
    private final EscritorCliente escritor;
    private final AdaptadorMensajesSocket adaptador;
    private final RegistroJuego log;
    private String idJugador;

    ManejadorCliente(Socket socket, SalaJuego sala) throws IOException {
        this.socket = socket;
        this.sala = sala;
        // Sin esto, TCP junta los mensajes pequenos y el juego se siente con retraso.
        socket.setTcpNoDelay(true);
        // El sistema guarda varios MB por su cuenta: un cliente lento veria la partida con mucho retraso.
        socket.setSendBufferSize(BUFER_ENVIO_BYTES);
        // Una PC que pierde la red no avisa: solo se nota porque deja de enviar.
        socket.setSoTimeout(ConfiguracionJuego.obtenerInstancia().getSilencioMaximoMs());
        this.entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.escritor = new EscritorCliente(socket);
        this.adaptador = new AdaptadorMensajesSocket();
        this.log = RegistroJuego.obtenerInstancia();
        this.idJugador = null;
    }

    /**
     * @return id del jugador, o null si todavia no entro a una partida.
     */
    String getIdJugador() {
        return idJugador;
    }

    void setIdJugador(String idJugador) {
        this.idJugador = idJugador;
    }

    /**
     * Arranca los dos hilos del cliente: uno lee y el otro escribe.
     */
    void iniciar() {
        iniciarHilo(escritor, "Escritor-" + socket.getPort());
        iniciarHilo(this, "Lector-" + socket.getPort());
    }

    @Override
    public void run() {
        try {
            String linea = entrada.readLine();
            while (linea != null) {
                atender(linea);
                linea = entrada.readLine();
            }
        } catch (SocketTimeoutException e) {
            log.alerta(ORIGEN_LOG, "Un cliente dejo de responder.");
        } catch (IOException e) {
            log.depurar(ORIGEN_LOG, "Conexion perdida: " + e.getMessage());
        } finally {
            sala.retirar(this);
            cerrar();
        }
    }

    /**
     * Envia una linea sin esperar. Si el cliente acumula demasiadas sin leer, se corta su conexion.
     */
    void enviar(String linea) {
        if (!escritor.agregar(linea)) {
            log.alerta(ORIGEN_LOG, "Se desconecta a un cliente que dejo de recibir mensajes.");
            cerrar();
        }
    }

    /**
     * Cierra el socket. Los dos hilos terminan solos al notarlo.
     */
    void cerrar() {
        try {
            socket.close();
        } catch (IOException e) {
            log.depurar(ORIGEN_LOG, "Error al cerrar: " + e.getMessage());
        }
        escritor.terminar();
    }

    private void iniciarHilo(Runnable tarea, String nombre) {
        Thread hilo = new Thread(tarea, nombre);
        hilo.setDaemon(true);
        hilo.start();
    }

    /**
     * Un mensaje incorrecto no corta la conexion: se responde con un ERROR y se sigue leyendo.
     */
    private void atender(String linea) {
        try {
            TipoMensaje tipo = adaptador.interpretarTipo(linea);
            switch (tipo) {
                case UNIRSE:
                    sala.unir(this, adaptador.interpretarUnirse(linea));
                    break;
                case CMD:
                    sala.recibirComando(this, adaptador.interpretarComando(linea));
                    break;
                case PING:
                    enviar(adaptador.serializarPong(adaptador.interpretarPing(linea)));
                    break;
                default:
                    throw new ExcepcionAccionInvalida("Un cliente no puede enviar " + tipo + ".");
            }
        } catch (ExcepcionCrystalHeist e) {
            enviar(adaptador.serializarError(new MensajeError(e.getCodigoError(), e.getMessage())));
        }
    }
}
