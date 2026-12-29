package com.crystalheist.comun.configuracion;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Muestra por consola los mensajes del juego con su hora, nivel y origen.
 * Es un Singleton para que servidor y cliente usen el mismo formato.
 */
public final class RegistroJuego {

    /**
     * Importancia del mensaje, de menor a mayor.
     */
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
    private static RegistroJuego instancia;

    private Nivel nivelMinimo;

    private RegistroJuego() {
        this.nivelMinimo = Nivel.INFO;
    }

    public static synchronized RegistroJuego obtenerInstancia() {
        if (instancia == null) {
            instancia = new RegistroJuego();
        }
        return instancia;
    }

    public synchronized Nivel getNivelMinimo() {
        return nivelMinimo;
    }

    /**
     * Oculta los mensajes que esten por debajo del nivel indicado.
     */
    public synchronized void setNivelMinimo(Nivel nivelMinimo) {
        if (nivelMinimo != null) {
            this.nivelMinimo = nivelMinimo;
        }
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

    /**
     * @param causa excepcion que provoco el error; puede ser null si no se conoce.
     */
    public void error(String origen, String mensaje, Throwable causa) {
        if (causa == null) {
            error(origen, mensaje);
        } else {
            registrar(Nivel.ERROR, origen, mensaje + " -> " + causa.getMessage());
        }
    }

    /**
     * Imprime el mensaje si alcanza el nivel minimo. Los errores salen por System.err.
     */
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
