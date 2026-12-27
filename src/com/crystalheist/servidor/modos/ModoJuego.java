package com.crystalheist.servidor.modos;

import com.crystalheist.comun.modelo.TipoModoJuego;
import com.crystalheist.servidor.entidades.Heroe;

import java.util.Collection;

/**
 * Contrato para definir la condicion de victoria de una partida.
 * Permite agregar el Modo Supervivencia (opcional) sin modificar MotorJuego
 * (principio Abierto/Cerrado - OCP).
 */
public interface ModoJuego {

    TipoModoJuego getTipo();

    String getIdLiderCuentaRegresiva();

    double getTiempoCuentaRegresivaSeg();

    ResultadoPartida evaluar(Collection<Heroe> heroes, double dt);
}
