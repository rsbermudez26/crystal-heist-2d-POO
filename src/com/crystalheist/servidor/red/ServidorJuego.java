package com.crystalheist.servidor.red;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.configuracion.RegistroJuego;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Servidor TCP del juego. Acepta conexiones en su propio hilo y crea
 * un ManejadorCliente para cada una.
 */
public class ServidorJuego implements Runnable {

    private static final String ORIGEN_LOG = "ServidorJuego";

    private final int puerto;
    private final SalaJuego sala;
    private final BucleJuego bucle;
    private final RegistroJuego log;
    private ServerSocket socketServidor;

    public ServidorJuego() {
        this(ConfiguracionJuego.obtenerInstancia().getPuertoServidor());
    }

    /**
     * @param puerto puerto donde escucha; con 0 el sistema elige uno libre.
     */
    public ServidorJuego(int puerto) {
        this.puerto = puerto;
        this.sala = new SalaJuego();
        this.bucle = new BucleJuego(sala);
        this.log = RegistroJuego.obtenerInstancia();
    }

    /**
     * @return el puerto en uso. Solo se conoce despues de iniciar el servidor.
     */
    public int getPuerto() {
        return socketServidor.getLocalPort();
    }

    SalaJuego getSala() {
        return sala;
    }

    /**
     * Abre el puerto y arranca los hilos del servidor.
     *
     * @throws IOException si el puerto esta ocupado o no se puede abrir.
     */
    public void iniciar() throws IOException {
        socketServidor = new ServerSocket(puerto);
        new Thread(bucle, "BucleJuego").start();
        new Thread(this, "ServidorJuego").start();
        log.info(ORIGEN_LOG, "Esperando jugadores en el puerto " + getPuerto());
    }

    /**
     * Espera clientes hasta que se cierre el puerto.
     */
    @Override
    public void run() {
        while (!socketServidor.isClosed()) {
            try {
                atenderConexion(socketServidor.accept());
            } catch (IOException e) {
                if (!socketServidor.isClosed()) {
                    log.error(ORIGEN_LOG, "No se pudo aceptar una conexion", e);
                }
            }
        }
        // Se hace en este hilo para no olvidar a quien entro justo antes de cerrar el puerto.
        sala.desconectarTodos();
        log.info(ORIGEN_LOG, "Servidor detenido.");
    }

    /**
     * Detiene la partida y cierra el puerto; el hilo que acepta conexiones desconecta a todos.
     */
    public void detener() throws IOException {
        bucle.detener();
        socketServidor.close();
    }

    private void atenderConexion(Socket socket) throws IOException {
        try {
            ManejadorCliente cliente = new ManejadorCliente(socket, sala);
            sala.agregar(cliente);
            cliente.iniciar();
            log.info(ORIGEN_LOG, "Nueva conexion desde " + socket.getInetAddress().getHostAddress());
        } catch (IOException e) {
            socket.close();
            throw e;
        }
    }
}
