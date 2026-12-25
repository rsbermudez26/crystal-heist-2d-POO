package com.crystalheist.comun.configuracion;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Registrador centralizado de eventos (patron Singleton, thread-safe).
 * Permite depurar el servidor, la red y el cliente con un formato uniforme.
 */
public final class RegistroJuego {

    public enum Nivel {
        DEPURAR(0),
        INFO(1),
        ALERTA(2),
        ERROR(3);

        private final int prioridad;

        Nivel(int prioridad) {
            this.prioridad = prioridad;
        }

        public int getPrioridad() {
            return prioridad;
        }
    }

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private volatile Nivel nivelMinimo = Nivel.INFO;

    private RegistroJuego() {
        // Constructor privado del Singleton.
    }

    private static final class Contenedor {
        private static final RegistroJuego INSTANCIA = new RegistroJuego();
    }

    public static RegistroJuego obtenerInstancia() {
        return Contenedor.INSTANCIA;
    }

    public void setNivelMinimo(Nivel nivelMinimo) {
        if (nivelMinimo != null) {
            this.nivelMinimo = nivelMinimo;
        }
    }

    public Nivel getNivelMinimo() {
        return nivelMinimo;
    }

    public void depurar(String origen, String mensaje) {
        registrar(Nivel.DEPURAR, origen, mensaje);
    }

    public void info(String origen, String mensaje) {
        registrar(Nivel.INFO, origen, mensaje);
    }

    public void alerta(String origen, String mensaje) {
        registrar(Nivel.ALERTA, origen, mensaje);
    }

    public void error(String origen, String mensaje) {
        registrar(Nivel.ERROR, origen, mensaje);
    }

    public void error(String origen, String mensaje, Throwable causa) {
        registrar(Nivel.ERROR, origen, mensaje + " -> " + causa.getMessage());
    }

    private synchronized void registrar(Nivel nivel, String origen, String mensaje) {
        if (nivel.getPrioridad() < nivelMinimo.getPrioridad()) {
            return;
        }
        String marcaTiempo = LocalTime.now().format(FORMATO_HORA);
        String linea = String.format("[%s] [%-7s] [%s] %s", marcaTiempo, nivel.name(), origen, mensaje);
        if (nivel == Nivel.ERROR) {
            System.err.println(linea);
        } else {
            System.out.println(linea);
        }
    }
}
