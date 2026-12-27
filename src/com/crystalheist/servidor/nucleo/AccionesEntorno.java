package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.Proyectil;
import com.crystalheist.servidor.entidades.Trampa;

/**
 * Puerto de acciones sobre el entorno del juego usado por los heroes.
 * Aplica Inversion de Dependencias (DIP): Heroe no depende directamente de MotorJuego.
 */
public interface AccionesEntorno {

    void agregarProyectil(Proyectil proyectil);

    void agregarTrampa(Trampa trampa);

    boolean colocarMuroArtificial(PosicionGrilla celda);

    boolean esCeldaLibreParaConstruir(PosicionGrilla celda);
}
