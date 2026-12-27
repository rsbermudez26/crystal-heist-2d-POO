package com.crystalheist.servidor.nucleo;

import com.crystalheist.servidor.entidades.Heroe;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Puerto de integracion para los Guardias de Seguridad (IA).
 * Aplica Inversion de Dependencias (DIP): MotorJuego se ejecuta con o sin
 * modulo de IA conectado, facilitando pruebas y trabajo paralelo en equipo.
 */
public interface ControladorGuardias {

    ControladorGuardias NINGUNO = (mapa, heroes, motor, dt) -> Collections.emptyList();

    List<InstantaneaMundo.InfoGuardia> actualizar(
            MapaLaberinto mapa,
            Collection<Heroe> heroes,
            MotorJuego motor,
            double dt);
}
