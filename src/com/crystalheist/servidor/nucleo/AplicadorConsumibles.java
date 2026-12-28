package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.modelo.TipoConsumible;
import com.crystalheist.servidor.entidades.Heroe;

/**
 * Define que le ocurre a un heroe cuando recoge un consumible.
 */
public interface AplicadorConsumibles {

    void aplicar(Heroe heroe, TipoConsumible tipo);
}
