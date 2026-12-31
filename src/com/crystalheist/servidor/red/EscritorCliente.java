package com.crystalheist.servidor.red;

import com.crystalheist.comun.configuracion.RegistroJuego;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Hilo que envia los mensajes de un cliente. Los toma de una cola para que el bucle
 * del juego nunca tenga que esperar a una conexion lenta.
 */
class EscritorCliente implements Runnable {

    private static final String ORIGEN_LOG = "EscritorCliente";
    private static final int MAXIMO_PENDIENTES = 90; // Unos 3 segundos de estados.
    private static final String MARCA_FIN = ""; // Ningun mensaje del protocolo es vacio.

    private final BufferedWriter salida;
    private final BlockingQueue<String> pendientes;
    private final RegistroJuego log;

    EscritorCliente(Socket socket) throws IOException {
        this.salida = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        this.pendientes = new LinkedBlockingQueue<>(MAXIMO_PENDIENTES);
        this.log = RegistroJuego.obtenerInstancia();
    }

    /**
     * Deja la linea en la cola sin esperar a que se envie.
     *
     * @return false si la cola esta llena, es decir, si el cliente dejo de recibir.
     */
    boolean agregar(String linea) {
        return pendientes.offer(linea);
    }

    /**
     * Pide al hilo que termine y descarta lo que falte por enviar.
     */
    void terminar() {
        pendientes.clear();
        pendientes.offer(MARCA_FIN);
    }

    @Override
    public void run() {
        try {
            String linea = pendientes.take();
            while (!linea.equals(MARCA_FIN)) {
                salida.write(linea);
                salida.write('\n');
                salida.flush();
                linea = pendientes.take();
            }
        } catch (IOException e) {
            // El hilo que lee tambien nota el corte y se encarga de retirar al jugador.
            log.depurar(ORIGEN_LOG, "No se pudo enviar: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
