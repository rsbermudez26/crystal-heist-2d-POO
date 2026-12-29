package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.Proyectil;
import com.crystalheist.servidor.entidades.Trampa;

/**
 * Lo que un heroe puede hacer sobre el mapa al disparar o usar su habilidad.
 * Asi los heroes no dependen del motor completo.
 */
public interface AccionesEntorno {

    void agregarProyectil(Proyectil proyectil);

    void agregarTrampa(Trampa trampa);

    boolean colocarMuroArtificial(PosicionGrilla celda);

    boolean esCeldaLibreParaConstruir(PosicionGrilla celda);

    /**
     * @return el prefijo seguido de un numero que no se repite en toda la partida.
     */
    String siguienteId(String prefijo);
}
