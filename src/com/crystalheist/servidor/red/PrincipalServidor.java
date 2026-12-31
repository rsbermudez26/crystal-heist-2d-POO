package com.crystalheist.servidor.red;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;

import java.io.IOException;

/**
 * Punto de entrada del servidor. Acepta el puerto como argumento opcional.
 */
public final class PrincipalServidor {

    private PrincipalServidor() {
    }

    public static void main(String[] args) {
        int puerto = ConfiguracionJuego.obtenerInstancia().getPuertoServidor();
        try {
            if (args.length > 0) {
                puerto = Integer.parseInt(args[0]);
            }
            new ServidorJuego(puerto).iniciar();
        } catch (IOException e) {
            System.err.println("No se pudo abrir el puerto " + puerto + ": " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("El puerto debe ser un numero entre 0 y 65535.");
        }
    }
}
