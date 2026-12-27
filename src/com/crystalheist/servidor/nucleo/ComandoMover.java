package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.excepciones.ExcepcionAccionInvalida;
import com.crystalheist.comun.modelo.Direccion;

/**
 * Comando que establece la direccion de movimiento actual de un jugador.
 */
public class ComandoMover implements ComandoJugador {

    private final String idJugador;
    private final Direccion direccion;

    public ComandoMover(String idJugador, Direccion direccion) {
        this.idJugador = idJugador;
        this.direccion = (direccion != null) ? direccion : Direccion.NINGUNA;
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
        motor.actualizarDireccionMovimiento(idJugador, direccion);
    }
}
