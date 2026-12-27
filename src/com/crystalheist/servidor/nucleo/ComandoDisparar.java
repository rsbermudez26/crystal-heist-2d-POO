package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.excepciones.ExcepcionAccionInvalida;
import com.crystalheist.comun.modelo.Direccion;

/**
 * Comando que solicita disparar el proyectil primario de un heroe.
 */
public class ComandoDisparar implements ComandoJugador {

    private final String idJugador;
    private final Direccion direccion;

    public ComandoDisparar(String idJugador, Direccion direccion) {
        this.idJugador = idJugador;
        this.direccion = direccion;
    }

    @Override
    public String getIdJugador() {
        return idJugador;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    @Override
    public void ejecutar(MotorJuego motor) throws ExcepcionAccionInvalida {
        motor.ejecutarDisparoPrimario(idJugador, direccion);
    }
}
